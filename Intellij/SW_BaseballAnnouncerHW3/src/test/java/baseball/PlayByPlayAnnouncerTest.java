package baseball;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PlayByPlayAnnouncer 的單元測試
 */
class PlayByPlayAnnouncerTest {

    private static final String[] DODGERS_BATTERS = {
            "Shohei Ohtani", "Mookie Betts", "Freddie Freeman",
            "Will Smith", "Max Muncy", "Teo. Hernández",
            "Tommy Edman", "Andy Pages", "Miguel Rojas"
    };

    // ========== extractRuns() 測試 ==========

    @Test
    void testExtractRuns_WithTwoBaseHitAndOneRun() {
        int result = PlayByPlayAnnouncer.extractRuns("2B 1R");
        assertEquals(1, result, "二壘安打 1R 應回傳 1");
    }

    @Test
    void testExtractRuns_WithWalkAndThreeRuns() {
        int result = PlayByPlayAnnouncer.extractRuns("BB 3R");
        assertEquals(3, result, "保送 3R 應回傳 3");
    }

    @Test
    void testExtractRuns_WithStrikeout() {
        int result = PlayByPlayAnnouncer.extractRuns("K");
        assertEquals(0, result, "三振應回傳 0");
    }

    @Test
    void testExtractRuns_WithHomeRunFourRuns() {
        int result = PlayByPlayAnnouncer.extractRuns("HR 4R");
        assertEquals(4, result, "全壘打 4R 應回傳 4");
    }

    // ========== 參數化測試 extractRuns() ==========

    @ParameterizedTest
    @CsvSource({
            "2B 1R, 1",
            "BB 3R, 3",
            "K, 0",
            "HR 4R, 4",
            "1B 2R, 2",
            "3B 3R, 3",
            "F8, 0",
            "6-3, 0",
            "BB, 0"
    })
    void testExtractRuns_Parameterized(String event, int expectedRuns) {
        int result = PlayByPlayAnnouncer.extractRuns(event);
        assertEquals(expectedRuns, result, 
                    String.format("事件 '%s' 應回傳 %d 分", event, expectedRuns));
    }

    // ========== getInningSummary() 測試 ==========

    @Test
    void testGetInningSummary_BasicInning() throws Exception {
        String[] events = {"BB", "1B", "K", "2B 1R", "F8", "6-3"};
        
        InningSummary summary = PlayByPlayAnnouncer.getInningSummary(events, DODGERS_BATTERS, 0);
        
        assertEquals(1, summary.getRuns(), "得分應為 1");
        assertEquals(2, summary.getHits(), "安打數應為 2");
        assertEquals(3, summary.getOuts(), "出局數應為 3");
    }

    @Test
    void testGetInningSummary_ThreeStrikeouts() throws Exception {
        String[] events = {"K", "K", "K"};
        
        InningSummary summary = PlayByPlayAnnouncer.getInningSummary(events, DODGERS_BATTERS, 0);
        
        assertEquals(0, summary.getRuns(), "得分應為 0");
        assertEquals(0, summary.getHits(), "安打數應為 0");
        assertEquals(3, summary.getOuts(), "出局數應為 3");
        assertEquals(0, summary.getLeftOnBase(), "殘壘應為 0");
    }

    @Test
    void testGetInningSummary_WithLeftOnBase() throws Exception {
        String[] events = {"1B", "1B", "K", "K", "K"};
        
        InningSummary summary = PlayByPlayAnnouncer.getInningSummary(events, DODGERS_BATTERS, 0);
        
        assertEquals(0, summary.getRuns(), "得分應為 0");
        assertEquals(2, summary.getHits(), "安打數應為 2");
        assertEquals(3, summary.getOuts(), "出局數應為 3");
        assertEquals(2, summary.getLeftOnBase(), "殘壘應為 2");
    }

    @Test
    void testGetInningSummary_HomeRun() throws Exception {
        String[] events = {"1B", "1B", "HR 3R", "K", "K", "K"};
        
        InningSummary summary = PlayByPlayAnnouncer.getInningSummary(events, DODGERS_BATTERS, 0);
        
        assertEquals(3, summary.getRuns(), "得分應為 3");
        assertEquals(3, summary.getHits(), "安打數應為 3");
        assertEquals(3, summary.getOuts(), "出局數應為 3");
    }

    // ========== 例外處理測試 ==========

    @Test
    void testInvalidScoring_UnrecognizedEvent() {
        String[] events = {"BB", "WTF", "K"};
        
        assertThrows(InvalidScoringException.class, () -> {
            PlayByPlayAnnouncer.getInningSummary(events, DODGERS_BATTERS, 0);
        }, "無法解析的速記應拋出 InvalidScoringException");
    }

