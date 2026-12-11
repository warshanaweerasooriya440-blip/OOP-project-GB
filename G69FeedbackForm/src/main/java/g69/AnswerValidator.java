package g69;

import java.util.*;

public class AnswerValidator {

    public void validate(List<Question> questions,
                         List<Answer> answers)
            throws FeedbackException {

        if (questions == null || questions.isEmpty()) {
            throw new FeedbackException(
                    "The feedback form has no questions.");
        }

        Map<String, Answer> answerMap = new HashMap<>();

        if (answers != null) {
            for (Answer answer : answers) {

                if (answer == null) {
                    continue;
                }

                if (answerMap.put(
                        answer.getQuestionId(), answer) != null) {

                    throw new FeedbackException(
                            "An answer was provided more than once for question "
                            + answer.getQuestionId());
                }
            }
        }

        for (Question q : questions) {

            Answer a = answerMap.get(q.getId());

            String value = a == null
                    ? ""
                    : a.getValue();

            if (q.isCompulsory() && value.isBlank()) {
                throw new FeedbackException(
                        "Please answer the required question: "
                        + q.getId());
            }

            if (value.isBlank()) {
                continue;
            }

            switch (q.getType()) {

                case RATING:

                    try {
                        int rating = Integer.parseInt(value);

                        if (rating < 1 || rating > 5) {
                            throw new NumberFormatException();
                        }

                    } catch (NumberFormatException ex) {
                        throw new FeedbackException(
                                "Rating for " + q.getId()
                                + " must be a number from 1 to 5.");
                    }

                    break;

                case MCQ:

                    if (!q.getOptions().contains(value)) {
                        throw new FeedbackException(
                                "Please select a listed option for "
                                + q.getId());
                    }

                    break;

                case TEXT:

                    if (value.length() > 250) {
                        throw new FeedbackException(
                                "Text answer for " + q.getId()
                                + " must not exceed 250 characters.");
                    }

                    break;
            }
        }

        for (String id : answerMap.keySet()) {

            boolean found = questions.stream()
                    .anyMatch(q -> q.getId().equals(id));

            if (!found) {
                throw new FeedbackException(
                        "Unknown question: " + id);
            }
        }
    }
}
