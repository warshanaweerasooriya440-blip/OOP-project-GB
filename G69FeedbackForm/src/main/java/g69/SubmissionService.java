package g69;

import java.util.*;

public class SubmissionService {

    private final Map<String, FormViewModel> sessions =
            new HashMap<>();

    private final Set<String> validCodes = new HashSet<>();
    private final Set<String> usedCodes = new HashSet<>();
    private final Set<String> closedCodes = new HashSet<>();

    private final List<List<Answer>> storedResponses =
            new ArrayList<>();

    private final AnswerValidator validator =
            new AnswerValidator();

    public void registerSession(String code,
                               FormViewModel form) {

        if (code == null || code.isBlank() || form == null) {
            throw new IllegalArgumentException(
                    "Code and form are required.");
        }

        String c = code.trim();

        validCodes.add(c);
        sessions.put(c, form);
    }

    public boolean verifyCode(String code) {

        String c = code == null ? "" : code.trim();

        return validCodes.contains(c)
                && !usedCodes.contains(c)
                && !closedCodes.contains(c);
    }

    public FormViewModel openSession(String code)
            throws FeedbackException {

        String c = code == null ? "" : code.trim();

        if (!validCodes.contains(c)) {
            throw new InvalidAccessCodeException(
                    "Invalid access code.");
        }

        if (closedCodes.contains(c)) {
            throw new SessionClosedException(
                    "This feedback session is closed.");
        }

        if (usedCodes.contains(c)) {
            throw new DuplicateSubmissionException(
                    "This access code has already been used.");
        }

        return sessions.get(c);
    }

    public void submit(SubmissionRequest request)
            throws FeedbackException {

        if (request == null) {
            throw new FeedbackException(
                    "Submission request cannot be empty.");
        }

        String code = request.getAccessCode();

        FormViewModel form = openSession(code);

        validator.validate(
                form.getQuestions(),
                request.getAnswers());

        usedCodes.add(code);

        storedResponses.add(
                List.copyOf(request.getAnswers()));
    }

    public void closeSession(String code) {

        if (code != null) {
            closedCodes.add(code.trim());
        }
    }

    public int getStoredResponseCount() {
        return storedResponses.size();
    }
}
