package es.upm.etsiinf.triviaapp.util;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;

import es.upm.etsiinf.triviaapp.R;
import es.upm.etsiinf.triviaapp.ui.MainActivity;

/**
 * Clase encarga de gestionar el canal de notificaciones y mostrar aviso al usuario cuando
 * sus vidas han sido restauradas por completo
 */
public class NotificationHandler extends ContextWrapper {

    private NotificationManager manager;
    //Identificador unico del canal de noitificaciones
    private static final String CHANNEL_ID = "vidas";

    private static final String CHANNEL_NAME = "recuperacion de vidas";

    public static final int NOTIFICATION_ID = 1;

    public NotificationHandler(Context context){
        super(context);
        createChannels();
    }

    public NotificationManager getManager() {
        if (manager==null)
            manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        return manager;
    }

    public void createChannels(){
        NotificationChannel livesChannel = new NotificationChannel(CHANNEL_ID,CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH);
        livesChannel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        getManager().createNotificationChannel(livesChannel);
    }

    public Notification.Builder createNotification(String title, String msg){
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                NOTIFICATION_ID,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        return  new Notification.Builder(getApplicationContext(), CHANNEL_ID)
                .setContentTitle(title)
                .setContentText(msg)
                .setSmallIcon(R.drawable.ic_launcher_background)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);
    }
}
