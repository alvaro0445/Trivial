package es.upm.etsiinf.triviaapp.service;
import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import es.upm.etsiinf.triviaapp.db.DbHelper;
import es.upm.etsiinf.triviaapp.db.QuestionRepository;
import es.upm.etsiinf.triviaapp.db.SQLiteQuestionDao;
import es.upm.etsiinf.triviaapp.modelData.Question;
import es.upm.etsiinf.triviaapp.ui.GameActivity;
import es.upm.etsiinf.triviaapp.util.NotificationHandler;
import es.upm.etsiinf.triviaapp.util.QuestionDownloader;
import es.upm.etsiinf.triviaapp.util.SesionManager;

public class RecuperarVidaJobService extends JobService {
    public static final int JOB_ID = 1;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    @Override
    public boolean onStartJob(JobParameters params) {
        SesionManager sesion = new SesionManager(getApplicationContext());
        sesion.refillLives();

        int[] ids = {9,21,11,22,23,12,15,27};
        Random random = new Random();
        int categoryId = ids[random.nextInt(ids.length)];

        QuestionDownloader.download(this, categoryId, null, new QuestionDownloader.OnDownloadListener() {
            @Override
            public void onSuccess(List<Question> questions) {
                executor.execute(() -> {
                    QuestionRepository repository = new QuestionRepository(getApplicationContext());
                    try {
                        int inserted = repository.addQuestions(questions);
                        NotificationHandler handler = new NotificationHandler(getApplicationContext());
                        handler.getManager().notify(NotificationHandler.NOTIFICATION_ID, handler.createNotification("Vidas recuperadas",
                                "Las vidas se han recuperado y tienes " + inserted + " nuevas preguntas. A jugar!").build());
                    } finally {
                        repository.close();
                        jobFinished(params, false);
                    }
                });
            }

            @Override
            public void onError(String mensajeError) {
                Log.e("TRIVIA_JOB", "Error al descargar la preguntas"+mensajeError);
                NotificationHandler handler = new NotificationHandler(getApplicationContext());
                handler.getManager().notify(NotificationHandler.NOTIFICATION_ID, handler.createNotification("Vidas recuperadas", "Vuelves a tener " + SesionManager.MAX_LIVES + " vidas. A jugar!").build());

                jobFinished(params,false);
            }
        });

        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return true;
    }
    @Override
    public void onDestroy() {
        executor.shutdown();
        super.onDestroy();
    }
    public static void scheduleJob(Context context, long espera) {
        ComponentName serviceComponent = new ComponentName(context, RecuperarVidaJobService.class);
        JobInfo.Builder builder = new JobInfo.Builder(JOB_ID, serviceComponent);
        builder.setMinimumLatency(espera);
        builder.setOverrideDeadline(espera + 60 * 1000); // como mucho 1 minuto
        builder.setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY);
        JobScheduler jobScheduler = context.getSystemService(JobScheduler.class);
        jobScheduler.schedule(builder.build());
    }
}