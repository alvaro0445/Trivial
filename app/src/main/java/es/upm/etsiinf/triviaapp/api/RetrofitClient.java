package es.upm.etsiinf.triviaapp.api;

import android.content.Context;
import android.view.View;
import android.widget.ProgressBar;

import java.util.List;

import es.upm.etsiinf.triviaapp.modelData.Question;
import es.upm.etsiinf.triviaapp.modelData.TokenResponse;
import es.upm.etsiinf.triviaapp.modelData.TriviaResponse;
import es.upm.etsiinf.triviaapp.util.HtmlUtils;
import es.upm.etsiinf.triviaapp.util.SesionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Clase que separa la comunicacion red en dos clientes independientes:
 * Primero un Cliente JSON conectado a OpenTDB para obtener preguntas
 * Segundo un cliente binario conectado a Picsum para descargar imagenes
 */
public class RetrofitClient {
    //URL base de la API publica de preguntas de trivial
    private static final String BASE_URL = "https://opentdb.com/";

    //Instancia de Retrofit configurada con GSONConverterFactory para parsear respuestas JSON a objetos Java
    private static final Retrofit retrofit =
            new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

    //Servicio para realizar consultas de preguntas a OenTDB
    public static final TriviaApiService service =
            retrofit.create(TriviaApiService.class);


    // URL base del servidor de imagenes picsum
    private static final String IMAGE_BASE_URL = "https://picsum.photos/";

    //Instancia Retrofit sin conversos JSON, destinado para descargar flujo de bytes sin procesar
    private static final Retrofit imageRetrofit =
            new Retrofit.Builder()
                    .baseUrl(IMAGE_BASE_URL)
                    .build();

    //Servicio listo para descargar imagenes de las categorias
    public static final ImageDownloadService imageService =
            imageRetrofit.create(ImageDownloadService.class);

    /**
     * Gestor estático encargado de descargar lotes de preguntas desde OpenTDB mediante Retrofit,
     * administrando el token de sesión para evitar preguntas repetidas y renovándolo
     * automáticamente si expira o agota preguntas (códigos 3 y 4).
     */
    public static class QuestionDownloader {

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
}
