package g69;

import java.util.List;

public class Question {

    public enum Type {
        RATING, MCQ, TEXT
    }

    private final String id;
    private final String text;
    private final Type type;
    private final boolean compulsory;
    private final List<String> options;

    public Question(String id, String text, Type type,
                   boolean compulsory, List<String> options) {

        if (id == null || id.isBlank()
                || text == null || text.isBlank()
                || type == null) {
            throw new IllegalArgumentException(
                    "Question ID, text and type are required.");
        }

        this.id = id;
        this.text = text;
        this.type = type;
        this.compulsory = compulsory;

        this.options = options == null
                ? List.of()
                : List.copyOf(options);
    }

    public String getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public Type getType() {
        return type;
    }

    public boolean isCompulsory() {
        return compulsory;
    }

    public List<String> getOptions() {
        return options;
    }
}
