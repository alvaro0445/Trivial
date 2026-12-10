package es.upm.etsiinf.triviaapp.api;

import static es.upm.etsiinf.triviaapp.api.RetrofitClient.service;

import android.content.Context;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import java.util.List;

import es.upm.etsiinf.triviaapp.api.RetrofitClient;
import es.upm.etsiinf.triviaapp.modelData.Question;
import es.upm.etsiinf.triviaapp.modelData.TokenResponse;
import es.upm.etsiinf.triviaapp.modelData.TriviaResponse;
import es.upm.etsiinf.triviaapp.util.HtmlUtils;
import es.upm.etsiinf.triviaapp.util.SesionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Gestor estático encargado de descargar lotes de preguntas desde OpenTDB mediante Retrofit,
 * administrando el token de sesión para evitar preguntas repetidas y renovándolo
 * automáticamente si expira o agota preguntas (códigos 3 y 4).
 */
public class QuestionDownloader {

    private static final int DEFAULT_AMOUNT = 10;
    private static boolean descargando = false;
    private static final int MAX_RETRIES = 1;

    public interface OnDownloadListener {
        void onSuccess(List<Question> questions);
        void onError(String mensajeError);
    }

    /**
     * Descarga el lote por defecto (10 preguntas) de la categoría indicada.
     */
    public static void download(Context context, int categoryId, ProgressBar progressBar, OnDownloadListener listener) {
        download(context, categoryId, DEFAULT_AMOUNT, progressBar, listener);
    }

    /**
     * Descarga una cantidad específica de preguntas ({@code amount}) de la categoría indicada.
     */
    public static void download(Context context, int categoryId, int amount, ProgressBar progressBar, OnDownloadListener listener) {
        if (descargando) {
            fail(context.getApplicationContext(), listener, "There is a download on going");
            return;
        }
        descargando = true;

        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        SesionManager sesionManager = new SesionManager(context);
        String token = sesionManager.getToken();

        if (token == null) {
            newTokenAndDownload(context, categoryId, amount, progressBar, sesionManager, listener, 0);
        } else {
            executeDownload(context, categoryId, amount, token, progressBar, sesionManager, listener, 0);
        }
    }

    private static void newTokenAndDownload(Context context, int categoryId, int amount, ProgressBar progressBar,
                                            SesionManager sesionManager, OnDownloadListener listener, int retries) {

        service.requestToken("request").enqueue(new Callback<TokenResponse>() {
            @Override
            public void onResponse(Call<TokenResponse> call, Response<TokenResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getResponseCode() == 0) {
                    String nuevoToken = response.body().getToken();
                    sesionManager.saveToken(nuevoToken);
                    executeDownload(context, categoryId, amount, nuevoToken, progressBar, sesionManager, listener, retries);
                } else {
                    finish(progressBar);
                    fail(context, listener, "Error al obtener token de sesion");
                }
            }

            @Override
            public void onFailure(Call<TokenResponse> call, Throwable t) {
                executeDownload(context, categoryId, amount, null, progressBar, sesionManager, listener, retries);
            }
        });
    }

    private static void executeDownload(Context context, int categoryId, int amount, String token, ProgressBar progressBar,
                                        SesionManager sesionManager, OnDownloadListener listener, int retries) {
        service.getQuestions(amount, categoryId, null, "multiple", token).enqueue(new Callback<TriviaResponse>() {
            @Override
            public void onResponse(Call<TriviaResponse> call, Response<TriviaResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    TriviaResponse result = response.body();
                    int code = result.getResponseCode();

                    if (code == 0 && result.getResults() != null) {
                        finish(progressBar);
                        List<Question> questions = result.getResults();

                        for (Question q : questions) {
                            q.setCategoryId(categoryId);
                            HtmlUtils.cleanQuestion(q);
                        }
                        if (listener != null) {
                            listener.onSuccess(questions);
                        }
                    } else if ((code == 3 || code == 4) && retries < MAX_RETRIES) {
                        // Código 3: Token expirado/no encontrado. Código 4: Preguntas agotadas para este token.
                        sesionManager.saveToken(null);
                        newTokenAndDownload(context, categoryId, amount, progressBar, sesionManager, listener, retries + 1);
                    } else {
                        // HTTP correcto pero la API indica error (1 = pocas preguntas, 5 = rate limit)
                        finish(progressBar);
                        fail(context, listener, "OpenTDB: código " + code);
                    }
                } else {
                    // Respondió el servidor pero con error HTTP
                    finish(progressBar);
                    fail(context, listener, "Error HTTP: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<TriviaResponse> call, Throwable t) {
                finish(progressBar);
                fail(context, listener, "Error de red: " + t.getMessage());
            }
        });
    }

    private static void fail(Context context, OnDownloadListener listener, String mensaje) {
        if (listener != null) {
            listener.onError(mensaje);
        } else {
            android.util.Log.e("QuestionDownloader", mensaje);        }
    }

    private static void finish(ProgressBar progressBar) {
        descargando = false;
        if (progressBar != null) progressBar.setVisibility(View.GONE);
    }
}
