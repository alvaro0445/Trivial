package es.upm.etsiinf.triviaapp.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import es.upm.etsiinf.triviaapp.service.RecuperarVidaJobService;

public class SesionManager {
    //Nombre archivo donde guardamos preferencias
    private static final String PREFS_NAME = "SesionPrefs";

    //Claves para guardar nombre de usuario, contraseña y si la sesion esta abierta
    private static final String KEY_USERNAME = "username";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_PASSWORD = "password";

    public static final int MAX_LIVES = 5;
    //public static final long REFILL_DELAY_MS = 8*60*60*1000L; //8 horas
    public static final long REFILL_DELAY_MS = 30*1000L; // 30 segundos (para probar)
    private static final String KEY_NEXT_REFILL_TIME = "next_refill_time";
    private static final String KEY_LIVES = "lives";
    private static final String KEY_TOKEN = "opentdb_token";
    private static final String KEY_CURRENT_STREAK = "current_streak";

    private final SharedPreferences preferences;
    private final SharedPreferences.Editor editor;

    private final Context context;
    public SesionManager(Context context){
        //Mode private: Indica que el almacenamiento pertenece de forma privada a la aplicación.
        preferences=context.getSharedPreferences(PREFS_NAME,Context.MODE_PRIVATE);
        editor= preferences.edit();
        this.context = context.getApplicationContext();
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
        checkLives();   // Cuando se abra la app que revise si se deben de actualizar las vidas
        return preferences.getInt(KEY_LIVES,MAX_LIVES);
    }

    public void loseLife(){
        int current= getLives();
        if(current > 0) {
            editor.putInt(KEY_LIVES,current - 1);
            if (getNextRefillTime() == 0L) {
                editor.putLong(KEY_NEXT_REFILL_TIME, System.currentTimeMillis() + REFILL_DELAY_MS);
                RecuperarVidaJobService.scheduleJob(context, REFILL_DELAY_MS);
            }
            editor.apply();
        }
    }

    public void refillLives(){
        editor.putInt(KEY_LIVES,MAX_LIVES);
        editor.putLong(KEY_NEXT_REFILL_TIME,0L);
        editor.apply();
    }
    public long getNextRefillTime(){
        return preferences.getLong(KEY_NEXT_REFILL_TIME,0L);
    }

    public void checkLives() {
        long nextRefill = getNextRefillTime(); // almacenamos cuanto le queda para restaurar vidas

        if(nextRefill != 0L && System.currentTimeMillis() >= nextRefill) {  // si ahora es más tarde que la hora actual es cuando rellenamos las vidas
            //refillLives();

        }
    }

    public long getRemainingTime() {
        long nextRefill = getNextRefillTime();
        if(nextRefill==0L){
            return 0L;
        }
        return Math.max(0L,nextRefill-System.currentTimeMillis());
    }     // devuelve el tiempo que queda para que se actualicen las vidas


    public int getCurrentStreak() {
        return preferences.getInt(KEY_CURRENT_STREAK, 0);
    }

    public int incrementStreak() {
        int next = getCurrentStreak() + 1;
        editor.putInt(KEY_CURRENT_STREAK, next);
        editor.apply();
        return next;
    }

    public void resetStreak() {
        editor.putInt(KEY_CURRENT_STREAK, 0);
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
