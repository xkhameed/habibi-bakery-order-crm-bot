package uz.habibi.bakery.config;

import java.time.ZoneId;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app")
public record AppProperties(String timezone, boolean devMode, Bot bot, Shop shop) {

    public ZoneId zone() {
        return ZoneId.of(timezone);
    }

    public record Bot(String token, String username, Long adminChatId, String webAppUrl) {
        public boolean hasAdmin() {
            return adminChatId != null && adminChatId != 0;
        }

        public boolean hasWebApp() {
            return webAppUrl != null && webAppUrl.startsWith("https://");
        }
    }

    public record Shop(String name, String phone, String cardNumber, String cardHolder,
                       List<String> timeSlots, int daysAhead,
                       String telegram, String instagram, String groupUrl,
                       String openTime, String closeTime,
                       String card2Number, String card2Holder) {

        /** Tölov kartasi (raqam + egasi). */
        public record Card(String number, String holder) {
        }

        /** Kiritilgan kartalar (1 yoki 2 ta, kiritilmagan bo'lsa bo'sh). */
        public List<Card> cards() {
            List<Card> list = new java.util.ArrayList<>();
            if (cardNumber != null && !cardNumber.isBlank()) {
                list.add(new Card(cardNumber, cardHolder));
            }
            if (card2Number != null && !card2Number.isBlank()) {
                list.add(new Card(card2Number, card2Holder));
            }
            return list;
        }

        public java.time.LocalTime opens() {
            return java.time.LocalTime.parse(openTime == null || openTime.isBlank() ? "11:00" : openTime);
        }

        public java.time.LocalTime closes() {
            return java.time.LocalTime.parse(closeTime == null || closeTime.isBlank() ? "23:00" : closeTime);
        }

        /** Hozir buyurtma qabul qilinadimi (ish vaqti). */
        public boolean isOpen(java.time.LocalTime now) {
            return !now.isBefore(opens()) && now.isBefore(closes());
        }
    }
}
