package g69;

import java.util.List;

public class FormViewModel {

    private final String moduleName;
    private final String lecturerName;
    private final String semester;
    private final List<Question> questions;

    public FormViewModel(String moduleName,
                         String lecturerName,
                         String semester,
                         List<Question> questions) {

        this.moduleName = moduleName;
        this.lecturerName = lecturerName;
        this.semester = semester;

        this.questions = questions == null
                ? List.of()
                : List.copyOf(questions);
    }

    public String getModuleName() {
        return moduleName;
    }

    public String getLecturerName() {
        return lecturerName;
    }

    public String getSemester() {
        return semester;
    }

    public List<Question> getQuestions() {
        return questions;
    }
}
