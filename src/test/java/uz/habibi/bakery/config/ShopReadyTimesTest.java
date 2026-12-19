package uz.habibi.bakery.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

/** «Qaçonga tayyor bölsin?» — bugungi vaqtlar va tekshiruv. */
class ShopReadyTimesTest {

    private static AppProperties.Shop shop(String open, String close) {
        return new AppProperties.Shop("Habibi", null, null, null, List.of(), 7, null, null, null, open, close, null, null);
    }

    @Test
    void firstTimeIsAtLeastOneHourLaterRoundedTo30Minutes() {
        List<String> times = shop("10:00", "23:00").readyTimes(LocalTime.of(14, 10));
        assertThat(times).startsWith("15:30", "16:00").endsWith("22:30", "23:00");
        assertThat(times).hasSize(16);
    }

    @Test
    void exactHalfHourStaysAsIs() {
        assertThat(shop("10:00", "23:00").readyTimes(LocalTime.of(14, 0))).startsWith("15:00");
    }

    @Test
    void beforeOpeningStartsOneHourAfterOpening() {
        assertThat(shop("10:00", "23:00").readyTimes(LocalTime.of(8, 0))).startsWith("11:00");
    }

    @Test
    void noTimesLeftNearClosing() {
        assertThat(shop("10:00", "23:00").readyTimes(LocalTime.of(22, 10))).isEmpty();
        assertThat(shop("10:00", "23:00").readyTimes(LocalTime.of(21, 50))).containsExactly("23:00");
    }

    @Test
    void validation() {
        var s = shop("10:00", "23:00");
        LocalTime now = LocalTime.of(14, 10);
        assertThat(s.isValidReadyTime("15:30", now)).isTrue();
        assertThat(s.isValidReadyTime("23:00", now)).isTrue();
        assertThat(s.isValidReadyTime("14:30", now)).isFalse();      // juda erta
        assertThat(s.isValidReadyTime("23:30", now)).isFalse();      // yopilgandan keyin
        assertThat(s.isValidReadyTime("15:15", now)).isFalse();      // 30 daqiqalik qadam emas
        assertThat(s.isValidReadyTime("13:00–15:00", now)).isFalse();
        assertThat(s.isValidReadyTime("25:00", now)).isFalse();
        // Mini App ochiq turib qolgan: 14:10 da körilgan «15:30» 14:50 da ham qabul qilinadi
        assertThat(s.isValidReadyTime("15:30", LocalTime.of(14, 50))).isTrue();
    }
}
