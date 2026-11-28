package surveys.web;

import org.springframework.web.bind.annotation.*;
import surveys.model.*;
import surveys.repository.SurveyRepository;

import java.util.List;

@RestController
@RequestMapping("/api/surveys")
public class SurveyController {
    private final SurveyRepository repository;

    public SurveyController(SurveyRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public long create(@RequestBody Survey survey) {
        return repository.create(survey);
    }

    @GetMapping
    public List<SurveyItem> list() {
        return repository.list();
    }
}
