package surveys.model;

import java.util.*;

public abstract class Question implements Summarizable {
    protected final QuestionData data;

    protected Question(QuestionData data) {
        this.data = data;
    }

    public static Question of(QuestionData data) {
        return switch (data.type()) {
            case "single", "multiple" -> new ChoiceQuestion(data);
            case "scale" -> new ScaleQuestion(data);
            case "text" -> new TextQuestion(data);
            default -> throw new IllegalArgumentException("Неизвестный тип вопроса");
        };
    }

    protected List<Summary.Row> distribution(List<String> options, List<List<String>> answers) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String option : options) counts.put(option, 0);
        for (List<String> answer : answers) {
            for (String value : answer) counts.merge(value, 1, Integer::sum);
        }
        List<Summary.Row> rows = new ArrayList<>();
        counts.forEach((label, count) -> rows.add(new Summary.Row(label, count,
                answers.isEmpty() ? 0 : count * 100.0 / answers.size())));
        return rows;
    }
}
