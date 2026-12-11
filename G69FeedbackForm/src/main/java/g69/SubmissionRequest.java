package g69;

import java.util.List;

public class SubmissionRequest {

    private final String accessCode;
    private final List<Answer> answers;

    public SubmissionRequest(String accessCode,
                            List<Answer> answers) {

        this.accessCode = accessCode == null
                ? ""
                : accessCode.trim();

        this.answers = answers == null
                ? List.of()
                : List.copyOf(answers);
    }

    public String getAccessCode() {
        return accessCode;
    }

    public List<Answer> getAnswers() {
        return answers;
    }
}
