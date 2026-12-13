package surveys.model;

import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QuestionTest {
    @Test
    void singleChoice() {
        Summary result = question("single").summarize(
                List.of(List.of("A"), List.of("B"), List.of("A"), List.of("A")));
        assertEquals(4, result.count());
        assertEquals(List.of(new Summary.Row("A", 3, 75.0),
                new Summary.Row("B", 1, 25.0), new Summary.Row("C", 0, 0.0)), result.rows());
    }

    @Test
    void multipleChoice() {
        Summary result = question("multiple").summarize(List.of(List.of("A", "B"), List.of("A")));
        assertEquals(2, result.count());
        assertEquals(List.of(new Summary.Row("A", 2, 100.0),
                new Summary.Row("B", 1, 50.0), new Summary.Row("C", 0, 0.0)), result.rows());
    }

    @Test
    void scale() {
        Summary result = question("scale").summarize(List.of(List.of("2"), List.of("3"), List.of("4")));
        assertEquals(3.0, result.mean(), 0.000001);
        assertEquals(List.of(0, 1, 1, 1, 0), result.rows().stream().map(Summary.Row::count).toList());
    }

    @Test
    void text() {
        Summary result = question("text").summarize(List.of(List.of("Удобно"), List.of("Сложно")));
        assertEquals(2, result.count());
        assertEquals(List.of("Удобно", "Сложно"), result.texts());
    }

    @Test
    void emptyAnswers() {
        for (String type : List.of("single", "multiple", "scale", "text")) {
            Summary result = question(type).summarize(List.of());
            assertEquals(0, result.count());
            assertNull(result.mean());
            assertTrue(result.texts().isEmpty());
            assertEquals(type.equals("scale") ? 5 : type.equals("text") ? 0 : 3, result.rows().size());
            for (Summary.Row row : result.rows()) {
                assertEquals(0, row.count());
                assertEquals(0.0, row.percent());
            }
        }
    }

    private Question question(String type) {
        List<String> options = type.equals("single") || type.equals("multiple")
                ? List.of("A", "B", "C") : List.of();
        return Question.of(new QuestionData(1, "Вопрос", type, options));
    }
}
