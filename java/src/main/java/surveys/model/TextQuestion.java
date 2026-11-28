package surveys.model;

import java.util.List;

public class TextQuestion extends Question {
    public TextQuestion(QuestionData data) {
        super(data);
    }

    @Override
    public Summary summarize(List<List<String>> answers) {
        return new Summary(answers.size(), List.of(), null,
                answers.stream().map(List::getFirst).toList());
    }
}
