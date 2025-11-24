package baseball;

/**
 * 速記格式錯誤例外
 */
public class InvalidScoringException extends Exception {
    private final String event;
    private final String batter;

    public InvalidScoringException(String message, String event, String batter) {
        super(message);
        this.event = event;
        this.batter = batter;
    }

    public String getEvent() {
        return event;
    }

    public String getBatter() {
        return batter;
    }
}

