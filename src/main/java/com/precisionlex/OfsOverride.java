package com.precisionlex;

/**
 * Represents one entry in the override list in a status {@code 4} OFS transaction response header.
 *
 * <p>Each entry starts with an opening brace (<code>&#123;</code>). Its fields appear in order as the override ID,
 * message text, warning answer choice, type, and code, separated by closing braces (<code>&#125;</code>).
 * The code is represented as text, for example {@code O-11541}. Transact can also return the variable
 * values of an override message as separate entries with an empty code.</p>
 *
 * @see OfsTransactionResponse#getOverrides()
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
