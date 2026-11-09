package es.upm.etsiinf.triviaapp.util;

import android.content.Context;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import java.util.List;

import es.upm.etsiinf.triviaapp.api.RetrofitClient;
import es.upm.etsiinf.triviaapp.modelData.Question;
import es.upm.etsiinf.triviaapp.modelData.TriviaResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class QuestionDownloader {
    private static final int AMOUNT = 10;
    private static boolean descargando = false;

    public static void download(Context context, int catergoryId, ProgressBar progressBar){
        if (descargando){
            Toast.makeText(context,"Ya hay una descarga en curso", Toast.LENGTH_SHORT).show();
            return;
        }
        descargando= true;

        if (progressBar!=null) progressBar.setVisibility(View.VISIBLE);
        RetrofitClient.service.getQuestions(AMOUNT,catergoryId,null,"multiple").enqueue(new Callback<TriviaResponse>() {
            @Override
            public void onResponse(Call<TriviaResponse> call, Response<TriviaResponse> response) {
                finish(progressBar);

                if(response.isSuccessful() && response.body() != null) {
                    TriviaResponse result = response.body();


                    if (result.getResponseCode()== 0 && result.getResults() != null){
                        List<Question> preguntas = result.getResults();
                    }else{
                        //HTTP es correcto pero la api indica problemas (1=pocas preguntas, 5=demasiadas peticiones)
                       Toast.makeText(context, "codigo" + result.getResponseCode(),Toast.LENGTH_SHORT).show();
                    }
                }else {
                    // Respondio el servidor pero con error HTPP
                    Toast.makeText(context,"Error HTTP: " + response.code(),Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TriviaResponse> call, Throwable t) {
                finish(progressBar);
                Toast.makeText(context, "Errror de red: " + t.getMessage(),Toast.LENGTH_SHORT).show();
            }
        });

    }

    private static void finish(ProgressBar progressBar) {
        descargando=false;
        if(progressBar!=null) progressBar.setVisibility(View.GONE);
    }
}
