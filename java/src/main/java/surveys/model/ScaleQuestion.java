package surveys.model;

import java.util.List;

public class ScaleQuestion extends Question {
    public ScaleQuestion(QuestionData data) {
        super(data);
    }

    @Override
    public Summary summarize(List<List<String>> answers) {
        Double mean = answers.isEmpty() ? null : answers.stream()
                .mapToInt(a -> Integer.parseInt(a.getFirst())).average().orElseThrow();
        return new Summary(answers.size(), distribution(List.of("1", "2", "3", "4", "5"), answers),
                mean, List.of());
    }
}
