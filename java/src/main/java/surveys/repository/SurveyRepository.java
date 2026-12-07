package surveys.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import surveys.model.*;

import java.util.*;

@Repository
public class SurveyRepository {
    private final JdbcTemplate db;

    public SurveyRepository(JdbcTemplate db) {
        this.db = db;
    }

    public List<SurveyItem> list() {
        return db.query("SELECT s.*, (SELECT COUNT(*) FROM submissions WHERE survey_id=s.id) AS count FROM surveys s ORDER BY id DESC", (rs, n) ->
                new SurveyItem(rs.getLong("id"), rs.getString("title"), rs.getString("game"), rs.getString("build"), rs.getInt("count")));
    }

    @Transactional
    public long create(Survey survey) {
        db.update("INSERT INTO surveys(title,game,build,description) VALUES(?,?,?,?)",
                survey.title(), survey.game(), survey.build(), survey.description());
        long id = lastId();
        for (QuestionData question : survey.questions()) {
            db.update("INSERT INTO questions(survey_id,title,type) VALUES(?,?,?)", id, question.title(), question.type());
            long questionId = lastId();
            for (int i = 0; i < question.options().size(); i++) {
                db.update("INSERT INTO options(question_id,position,value) VALUES(?,?,?)", questionId, i, question.options().get(i));
            }
        }
        return id;
    }

    public Survey get(long id) {
        List<Survey> surveys = db.query("SELECT * FROM surveys WHERE id=?", (rs, n) ->
                new Survey(rs.getLong("id"), rs.getString("title"), rs.getString("game"), rs.getString("build"),
                        rs.getString("description"), List.of()), id);
        if (surveys.isEmpty()) return null;
        Survey survey = surveys.getFirst();
        List<QuestionData> questions = db.query("SELECT * FROM questions WHERE survey_id=? ORDER BY id", (rs, n) ->
                new QuestionData(rs.getLong("id"), rs.getString("title"), rs.getString("type"), List.of()), id);
        List<QuestionData> complete = new ArrayList<>();
        for (QuestionData question : questions) {
            List<String> options = db.queryForList("SELECT value FROM options WHERE question_id=? ORDER BY position",
                    String.class, question.id());
            complete.add(new QuestionData(question.id(), question.title(), question.type(), options));
        }
        return new Survey(id, survey.title(), survey.game(), survey.build(), survey.description(), complete);
    }

    @Transactional
    public void submit(long id, Map<Long, List<String>> answers) {
        db.update("INSERT INTO submissions(survey_id) VALUES(?)", id);
        long submissionId = lastId();
        for (var answer : answers.entrySet()) {
            for (String value : answer.getValue()) {
                db.update("INSERT INTO answers(submission_id,question_id,value) VALUES(?,?,?)",
                        submissionId, answer.getKey(), value);
            }
        }
    }

    public void delete(long id) {
        db.update("DELETE FROM surveys WHERE id=?", id);
    }

    public List<List<String>> answers(long questionId) {
        Map<Long, List<String>> grouped = new LinkedHashMap<>();
        db.query("SELECT submission_id,value FROM answers WHERE question_id=? ORDER BY submission_id", rs -> {
            grouped.computeIfAbsent(rs.getLong("submission_id"), key -> new ArrayList<>()).add(rs.getString("value"));
        }, questionId);
        return new ArrayList<>(grouped.values());
    }

    private long lastId() {
        return db.queryForObject("SELECT last_insert_rowid()", Long.class);
    }
}
