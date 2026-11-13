package es.upm.etsiinf.triviaapp.util;

import android.text.Html;

import java.util.ArrayList;
import java.util.List;

import es.upm.etsiinf.triviaapp.modelData.Question;

public class HtmlUtils {
    private HtmlUtils(){}

    public static String decode(String text){
        if(text == null || text.isEmpty()){
            return "";
        }
        return Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY).toString().trim();
    }

    public static List<String> decodeList(List<String> list){
        if(list == null) return new ArrayList<>();
        List<String> listClean = new ArrayList<>();
        for(String elem : list){
            listClean.add(decode(elem));
        }
        return listClean;
    }

    public static void cleanQuestion(Question question){
        question.setQuestion(decode(question.getQuestion()));
        question.setCorrectAnswer(decode(question.getCorrectAnswer()));
        question.setIncorrectAnswers(decodeList(question.getIncorrectAnswers()));
    }
}
