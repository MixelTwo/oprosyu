package surveys.model;

import java.util.List;

public interface Summarizable {
    Summary summarize(List<List<String>> answers);
}
