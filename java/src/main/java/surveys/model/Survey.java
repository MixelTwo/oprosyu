package surveys.model;

import java.util.List;

public record Survey(long id, String title, String game, String build, String description,
                     List<QuestionData> questions) {}
