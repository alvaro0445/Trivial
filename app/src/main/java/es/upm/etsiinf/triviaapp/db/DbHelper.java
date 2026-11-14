package es.upm.etsiinf.triviaapp.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import android.widget.TableRow;

public class DbHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "trivia.db";
    public static final int DATABASE_VERSION = 1;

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

    private static final String SQL_CREATE_CATEGORIES =
            "CREATE TABLE " +
            TriviaContract.CategoryEntry.TABLE_NAME +
            " (" +
            TriviaContract.CategoryEntry._ID +
            " INTEGER PRIMARY KEY, " +
            TriviaContract.CategoryEntry.COLUMN_IMAGE_PATH +
            " TEXT"+
            ")";

    public DbHelper(Context context){
        super(
                context,
                DATABASE_NAME,
                null,
                DATABASE_VERSION
        );
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_CATEGORIES);
        db.execSQL(SQL_CREATE_QUESTIONS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        throw new SQLiteException(
                "Migración no implementada: " +
                        oldVersion +
                        " -> " +
                        newVersion
        );
    }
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
