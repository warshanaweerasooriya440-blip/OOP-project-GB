package g69;

public class FeedbackFormController {

    private final SubmissionService submissionService;
    private String currentCode = "";

    public FeedbackFormController(
            SubmissionService submissionService) {

        if (submissionService == null) {
            throw new IllegalArgumentException(
                    "SubmissionService is required.");
        }

        this.submissionService = submissionService;
    }

    public String showCodeEntry() {

        return "Enter the single-use feedback access code "
                + "provided for your module.";
    }

    public String verifyCode(String code) {

        if (submissionService.verifyCode(code)) {

            currentCode = code.trim();

            return "Access code accepted.";
        }

        currentCode = "";

        return "Invalid, used, or closed access code. "
                + "Please check the code.";
    }

    public FormViewModel showForm(String sessionId)
            throws FeedbackException {

        String code = (sessionId == null
                || sessionId.isBlank())
                ? currentCode
                : sessionId.trim();

        FormViewModel form =
                submissionService.openSession(code);

        currentCode = code;

        return form;
    }

    public String submit(SubmissionRequest request) {

        try {

            if (request == null) {
                return "Submission failed: request is empty.";
            }

            SubmissionRequest normalized =
                    new SubmissionRequest(
                            request.getAccessCode().isBlank()
                                    ? currentCode
                                    : request.getAccessCode(),
                            request.getAnswers());

            submissionService.submit(normalized);

            currentCode = "";

            return "Thank you. Your feedback has been "
                    + "submitted successfully.";

        } catch (FeedbackException ex) {

            return "Submission failed: "
                    + ex.getMessage();
        }
    }
}
