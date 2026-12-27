package com.example.focusguard;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilUsername, tilPassword, tilConfirm;
    private TextInputEditText etUsername, etPassword, etConfirm;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DatabaseHelper(this);

        tilUsername = findViewById(R.id.tilRegUsername);
        tilPassword = findViewById(R.id.tilRegPassword);
        tilConfirm = findViewById(R.id.tilRegConfirm);
        etUsername = findViewById(R.id.etRegUsername);
        etPassword = findViewById(R.id.etRegPassword);
        etConfirm = findViewById(R.id.etRegConfirm);

        Button btnCreate = findViewById(R.id.btnCreateAccount);
        Button btnBack = findViewById(R.id.btnBackToLogin);

        btnCreate.setOnClickListener(v -> creerCompte());
        btnBack.setOnClickListener(v -> finish());
    }

    private void creerCompte() {
        String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
        String confirm = etConfirm.getText() != null ? etConfirm.getText().toString().trim() : "";

        tilUsername.setError(null);
        tilPassword.setError(null);
        tilConfirm.setError(null);

        if (username.isEmpty()) {
            tilUsername.setError(getString(R.string.error_empty_username));
            etUsername.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            tilPassword.setError(getString(R.string.error_empty_password));
            etPassword.requestFocus();
            return;
        }
        if (!password.equals(confirm)) {
            tilConfirm.setError("Les mots de passe ne correspondent pas");
            etConfirm.requestFocus();
            return;
        }

        long id = dbHelper.registerUser(username.toLowerCase(), password);
        if (id != -1) {
            Toast.makeText(this, "Compte créé avec succès ! Connectez-vous.", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            tilUsername.setError("Ce nom d'utilisateur existe déjà");
        }
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) dbHelper.close();
        super.onDestroy();
    }
}
