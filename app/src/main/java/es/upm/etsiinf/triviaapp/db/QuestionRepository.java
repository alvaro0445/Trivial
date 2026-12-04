package es.upm.etsiinf.triviaapp.db;

import android.content.Context;

import java.util.List;

import es.upm.etsiinf.triviaapp.modelData.Question;

public class QuestionRepository {
    private final DbHelper helper;
    private final QuestionDao dao;

    public QuestionRepository(Context context){
        Context appContext = context.getApplicationContext();
        helper = new DbHelper(appContext);
        dao = new SQLiteQuestionDao(helper);
    }
    public int addQuestions(List<Question> questions){
        return dao.insertAll(questions);
    }
    public long addQuestion(Question question){
        return dao.insert(question);
    }
    public Question getQuestionById(long id) {
        return dao.getById(id);
    }
    public List<Question> getQuestionsAvailable(int categoryId, int limit){
        return dao.getUnanswered(categoryId, limit);
    }
    public int getTotalCountByCategory(int categoryId) {
        return dao.countByCategory(categoryId);
    }
    public int getUnansweredCountByCategory(int categoryId) {
        return dao.countUnanswered(categoryId);
    }
    public boolean updateQuestion(Question question) {
        return dao.update(question);
    }
    public boolean markQuestionAsAnswered(long id) {
        return dao.markAnswered(id);
    }
    public int resetPlayable(int categoryId){
        return dao.resetAnswered(categoryId);
    }
    public boolean deleteQuestion(long id) {
        return dao.delete(id);
    }
    public void close() {
        helper.close();
    }

    public void saveCategoryImage(int categoryId, String path) {
        dao.saveCategoryImage(categoryId, path);
    }

    public String getCategoryImagePath(int categoryId) {
        return dao.getCategoryImagePath(categoryId);
    }

    public List<Question> getAllByCategory(int categoryId) {
        return dao.getAllByCategory(categoryId);
    }
}
