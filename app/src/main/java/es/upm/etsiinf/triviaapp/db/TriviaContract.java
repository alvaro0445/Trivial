package es.upm.etsiinf.triviaapp.db;

import android.provider.BaseColumns;

public final class TriviaContract {
    private TriviaContract(){
        //Evita crear objetos de esta clase
    }

    //Tabla de preguntas
    public static final class QuestionEntry implements BaseColumns{
        private QuestionEntry(){}

        public static final String TABLE_NAME = "preguntas";

        public static final String COLUMN_QUESTION = "pregunta";
        public static final String COLUMN_CATEGORY_ID = "categoria_id";
        public static final String COLUMN_CORRECT = "respuesta_correcta";
        public static final String COLUMN_INCORRECT1 = "incorrecta1";
        public static final String COLUMN_INCORRECT2 = "incorrecta2";
        public static final String COLUMN_INCORRECT3 = "incorrecta3";
        public static final String COLUMN_ANSWERED = "respondida";

    }

    public static final class CategoryEntry implements BaseColumns{
        private CategoryEntry(){
        }

        public static final String TABLE_NAME = "categorias";
        public static final String COLUMN_IMAGE_PATH = "image_path";
    }


}
