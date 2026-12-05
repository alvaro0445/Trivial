package es.upm.etsiinf.triviaapp.service;
import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import es.upm.etsiinf.triviaapp.util.NotificationHandler;
import es.upm.etsiinf.triviaapp.util.SesionManager;

public class RecuperarVidaJobService extends JobService {
    public static final int JOB_ID = 1;
    @Override
    public boolean onStartJob(JobParameters params) {
        SesionManager sesion = new SesionManager(getApplicationContext());
        // solo si hay una recarga pendiente, si la app ya lo recargo vale 0
        if (sesion.getNextRefillTime() != 0L) {
            sesion.refillLives();
            NotificationHandler handler = new NotificationHandler(getApplicationContext());
            handler.getManager().notify(NotificationHandler.NOTIFICATION_ID, handler.createNotification("Vidas recuperadas", "Vuelves a tener " + SesionManager.MAX_LIVES + " vidas. A jugar!").build());
        }
        return false;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return false;
    }
    public static void scheduleJob(Context context, long espera) {
        ComponentName serviceComponent = new ComponentName(context, RecuperarVidaJobService.class);
        JobInfo.Builder builder = new JobInfo.Builder(JOB_ID, serviceComponent);
        builder.setMinimumLatency(espera);
        builder.setOverrideDeadline(espera + 60 * 1000); // como mucho 1 minuto
        JobScheduler jobScheduler = context.getSystemService(JobScheduler.class);
        jobScheduler.schedule(builder.build());
    }
}