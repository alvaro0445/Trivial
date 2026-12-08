package es.upm.etsiinf.triviaapp.api;

import es.upm.etsiinf.triviaapp.modelData.TokenResponse;
import es.upm.etsiinf.triviaapp.modelData.TriviaResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Interfaz de servicio retrofit que nos permit4e concetarnos
 * con la API OpenTDB, que nos proporciona las preguntas del trivial
 */
public interface TriviaApiService {

    /**
     * Solicita o reinicia un token de sesion en OpenTDB para evitar pregutnas repetidas
     * @param command Accion sobre el token (rquest o reset)
     * @return Llamada HTTP que devuelve un objeto TokenResponse con el codigo y el token
     */
    @GET("api_token.php")
    Call<TokenResponse> requestToken(@Query("command") String command);

    /**
     * Descarga lote de preguntas desde OpenTDB
     * @param amount Numero de preguntas a descarar
     * @param category Identificador de la categoria en la API
     * @param difficulty Nivel de dificultad (null => dificultad mezclada)
     * @param type Formato de respuesta (multiple o boolean V/F)
     * @param token Token de sesion del usuario
     * @return Devuelve un objeto TriviaResponse con la lista de preguntas
     */
    @GET("api.php")
        Call<TriviaResponse> getQuestions(
            @Query("amount") int amount,
            @Query("category") Integer category,
            @Query("difficulty") String difficulty,
            @Query("type") String type,
            @Query("token") String token
    );
}
