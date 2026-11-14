package es.upm.etsiinf.triviaapp.db;

import android.content.ContentValues;

import java.util.Collections;
import java.util.List;

import es.upm.etsiinf.triviaapp.modelData.Question;

public class SQLiteQuestionDao implements QuestionDao{
    private final DbHelper helper;

    private static final String[] PROJECTION ={
            TriviaContract.QuestionEntry._ID,
            TriviaContract.QuestionEntry.COLUMN_QUESTION,
            TriviaContract.QuestionEntry.COLUMN_CATEGORY_ID,
            TriviaContract.QuestionEntry.COLUMN_CORRECT,
            TriviaContract.QuestionEntry.COLUMN_INCORRECT1,
            TriviaContract.QuestionEntry.COLUMN_INCORRECT2,
            TriviaContract.QuestionEntry.COLUMN_INCORRECT3,
            TriviaContract.QuestionEntry.COLUMN_ANSWERED
    };

    public SQLiteQuestionDao(DbHelper helper) {
        this.helper = helper;
    }

    private ContentValues toContentValues(Question question){
        ContentValues values= new ContentValues();
        values.put(TriviaContract.QuestionEntry.COLUMN_QUESTION,question.getQuestion());
        values.put(TriviaContract.QuestionEntry.COLUMN_CATEGORY_ID,question.getCategoryId());
        values.put(TriviaContract.QuestionEntry.COLUMN_CORRECT,question.getCorrectAnswer());
        values.put(TriviaContract.QuestionEntry.COLUMN_INCORRECT1,question.getIncorrect(0));
        values.put(TriviaContract.QuestionEntry.COLUMN_INCORRECT2,question.getIncorrect(1));
        values.put(TriviaContract.QuestionEntry.COLUMN_INCORRECT3,question.getIncorrect(2));
        values.put(TriviaContract.QuestionEntry.COLUMN_INCORRECT1,question.getIncorrect(0));

    }

    @Override
    public int insertAll(List<Question> questions) {
        return 0;
    }

    @Override
    public long insert(Question question) {
        return 0;
    }

    @Override
    public Question getById(long id) {
        return null;
    }

    @Override
    public List<Question> getUnanswered(int categoryId, int limit) {
        return Collections.emptyList();
    }

    @Override
    public int countByCategory(int categoryId) {
        return 0;
    }

    @Override
    public int countUnanswered(int categoryId) {
        return 0;
    }

    @Override
    public boolean update(Question question) {
        return false;
    }

    @Override
    public boolean markAnswered(long id) {
        return false;
    }

    @Override
    public int resetAnswered(int categoryId) {
        return 0;
    }

    @Override
    public boolean delete(long id) {
        return false;
    }

    @Override
    public void saveCategoryImage(int categoryId, String path) {

    }

    @Override
    public String getCategoryImagePath(int categoryId) {
        return "";
    }
}