    @Test
    void testInningEnded_EventAfterThreeOuts() {
        String[] events = {"K", "K", "K", "1B"};
        
        assertThrows(InningEndedException.class, () -> {
            PlayByPlayAnnouncer.getInningSummary(events, DODGERS_BATTERS, 0);
        }, "3 Out 後的事件應拋出 InningEndedException");
    }

    @Test
    void testInvalidRunCount_TooManyRuns() {
        // 只有一人在壘，卻得3分
        String[] events = {"1B", "1B 3R"};
        
        assertThrows(InvalidRunCountException.class, () -> {
            PlayByPlayAnnouncer.getInningSummary(events, DODGERS_BATTERS, 0);
        }, "不合理的得分數字應拋出 InvalidRunCountException");
    }

    // ========== 雙殺測試 ==========

    @Test
    void testDoublePlay() throws Exception {
        String[] events = {"1B", "6-4-3", "K"};
        
        InningSummary summary = PlayByPlayAnnouncer.getInningSummary(events, DODGERS_BATTERS, 0);
        
        assertEquals(3, summary.getOuts(), "雙殺應產生 2 個出局 + 1 個三振 = 3 出局");
        assertEquals(1, summary.getHits(), "安打數應為 1");
    }

    // ========== 參數化測試 - 完整局數情境 ==========

    @ParameterizedTest
    @MethodSource("provideInningScenarios")
    void testGetInningSummary_MultipleScenarios(String[] events, int expectedRuns, 
                                                 int expectedHits, int expectedOuts) throws Exception {
        InningSummary summary = PlayByPlayAnnouncer.getInningSummary(events, DODGERS_BATTERS, 0);
        
        assertEquals(expectedRuns, summary.getRuns(), "得分不符");
        assertEquals(expectedHits, summary.getHits(), "安打數不符");
        assertEquals(expectedOuts, summary.getOuts(), "出局數不符");
    }

    private static Stream<Arguments> provideInningScenarios() {
        return Stream.of(
            // events, expectedRuns, expectedHits, expectedOuts
            Arguments.of(new String[]{"K", "K", "K"}, 0, 0, 3),
            Arguments.of(new String[]{"1B", "2B", "3B 2R", "K", "K", "K"}, 2, 3, 3),
            Arguments.of(new String[]{"BB", "BB", "BB", "BB 1R", "K", "K", "K"}, 1, 0, 3),
            Arguments.of(new String[]{"HR 1R", "K", "K", "K"}, 1, 1, 3),
            Arguments.of(new String[]{"1B", "1B", "1B", "6-4-3", "K"}, 0, 3, 3)
        );
    }

    // ========== 特殊得分標記測試 ==========

    @Test
    void testSpecialRunMarking_OneBaseHitTwoRuns() throws Exception {
        // 二、三壘有人，一壘安打帶回兩分
        String[] events = {"2B", "3B", "1B 2R", "K", "K", "K"};
        
        InningSummary summary = PlayByPlayAnnouncer.getInningSummary(events, DODGERS_BATTERS, 0);
        
        assertEquals(2, summary.getRuns(), "一壘安打帶回 2 分");
        assertEquals(3, summary.getHits(), "安打數應為 3");
    }

    // ========== 打者延續性測試 ==========

    @Test
    void testBatterContinuity() throws Exception {
        // 第一局：1-3 棒打擊
        String[] inning1 = {"K", "1B", "K", "K"};
        InningSummary summary1 = PlayByPlayAnnouncer.getInningSummary(inning1, DODGERS_BATTERS, 0);
        
        // 第二局應該從第 4 棒開始 (index 3)
        String[] inning2 = {"2B", "K", "K", "K"};
        InningSummary summary2 = PlayByPlayAnnouncer.getInningSummary(inning2, DODGERS_BATTERS, 4);
        
        assertNotNull(summary1);
        assertNotNull(summary2);
    }

    // ========== InningSummary 的 equals 測試 ==========

    @Test
    void testInningSummary_Equals() {
        boolean[] bases1 = {true, false, false};
        boolean[] bases2 = {true, false, false};
        
        InningSummary summary1 = new InningSummary(2, 3, 3, 1, "一壘有人", bases1);
        InningSummary summary2 = new InningSummary(2, 3, 3, 1, "一壘有人", bases2);
        
        assertEquals(summary1, summary2, "相同數據的 InningSummary 應該相等");
    }

    @Test
    void testInningSummary_NotEquals() {
        boolean[] bases = {true, false, false};
        
        InningSummary summary1 = new InningSummary(2, 3, 3, 1, "一壘有人", bases);
        InningSummary summary2 = new InningSummary(3, 3, 3, 1, "一壘有人", bases);
        
        assertNotEquals(summary1, summary2, "不同得分的 InningSummary 應該不相等");
    }
}

