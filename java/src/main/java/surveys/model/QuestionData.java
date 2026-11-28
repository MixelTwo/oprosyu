package surveys.model;

import java.util.List;

public record QuestionData(long id, String title, String type, List<String> options) {}
