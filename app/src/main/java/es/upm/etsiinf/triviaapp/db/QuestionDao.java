package es.upm.etsiinf.triviaapp.db;

import java.util.List;

import es.upm.etsiinf.triviaapp.modelData.Question;

public interface QuestionDao {

    //Inserta un conjunto de preguntas ignorando duplicados. Devuelve numero q se insertaron
    int insertAll(List<Question> questions);

    //Inserta una pregunta. Devuleve id o -1 si existe
    long insert(Question question);

    //Devuelve la pregunta con es id o null si no existe
    Question getById(long id);

    //Preguntas de una categoria sin responder
    List<Question> getUnanswered(int categoryId, int limit);

    int countByCategory(int categoryId);
    int countUnanswered(int categoryId);

    //Modifica pregunta. Devuelve true si actualizo fila
    boolean update(Question question);

    boolean markAnswered(long id);

    //Vuelve a dejar jugables las preguntas
    int resetAnswered(int categoryId);
    boolean delete(long id);

    void saveCategoryImage(int categoryId, String path);

    //Duevuelve la ruta o null si no se ha descargado
    String getCategoryImagePath(int categoryId);

    List<Question> getAllByCategory(int categoryId);
}
