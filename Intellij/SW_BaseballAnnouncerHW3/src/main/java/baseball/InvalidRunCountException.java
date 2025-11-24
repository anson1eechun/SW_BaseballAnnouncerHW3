package baseball;

/**
 * 得分數字與壘上跑者數量不合理的例外
 */
public class InvalidRunCountException extends Exception {
    private final int reportedRuns;
    private final int maxPossibleRuns;
    private final String event;

    public InvalidRunCountException(String message, String event, int reportedRuns, int maxPossibleRuns) {
        super(message);
        this.event = event;
        this.reportedRuns = reportedRuns;
        this.maxPossibleRuns = maxPossibleRuns;
    }

    public int getReportedRuns() {
        return reportedRuns;
    }

    public int getMaxPossibleRuns() {
        return maxPossibleRuns;
    }

    public String getEvent() {
        return event;
    }
}

