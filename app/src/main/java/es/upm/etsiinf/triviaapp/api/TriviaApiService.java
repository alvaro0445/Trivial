package es.upm.etsiinf.triviaapp.api;

import es.upm.etsiinf.triviaapp.modelData.TokenResponse;
import es.upm.etsiinf.triviaapp.modelData.TriviaResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface TriviaApiService {

    @GET("api_token.php")
    Call<TokenResponse> requestToken(@Query("command") String command);

    @GET("api.php")
        Call<TriviaResponse> getQuestions(
            @Query("amount") int amount,
            @Query("category") Integer category,
            @Query("difficulty") String difficulty,
            @Query("type") String type,
            @Query("token") String token
    );
}
