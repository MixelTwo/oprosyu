package surveys.model;

import java.util.List;

public class ChoiceQuestion extends Question {
    public ChoiceQuestion(QuestionData data) {
        super(data);
    }

    @Override
    public Summary summarize(List<List<String>> answers) {
        return new Summary(answers.size(), distribution(data.options(), answers), null, List.of());
    }
}
