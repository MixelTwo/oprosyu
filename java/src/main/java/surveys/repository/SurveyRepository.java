package surveys.repository;

import org.springframework.stereotype.Repository;
import surveys.model.*;

import java.util.*;

@Repository
public class SurveyRepository {
    private final List<Survey> surveys = new ArrayList<>(List.of(
            new Survey(1, "Первый плейтест", "Прототип игры", "0.1", "Оценка управления", List.of())));

    public long create(Survey survey) {
        long id = surveys.size() + 1;
        surveys.add(new Survey(id, survey.title(), survey.game(), survey.build(),
                survey.description(), survey.questions()));
        return id;
    }

    public List<SurveyItem> list() {
        return surveys.stream().map(s -> new SurveyItem(s.id(), s.title(), s.game(), s.build(), 0)).toList();
    }
}
