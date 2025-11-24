package baseball;

/**
 * 局數已結束(3 Out)後仍有速記事件的例外
 */
public class InningEndedException extends Exception {
    private final String event;

    public InningEndedException(String message, String event) {
        super(message);
        this.event = event;
    }

    public String getEvent() {
        return event;
    }
}

