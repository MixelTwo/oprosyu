package surveys.model;

import java.util.List;

public record Summary(int count, List<Row> rows, Double mean, List<String> texts) {
    public record Row(String label, int count, double percent) {}
}
