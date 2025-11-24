package baseball;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 使用 CSV 檔案的參數化測試
 */
class PlayByPlayAnnouncerCsvTest {

    @ParameterizedTest(name = "事件 {0} 應產生 {1} 分")
    @CsvFileSource(resources = "/test-runs.csv", numLinesToSkip = 1)
    void testExtractRuns_FromCsvFile(String event, int expectedRuns) {
        int result = PlayByPlayAnnouncer.extractRuns(event);
        assertEquals(expectedRuns, result, 
                    String.format("事件 '%s' 應回傳 %d 分", event, expectedRuns));
    }
}

