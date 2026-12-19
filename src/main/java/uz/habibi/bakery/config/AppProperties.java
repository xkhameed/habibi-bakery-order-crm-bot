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

        /** Tayyorlash uchun eng kam vaqt (daqiqa) va vaqtlar orasidagi qadam (daqiqa). */
        public static final int READY_LEAD_MINUTES = 60;
        public static final int READY_STEP_MINUTES = 30;
        /** Mini App ochiq turib qolgan bo'lsa — tanlangan vaqt shuncha daqiqa «eskirgan» bo'lsa ham qabul qilinadi. */
        private static final int READY_GRACE_MINUTES = 30;

        /**
         * Bugun buyurtma tayyor bo'lishi mumkin bo'lgan vaqtlar: hozirdan kamida 1 soat keyin,
         * 30 daqiqalik qadam bilan, do'kon yopilguncha (yopilish vaqti ham kiradi). Masalan 14:10 → 15:30, 16:00 … 23:00.
         */
        public List<String> readyTimes(java.time.LocalTime now) {
            java.time.LocalTime from = now.isBefore(opens()) ? opens() : now;
            int start = from.getHour() * 60 + from.getMinute() + READY_LEAD_MINUTES;
            start = (start + READY_STEP_MINUTES - 1) / READY_STEP_MINUTES * READY_STEP_MINUTES;
            int end = closes().getHour() * 60 + closes().getMinute();
            List<String> list = new java.util.ArrayList<>();
            for (int m = start; m <= end && m < 24 * 60; m += READY_STEP_MINUTES) {
                list.add(String.format("%02d:%02d", m / 60, m % 60));
            }
            return list;
        }

        /** Mijoz tanlagan vaqt to'g'rimi: «HH:mm», 30 daqiqalik qadam, yopilishgacha, juda erta emas. */
        public boolean isValidReadyTime(String time, java.time.LocalTime now) {
            if (time == null || !time.matches("\\d{2}:\\d{2}")) {
                return false;
            }
            java.time.LocalTime t;
            try {
                t = java.time.LocalTime.parse(time);
            } catch (java.time.format.DateTimeParseException e) {
                return false;
            }
            if (t.getMinute() % READY_STEP_MINUTES != 0 || t.isAfter(closes())) {
                return false;
            }
            java.time.LocalTime earliest = now.plusMinutes(READY_LEAD_MINUTES - READY_GRACE_MINUTES);
            return earliest.isBefore(now) || !t.isBefore(earliest);   // yarim tundan oshsa — tekshirmaymiz
        }
    }
}
