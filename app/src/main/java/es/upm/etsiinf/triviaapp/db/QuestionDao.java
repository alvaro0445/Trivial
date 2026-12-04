package es.upm.etsiinf.triviaapp.db;

import java.util.List;

import es.upm.etsiinf.triviaapp.modelData.Question;

/**
 *  Interfaz que define operaciones de manipulacion y acceso a a BD
 */
public interface QuestionDao {

    /**
     * Inserta un conjunto de preguntas ignorando duplicados. Devuelve numero q se insertaron
     *
     * @param questions  Lista de preguntas a almacenar
     * @return Numero total de preguntas insertads efedctivamente
     */
    int insertAll(List<Question> questions);


    /**
     *Inserta una pregunta si no exite previamente
     * @param question Preguta a insertar
     * @return Identificador asignado a fila insertada o -1 si existia
     */
    long insert(Question question);

    /**
     * Recupera una pregunta concreta a partir de su clave primaria.
     *
     * @param id Identificador únic de la pregunta
     * @return Pregunta correspondiente, o null si no existe.
     */
    Question getById(long id);

    /**
     * Obtiene preguntas aún no respondidas de una categoría
     *
     * @param categoryId Identificador de la categoría a consultar.
     * @param limit Número máximo de preguntas a devolver (por ejemplo, 10 por partida).
     * @return Lista de preguntas jugables disponibles.
     */
    List<Question> getUnanswered(int categoryId, int limit);

    /**
     * Cuenta el número total de preguntas almacenadas (respondidas o no) en una categoría.
     *
     * @param categoryId Identificador de la categoría.
     * @return Total de preguntas guardadas en dicha categoría.
     */
    int countByCategory(int categoryId);

    /**
     * Cuenta cuántas preguntas quedan pendientes de responder en una categoría.
     *
     * @param categoryId Identificador de la categoría.
     * @return Número de preguntas con respondida = 0.
     */
    int countUnanswered(int categoryId);

    /**
     * Actualiza el enunciado y las respuestas de una pregunta ya existente.
     *
     * @param question Pregunta original y los nuevos valores.
     * @return true i se modificó alguna fila;¡ o false en caso contrario.
     */
    boolean update(Question question);

    /**
     * Marca una pregunta como ya respondida respondida = 1
     *
     * @param id Identificador de la pregunta jugada.
     * @return true si se actualizó correctamente.
     */
    boolean markAnswered(long id);

    /**
     * Reinicia el estado de todas las preguntas de una categoría ({@code respondida = 0})
     * para que vuelvan a estar disponibles cuando el usuario las ha completado todas.
     *
     * @param categoryId Identificador de la categoría a reiniciar.
     * @return Número de preguntas restablecidas.
     */
    int resetAnswered(int categoryId);

    /**
     * Elimina  una pregunta de la base de datos.
     *
     * @param id Identificador de la pregunta a borrar.
     * @return true si la fila fue eliminada o false si no existía.
     */
    boolean delete(long id);

    /**
     * Guarda la ruta del archivo de imagen local asociado a una categoría.
     *
     * @param categoryId Identificador de la categoría.
     * @param path       Ruta absoluta en el almacenamiento  del dispositivo.
     */
    void saveCategoryImage(int categoryId, String path);

    /**
     * Recupera la ruta local de la imagen asociada a una categoría.
     *
     * @param categoryId Identificador de la categoría.
     * @return Ruta del fichero guardado, o null si aún no se ha descargado.
     */
    String getCategoryImagePath(int categoryId);

    /**
     * Devuelve todas las preguntas pertenecientes a una categoría (tanto respondidas como pendientes).
     * Se utiliza para listar y editar las preguntas creadas por el usuario.
     *
     * @param categoryId Identificador de la categoría
     * @return Lista completa de preguntas de esa categoría.
     */
    List<Question> getAllByCategory(int categoryId);
}