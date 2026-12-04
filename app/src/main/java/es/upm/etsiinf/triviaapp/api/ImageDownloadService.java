package es.upm.etsiinf.triviaapp.api;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Streaming;
import retrofit2.http.Url;

/**
 * Interfaz de servicio Retrofit encargada de descargar las imagenes desde URL
 * A diferencia del servicio de preguntas, esta interfaz devuelve flujo de bytes
 * sin procesar para almacenarlo como fichero de imagen
 */
public interface ImageDownloadService {

    /**
     * Realiza peticcion HTTP GET a una direccon URL para descargar imagenes
     * @param url Direccion web compelta de la imagen
     * @return Call que encapsula la respuesta HTTP en crudo (ResponseBody)
     * Streaming evita cargar archivo completo en memoria permitiendo leer byes
     * progresivamente
     */
    @GET
    @Streaming
    Call<ResponseBody> download(@Url String url);

}