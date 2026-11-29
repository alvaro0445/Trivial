package es.upm.etsiinf.triviaapp.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    private static final String BASE_URL = "https://opentdb.com/";

    private static final Retrofit retrofit =
            new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

    public static final TriviaApiService service =
            retrofit.create(TriviaApiService.class);


    // servidor de imágenes
    private static final String IMAGE_BASE_URL = "https://picsum.photos/";

    private static final Retrofit imageRetrofit =
            new Retrofit.Builder()
                    .baseUrl(IMAGE_BASE_URL)
                    .build();

    public static final ImageDownloadService imageService =
            imageRetrofit.create(ImageDownloadService.class);
}
