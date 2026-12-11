package g69;

public class Answer {

    private final String questionId;
    private final String value;

    public Answer(String questionId, String value) {

        if (questionId == null || questionId.isBlank()) {
            throw new IllegalArgumentException(
                    "Question ID is required.");
        }

        this.questionId = questionId;
        this.value = value == null ? "" : value.trim();
    }

    public String getQuestionId() {
        return questionId;
    }

    public String getValue() {
        return value;
    }
}
