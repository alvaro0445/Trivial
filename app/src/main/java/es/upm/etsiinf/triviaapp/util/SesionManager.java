package es.upm.etsiinf.triviaapp.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SesionManager {
    //Nombre archivo donde guardamos preferencias
    private static final String PREFS_NAME = "SesionPrefs";

    //Claves para guardar nombre de usuario, contraseña y si la sesion esta abierta
    private static final String KEY_USERNAME = "username";
    private static final String KEY_IS_LOGGED_IN = "is_loged_in";
    private static final String KEY_PASSWORD = "password";

    public static final int MAX_LIVES = 5;
    private static final String KEY_LIVES = "lives";
    private static final String KEY_TOKEN = "opentdb_token";

    private final SharedPreferences preferences;
    private final SharedPreferences.Editor editor;

    public SesionManager(Context context){
        //Mode private: Indica que el almacenamiento pertenece de forma privada a la aplicación.
        preferences=context.getSharedPreferences(PREFS_NAME,Context.MODE_PRIVATE);
        editor= preferences.edit();
    }

    //Guardamos si mantenemos las sesion iniciada o no
    public void setLoggedIn(boolean isLoggedIn){
        editor.putBoolean(KEY_IS_LOGGED_IN,isLoggedIn);
        editor.apply(); //aplicamos cambios
    }

    //metodo para ver si el usuarioo tiene la sesion abierta
    public boolean isLoggedIn(){
        return preferences.getBoolean(KEY_IS_LOGGED_IN,false);
    }

    //Guardamos nombre de usuario
    public void setUser (String username, String password){
        editor.putString(KEY_USERNAME,username);
        editor.putString(KEY_PASSWORD,password);
        editor.apply(); //aplicamos cambios
    }

    public boolean hasRegistered(){
        return preferences.contains(KEY_USERNAME);
    }

    public boolean checkCredentials(String username, String password){
        String savedUser = preferences.getString(KEY_USERNAME,"");
        String savedPassword = preferences.getString(KEY_PASSWORD,"");

        return savedUser.equals(username) && savedPassword.equals(password);
    }
    public String getUsername(){
        return preferences.getString(KEY_USERNAME,"");
    }

    public int getLives(){
        return preferences.getInt(KEY_LIVES,MAX_LIVES);
    }

    public void loseLife(){
        editor.putInt(KEY_LIVES,Math.max(0,getLives()-1));
        editor.apply();
    }

    public void refillLives(){
        editor.putInt(KEY_LIVES,MAX_LIVES);
        editor.apply();
    }

    public void saveToken(String token){
        editor.putString(KEY_TOKEN,token);
        editor.apply();
    }

    public String getToken(){
        return preferences.getString(KEY_TOKEN,null);
    }
}
