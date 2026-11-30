package com.precisionlex;

/**
 * Represents one entry of the override list in a status 4 transaction response.
 * <p>
 * Read from a positional string: an opening curly bracket, then ID, MESSAGE, WARNING_ANSWER_CHOICE, TYPE and CODE,
 * each followed by a closing curly bracket. Entries are returned as sent; the variable parts of an override come
 * back as entries too, with an empty code.
 * </p>
 */
public class OfsOverride {

    private final String id;

    private final String message;

    private final String warningAnswerChoice;

    private final String type;

    private final String code;

    public OfsOverride(String id, String message, String warningAnswerChoice, String type, String code) {
        this.id = id;
        this.message = message;
        this.warningAnswerChoice = warningAnswerChoice;
        this.type = type;
        this.code = code;
    }

    public String getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public String getWarningAnswerChoice() {
        return warningAnswerChoice;
    }

    public String getType() {
        return type;
    }

    public String getCode() {
        return code;
    }

    @Override
    public String toString() {
        return "OfsOverride{" +
                "id='" + id + '\'' +
                ", message='" + message + '\'' +
                ", warningAnswerChoice='" + warningAnswerChoice + '\'' +
                ", type='" + type + '\'' +
                ", code='" + code + '\'' +
                '}';
    }
}
