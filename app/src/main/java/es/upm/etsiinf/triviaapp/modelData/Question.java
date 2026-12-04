package es.upm.etsiinf.triviaapp.modelData;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class Question {
    public static final int OWN_CATEGORY= 0;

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

    //Variables para la base de datos
    private long id;
    private int categoryId;
    private boolean answered;

    public Question(){}

    //Constructor preguntas creadas por el usuario
    public Question(String question, String correctAnswer, String inc1,
                    String inc2, String inc3){
        this.question=question;
        this.correctAnswer=correctAnswer;
        this.incorrectAnswers = new ArrayList<>();
        this.incorrectAnswers.add(inc1);
        this.incorrectAnswers.add(inc2);
        this.incorrectAnswers.add(inc3);
        this.categoryId= OWN_CATEGORY;
        this.type = "multiple";
    }

    //Getters
    public long getId(){return id;}
    public int getCategoryId(){return categoryId;}
    public boolean isAnswered(){return answered;}
    public boolean isOwnCategory(){return categoryId == OWN_CATEGORY;}

    public String getCategory() {
        return category;
    }
    public String getType() {
        return type;
    }
    public String getDifficulty() {
        return difficulty;
    }
    public String getQuestion() {
        return question;
    }
    public String getCorrectAnswer() {
        return correctAnswer;
    }
    public List<String> getIncorrectAnswers() {
        return incorrectAnswers;
    }

    //Setters
    public void setId(long id){this.id = id;}
    public void setCategoryId(int categoryId){this.categoryId = categoryId;}
    public void setAnswered(boolean answered) {this.answered = answered;}

    public void setQuestion(String question) {this.question = question;}
    public void setCorrectAnswer(String correctAnswer) {this.correctAnswer = correctAnswer;}
    public void setIncorrectAnswers(List<String> incorrectAnswers) {this.incorrectAnswers = incorrectAnswers;}

    public String getIncorrect (int index){
        if(incorrectAnswers != null && index >=0 && index < incorrectAnswers.size()){
            return incorrectAnswers.get(index);
        }
        return null;
    }

    public List<String> getShuffleAnswers(){
        List<String> questions = new ArrayList<>();
        questions.add(correctAnswer);
        if(incorrectAnswers != null) questions.addAll(incorrectAnswers);
        Collections.shuffle(questions);
        return questions;
    }
    @Override
    public String toString() {
        return question + "\n✓ " + correctAnswer;
    }
}

