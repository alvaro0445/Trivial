package es.upm.etsiinf.triviaapp.ui;

import android.content.Intent;
import android.media.session.MediaSessionManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import es.upm.etsiinf.triviaapp.util.SesionManager;
import es.upm.etsiinf.triviaapp.R;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity{
    private EditText editUsernsame;
    private EditText editPassword;
    private CheckBox checkRemember;
    private Button btnLogin;

    private SesionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SesionManager(this);

        if (sessionManager.isLoggedIn()) {
           goToMain();
           return;
        }

        setContentView(R.layout.activty_login);

        editUsernsame = findViewById(R.id.editUsername);
        editPassword = findViewById(R.id.editPassword);
        checkRemember = findViewById(R.id.checkRemember);
        btnLogin = findViewById(R.id.btnLogin);

        if(sessionManager.hasRegistered()){
            editUsernsame.setText((sessionManager.getUsername()));
        }

        btnLogin.setOnClickListener(view -> login());


    }

    private void login(){
        String username = editUsernsame.getText().toString().trim();
        String password = editPassword.getText().toString().trim();

        if(username.isEmpty() || password.isEmpty()){
            Toast.makeText(this,"Rellene los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        //Si es la primera vez
        if (!sessionManager.hasRegistered()){
            sessionManager.setUser(username,password);
            Toast.makeText(this,"Has creado tu usuario correctamente", Toast.LENGTH_SHORT).show();
        }else{
            if(!sessionManager.checkCredentials(username,password)){
                Toast.makeText(this,"Usuario o contrsaeña incorrectos", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        if(checkRemember.isChecked()){
            sessionManager.setLoggedIn(true);
        }

        goToMain();
    }
    private void goToMain(){
        Intent intent = new Intent(LoginActivity.this, MainActivity.class); // Sesión 2[cite: 8]
        startActivity(intent);
        finish();
    }
}
