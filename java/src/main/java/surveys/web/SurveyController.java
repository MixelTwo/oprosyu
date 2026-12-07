package surveys.web;

import org.springframework.web.bind.annotation.*;
import surveys.model.*;
import surveys.repository.SurveyRepository;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashSet;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/surveys")
public class SurveyController {
    private final SurveyRepository repository;

    public SurveyController(SurveyRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public long create(@RequestBody Survey survey) {
        if (blank(survey.title()) || blank(survey.game()) || blank(survey.build())
                || survey.description() == null || survey.questions() == null || survey.questions().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        for (QuestionData question : survey.questions()) {
            if (question == null || blank(question.title()) || blank(question.type()) || question.options() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }
            if (List.of("single", "multiple").contains(question.type())) {
                if (question.options().size() < 2 || question.options().stream().anyMatch(SurveyController::blank)
                        || new HashSet<>(question.options()).size() != question.options().size()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
                }
            } else if (!List.of("scale", "text").contains(question.type()) || !question.options().isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }
        }
        return repository.create(survey);
    }

    @GetMapping
    public List<SurveyItem> list() {
        return repository.list();
    }
    @GetMapping("/{id}")
    public Survey get(@PathVariable long id) {
        Survey survey = repository.get(id);
        if (survey == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return survey;
    }

    @PostMapping("/{id}/answers")
    public boolean submit(@PathVariable long id, @RequestBody Map<Long, List<String>> answers) {
        Survey survey = get(id);
        if (answers.size() != survey.questions().size()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        for (QuestionData question : survey.questions()) {
            List<String> values = answers.get(question.id());
            if (values == null || values.isEmpty() || (!question.type().equals("multiple") && values.size() != 1)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }
            if (values.stream().anyMatch(SurveyController::blank) || new HashSet<>(values).size() != values.size()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }
            if (question.type().equals("scale") && !List.of("1", "2", "3", "4", "5").containsAll(values)
                    || (question.type().equals("single") || question.type().equals("multiple")) && !question.options().containsAll(values)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }
        }
        repository.submit(id, answers);
        return true;
    }

    @GetMapping("/{id}/results")
    public List<Summary> results(@PathVariable long id) {
        List<Summary> results = new ArrayList<>();
        for (QuestionData question : get(id).questions()) {
            results.add(Question.of(question).summarize(repository.answers(question.id())));
        }
        return results;
    }

    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable long id) {
        repository.delete(id);
        return true;
    }

    private static boolean blank(String value) {
        return value == null || value.codePoints()
                .allMatch(codePoint -> Character.isWhitespace(codePoint) || Character.isSpaceChar(codePoint));
    }
}

