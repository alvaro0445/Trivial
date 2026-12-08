package es.upm.etsiinf.triviaapp.db;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;

import java.net.BindException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import es.upm.etsiinf.triviaapp.modelData.Question;

/**
 * Implementacion en SQLite de QuestionDao
 * Permite el acces a la base de datos con consultas y cursores para gestioanr
 * pregutnas e imagenes
 */
public class SQLiteQuestionDao implements QuestionDao{
    private final DbHelper helper;

    //Proyeccion con todas las columnas de la tabla de preguntas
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

    /**
     * Constructor del DAO
     *
     * @param helper Gestor de apertura y creacion de la base de datos SQLite
     */
    public SQLiteQuestionDao(DbHelper helper) {
        this.helper = helper;
    }

    /**
     * Convierte un objeto Question en un ContentValues para insertar o actualizar en SQLite
     */
    private ContentValues toContentValues(Question question){
        ContentValues values= new ContentValues();
        values.put(TriviaContract.QuestionEntry.COLUMN_QUESTION,question.getQuestion());
        values.put(TriviaContract.QuestionEntry.COLUMN_CATEGORY_ID,question.getCategoryId());
        values.put(TriviaContract.QuestionEntry.COLUMN_CORRECT,question.getCorrectAnswer());
        values.put(TriviaContract.QuestionEntry.COLUMN_INCORRECT1,question.getIncorrect(0));
        values.put(TriviaContract.QuestionEntry.COLUMN_INCORRECT2,question.getIncorrect(1));
        values.put(TriviaContract.QuestionEntry.COLUMN_INCORRECT3,question.getIncorrect(2));
            values.put(TriviaContract.QuestionEntry.COLUMN_ANSWERED,question.isAnswered() ? 1 : 0);

        return values;
    }

    //Reconstruye un objeto Question a partir de la fila actual de un Cursor
    private Question toQuestion(Cursor cursor, int idIndex, int questionIndex,
                                int categoryIdIndex, int correctIndex, int inc1Index, int inc2Index,
                                int inc3Index,int answeredIndex){
        Question q = new Question();

        q.setId(cursor.getLong(idIndex));
        q.setQuestion(cursor.getString(questionIndex));
        q.setCategoryId(cursor.getInt(categoryIdIndex));
        q.setCorrectAnswer(cursor.getString(correctIndex));
        List<String> incorrects = new ArrayList<>();
        incorrects.add(cursor.getString(inc1Index));
        incorrects.add(cursor.getString(inc2Index));
        incorrects.add(cursor.getString(inc3Index));
        q.setIncorrectAnswers(incorrects);
        q.setAnswered(cursor.getInt(answeredIndex) == 1);

        return q;
    }

