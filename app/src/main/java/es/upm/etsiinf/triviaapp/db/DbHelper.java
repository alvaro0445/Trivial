package es.upm.etsiinf.triviaapp.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;


/**
 * Gestor de la base de datos local SQLite
 * Extiende de SWLiteOpenHelper para crear  las tablas necesarias la primera vez que la app
 * accede a la base de datos
 */
public class DbHelper extends SQLiteOpenHelper {

    //Nombre fichero fisico de la base de datos almacenado en el dir de la app
    public static final String DATABASE_NAME = "trivia.db";

    //Version actual del esquema de la base de datos
    public static final int DATABASE_VERSION = 1;

    /**
     * Sentencia SQL para crear tabla de preguntas, incluye la restriccion UNIQUE para evitar
     * preguntas repetidas y el campo Answered para determinar si 0 = sin responder o 1 = ya jugada
     */
    private static final String SQL_CREATE_QUESTIONS =
                "CREATE TABLE " +
                TriviaContract.QuestionEntry.TABLE_NAME +
                " (" +
                TriviaContract.QuestionEntry._ID +
                " INTEGER PRIMARY KEY, " +
                TriviaContract.QuestionEntry.COLUMN_QUESTION +
                " TEXT NOT NULL UNIQUE, " +
                TriviaContract.QuestionEntry.COLUMN_CATEGORY_ID +
                " INTEGER NOT NULL, " +
                TriviaContract.QuestionEntry.COLUMN_CORRECT +
                " TEXT NOT NULL, " +
                TriviaContract.QuestionEntry.COLUMN_INCORRECT1 +
                " TEXT, " +
                TriviaContract.QuestionEntry.COLUMN_INCORRECT2 +
                " TEXT, " +
                TriviaContract.QuestionEntry.COLUMN_INCORRECT3 +
                " TEXT, " +
                TriviaContract.QuestionEntry.COLUMN_ANSWERED +
                " INTEGER NOT NULL DEFAULT 0" +
                ")";

    //Sentencia SQL para crear taba de categorias donde guarda imagen por categoria
    private static final String SQL_CREATE_CATEGORIES =
            "CREATE TABLE " +
            TriviaContract.CategoryEntry.TABLE_NAME +
            " (" +
            TriviaContract.CategoryEntry._ID +
            " INTEGER PRIMARY KEY, " +
            TriviaContract.CategoryEntry.COLUMN_IMAGE_PATH +
            " TEXT"+
            ")";

    /**
     * Constructor del helper de  base de datos
     * @param context Contexto de la apliacion
     */
    public DbHelper(Context context){
        super(
                context,
                DATABASE_NAME,
                null,
                DATABASE_VERSION
        );
    }

    /**
     * Se ejecuta una vez cuando se crea la BD por primera vez
     * @param db Instanaci de la base da datos sobre la que se crean las tablas
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_CATEGORIES);
        db.execSQL(SQL_CREATE_QUESTIONS);
    }

    /**
     * Se invoca si la version se incrementa respecto a la anterior
     * @param db La base de datos
     * @param oldVersion La version antigua
     * @param newVersion La nueva version
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        throw new SQLiteException(
                "Migración no implementada: " +
                        oldVersion +
                        " -> " +
                        newVersion
        );
    }

    /**
     * Se invoca si la version se disminuye respecto a la anterior
     * @param db La base de datos
     * @param oldVersion La version antigua
     * @param newVersion La nueva version
     */
    @Override
    public void onDowngrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion
    ) {

        throw new SQLiteException(
                "Descenso de versión no soportado: " +
                        oldVersion +
                        " -> " +
                        newVersion
        );
    }

}
