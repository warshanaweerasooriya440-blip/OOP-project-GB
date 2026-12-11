package g69;

import java.util.List;

public class Demo {

    public static void main(String[] args)
            throws Exception {

        List<Question> questions = List.of(

            new Question(
                    "Q1",
                    "The learning outcomes were clearly communicated.",
                    Question.Type.RATING,
                    true,
                    List.of()),

            new Question(
                    "Q2",
                    "Overall workload?",
                    Question.Type.MCQ,
                    true,
                    List.of(
                            "Too light",
                            "Appropriate",
                            "Heavy, but manageable",
                            "Overwhelming")),

            new Question(
                    "Q3",
                    "Suggestions for improvement?",
                    Question.Type.TEXT,
                    false,
                    List.of())
        );

        FormViewModel form = new FormViewModel(
                "EC1022",
                "Lecturer in Charge",
                "Semester 1",
                questions);

        SubmissionService service =
                new SubmissionService();

        service.registerSession(
                "G69-DEMO-001", form);

        FeedbackFormController controller =
                new FeedbackFormController(service);

        System.out.println(
                controller.showCodeEntry());

        System.out.println(
                controller.verifyCode("G69-DEMO-001"));

        FormViewModel loaded =
                controller.showForm("G69-DEMO-001");

        System.out.println(
                "Form: "
                + loaded.getModuleName()
                + " | "
                + loaded.getLecturerName()
                + " | "
                + loaded.getSemester());

        SubmissionRequest request =
                new SubmissionRequest(
                        "G69-DEMO-001",
                        List.of(
                                new Answer("Q1", "5"),
                                new Answer("Q2", "Appropriate"),
                                new Answer(
                                        "Q3",
                                        "More worked examples would help.")
                        ));

        System.out.println(
                controller.submit(request));

        System.out.println(
                "Stored anonymous responses: "
                + service.getStoredResponseCount());
    }
}
