/*
 * Projet : FocusGuard
 * Fichier : LoginActivity.java
 * Description : Interface d'authentification
 * Responsable : Yassine Battani (Membre 1)
 */
package com.example.focusguard;

import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.HashMap;

/**
 * ============================================================
 * ACTIVITÉ 1 : LoginActivity (Membre 1)
 * ============================================================
 * Concepts illustrés :
 * - TextInputLayout / TextInputEditText (Material Design moderne)
 * - Validation robuste avec messages d'erreurs contextuels
 * - Connexion via la touche « Entrée » du clavier (IME Action Done)
 * - Intent explicite avec putExtra("username", ...)
 * ============================================================
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilUsername, tilPassword;
    private TextInputEditText etUsername, etPassword;
    private Button btnLogin, btnRegister;
    private DatabaseHelper dbHelper;

    private final HashMap<String, String> comptesTest = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        comptesTest.put("admin", "admin123");
        comptesTest.put("etudiant", "emsi2026");
        comptesTest.put("user", "1234");

        tilUsername = findViewById(R.id.tilUsername);
        tilPassword = findViewById(R.id.tilPassword);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        dbHelper = new DatabaseHelper(this);

        // 1. Connexion au clic sur le bouton « Se connecter »
        btnLogin.setOnClickListener(v -> validerEtConnecter());

        // 1b. Ouvrir l'écran d'inscription (RegisterActivity)
        btnRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });

        // 2. Connexion directe avec la touche « Entrée » du clavier
        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            boolean isEnterPressed = (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN);
            boolean isDoneAction = (actionId == EditorInfo.IME_ACTION_DONE || actionId == EditorInfo.IME_ACTION_GO);

            if (isDoneAction || isEnterPressed) {
                validerEtConnecter();
                return true;
            }
            return false;
        });
    }

    private void validerEtConnecter() {
        String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        tilUsername.setError(null);
        tilPassword.setError(null);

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

        String userKey = username.toLowerCase();
        boolean compteValide = dbHelper.checkUser(userKey, password);
        if (!compteValide && comptesTest.containsKey(userKey)) {
            compteValide = password.equals(comptesTest.get(userKey));
        }

        if (!compteValide) {
            tilPassword.setError(getString(R.string.error_invalid_credentials));
            return;
        }

        Toast.makeText(this, getString(R.string.login_welcome_back), Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.putExtra("username", username);
        startActivity(intent);
        finish();
    }

    private void inscrireUtilisateur() {
        String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        tilUsername.setError(null);
        tilPassword.setError(null);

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

        long id = dbHelper.registerUser(username.toLowerCase(), password);
        if (id != -1) {
            Toast.makeText(this, "Compte créé et enregistré dans SQLite !", Toast.LENGTH_SHORT).show();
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
