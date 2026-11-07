package es.upm.etsiinf.triviaapp.modelData;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Question {
    private long id;
    @SerializedName("category")
    private String category;

    @SerializedName("type")
    private String type;

    @SerializedName("difficulty")
    private String difficulty;

    @SerializedName("question")
    private String question;

    @SerializedName("correct_answer")
    private String correctAnswer;

    @SerializedName("incorrect_answers")
    private List<String> incorrectAnswers;
}
