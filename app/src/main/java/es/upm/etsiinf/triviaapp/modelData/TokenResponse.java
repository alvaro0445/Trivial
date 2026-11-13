package es.upm.etsiinf.triviaapp.modelData;

import com.google.gson.annotations.SerializedName;

public class TokenResponse {
    @SerializedName("response_code")
    private int responseCode;

    @SerializedName("response_message")
    private String responseMessage;

    @SerializedName("token")
    private String token;

    public int getResponseCode() {
        return responseCode;
    }

    public String getToken() {
        return token;
    }

    public String getResponseMessage() {
        return responseMessage;
    }
}
