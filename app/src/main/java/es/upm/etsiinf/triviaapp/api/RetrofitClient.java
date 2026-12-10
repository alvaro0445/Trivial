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


}