    //Inserta un lote de preguntas, ignora dupicados y actualiza el ID en cada objeto insertado
    @Override
    public int insertAll(List<Question> questions) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        int inserted=0;
        try{
            for(Question question : questions){
              long insertedId = db.insertWithOnConflict(
                        TriviaContract.QuestionEntry.TABLE_NAME,
                        null,
                        toContentValues(question),
                        SQLiteDatabase.CONFLICT_IGNORE
                );
                if (insertedId != -1L) {
                    question.setId(insertedId);
                    inserted++;
                }
            }
            db.setTransactionSuccessful();
        } finally{
            db.endTransaction();
        }
        return inserted;
    }

    //Inserta una unica pregunta en la tabla (para preguntas personalizadas)
    @Override
    public long insert(Question question) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues values = toContentValues(question);
        return db.insertWithOnConflict(TriviaContract.QuestionEntry.TABLE_NAME,
                null,values,SQLiteDatabase.CONFLICT_IGNORE);
    }

    //Recupera una pregunta concreta por su ID
    @Override
    public Question getById(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        String selection = TriviaContract.QuestionEntry._ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};

        try (Cursor cursor = db.query(
                TriviaContract.QuestionEntry.TABLE_NAME,
                PROJECTION,
                selection,
                selectionArgs,
                null,
                null,
                null,
                "1"
        )){
            if (!cursor.moveToFirst()) {
                return null;
            }

            int idIndex = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry._ID));
            int questionIndex = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry.COLUMN_QUESTION));
            int categoryIdIndex = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry.COLUMN_CATEGORY_ID));
            int correctIndex = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry.COLUMN_CORRECT));
            int inc1Index = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry.COLUMN_INCORRECT1));
            int inc2Index = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry.COLUMN_INCORRECT2));
            int inc3Index = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry.COLUMN_INCORRECT3));
            int answeredIndex = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry.COLUMN_ANSWERED));
            return toQuestion( cursor, idIndex,  questionIndex,
             categoryIdIndex,  correctIndex,  inc1Index,  inc2Index,
             inc3Index, answeredIndex);
        }
    }

    //Obtiene hasta un limite de preguntas no respondidas de una categoria de orden aleatorio
    @Override
    public List<Question> getUnanswered(int categoryId, int limit) {
        List<Question> res = new ArrayList<>();

        SQLiteDatabase db = helper.getReadableDatabase();
        String selection = TriviaContract.QuestionEntry.COLUMN_CATEGORY_ID + " = ? AND " +
                             TriviaContract.QuestionEntry.COLUMN_ANSWERED + " = 0";

        String[] selectionArgs = {String.valueOf(categoryId)};
        String orderBy = "RANDOM()";

        try (Cursor cursor = db.query(
                TriviaContract.QuestionEntry.TABLE_NAME,
                PROJECTION,
                selection,
                selectionArgs,
                null,
                null,
                orderBy,
                String.valueOf(limit)
        )){

            int idIndex = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry._ID));
            int questionIndex = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry.COLUMN_QUESTION));
            int categoryIdIndex = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry.COLUMN_CATEGORY_ID));
            int correctIndex = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry.COLUMN_CORRECT));
            int inc1Index = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry.COLUMN_INCORRECT1));
            int inc2Index = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry.COLUMN_INCORRECT2));
            int inc3Index = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry.COLUMN_INCORRECT3));
            int answeredIndex = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry.COLUMN_ANSWERED));
            while (cursor.moveToNext()){
                res.add(toQuestion( cursor, idIndex,  questionIndex,
                        categoryIdIndex,  correctIndex,  inc1Index,  inc2Index,
                        inc3Index, answeredIndex));
            }
        }
        return res;
    }

    //Devuelve el numero de total preguntas en una categoria
    @Override
    public int countByCategory(int categoryId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        String selection = TriviaContract.QuestionEntry.COLUMN_CATEGORY_ID + " = ?";
        String[] selectionArgs = {String.valueOf(categoryId)};

        return (int) DatabaseUtils.queryNumEntries(
                db,
                TriviaContract.QuestionEntry.TABLE_NAME,
                selection,
                selectionArgs
        );
    }

    //Devuelve numero de preguntas pendientes de responder
    @Override
    public int countUnanswered(int categoryId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        String selection = TriviaContract.QuestionEntry.COLUMN_CATEGORY_ID + " = ? AND "
                + TriviaContract.QuestionEntry.COLUMN_ANSWERED + " = 0";
        String[] selectionArgs = {String.valueOf(categoryId)};

        return (int) DatabaseUtils.queryNumEntries(
                db,
                TriviaContract.QuestionEntry.TABLE_NAME,
                selection,
                selectionArgs
        );
    }

    //Actualiza todos los campos de una pregunta existente por su ID
    @Override
    public boolean update(Question question) {
        SQLiteDatabase db = helper.getWritableDatabase();
        String selection = TriviaContract.QuestionEntry._ID + " = ?";
        String[] selectionArgs = {String.valueOf(question.getId())};
        int updatedRows = db.update(
                TriviaContract.QuestionEntry.TABLE_NAME,
                toContentValues(question),
                selection,
                selectionArgs
        );

        return updatedRows > 0;
    }

    //Marca pregunta como marcada tras jugarla
    @Override
    public boolean markAnswered(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(TriviaContract.QuestionEntry.COLUMN_ANSWERED,1);
        String selection = TriviaContract.QuestionEntry._ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};
        int updatedRows = db.update(
                TriviaContract.QuestionEntry.TABLE_NAME,
                values,
                selection,
                selectionArgs
        );

        return updatedRows > 0;
    }

    //Reinicia estado de todas las preguntas de una categoria cuando se han agotado preguntas disponibles
    @Override
    public int resetAnswered(int categoryId) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(TriviaContract.QuestionEntry.COLUMN_ANSWERED,0);
        String selection = TriviaContract.QuestionEntry.COLUMN_CATEGORY_ID + " = ?";
        String[] selectionArgs = {String.valueOf(categoryId)};
        return db.update(
                TriviaContract.QuestionEntry.TABLE_NAME,
                values,
                selection,
                selectionArgs
        );
    }

    //Elimina una pregunta
    @Override
    public boolean delete(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();

        String selection = TriviaContract.QuestionEntry._ID + " = ?";

        String[] selectionArgs = {String.valueOf(id)};

        int deletedRows = db.delete(
                TriviaContract.QuestionEntry.TABLE_NAME,
                selection,
                selectionArgs
        );

        return deletedRows > 0;
    }

    //Lista preguntas de una categoria
    @Override
    public List<Question> getAllByCategory(int categoryId) {
        List<Question> res = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();

        String selection = TriviaContract.QuestionEntry.COLUMN_CATEGORY_ID + " = ?";
        String[] selectionArgs = {String.valueOf(categoryId)};
        String orderBy = TriviaContract.QuestionEntry._ID + " DESC";

        try(Cursor cursor =db.query(
                        TriviaContract.QuestionEntry.TABLE_NAME,
                        PROJECTION,
                        selection,
                        selectionArgs,
                        null,
                        null,
                        orderBy
        )){

            int idIndex = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry._ID));
            int questionIndex = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry.COLUMN_QUESTION));
            int categoryIdIndex = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry.COLUMN_CATEGORY_ID));
            int correctIndex = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry.COLUMN_CORRECT));
            int inc1Index = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry.COLUMN_INCORRECT1));
            int inc2Index = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry.COLUMN_INCORRECT2));
            int inc3Index = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry.COLUMN_INCORRECT3));
            int answeredIndex = cursor.getColumnIndexOrThrow((TriviaContract.QuestionEntry.COLUMN_ANSWERED));
            while (cursor.moveToNext()){
                res.add(toQuestion( cursor, idIndex,  questionIndex,
                        categoryIdIndex,  correctIndex,  inc1Index,  inc2Index,
                        inc3Index, answeredIndex));
            }
        }

        return res;
    }

    //Gurada o actualiza la ruta local de la imagen descargada para una categoria
    @Override
    public void saveCategoryImage(int categoryId, String path) {
        SQLiteDatabase db = helper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(TriviaContract.CategoryEntry._ID, categoryId);
        values.put(TriviaContract.CategoryEntry.COLUMN_IMAGE_PATH, path);

        db.insertWithOnConflict(
                TriviaContract.CategoryEntry.TABLE_NAME,
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
        );
    }

    //* Recupera la ruta en almacenamiento interno de la imagen asociada a una categoría.
    @Override
    public String getCategoryImagePath(int categoryId) {
        SQLiteDatabase db = helper.getReadableDatabase();

        String selection = TriviaContract.CategoryEntry._ID + " = ?";
        String[] selectionArgs = {String.valueOf(categoryId)};

        try (Cursor cursor = db.query(
                TriviaContract.CategoryEntry.TABLE_NAME,
                null,
                selection,
                selectionArgs,
                null,
                null,
                null
        )) {
            if (cursor.moveToFirst()) {
                return cursor.getString(cursor.getColumnIndexOrThrow(
                        TriviaContract.CategoryEntry.COLUMN_IMAGE_PATH));
            }
        }

        return "";
    }
}
