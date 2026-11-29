package com.example.focusguard;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * ACTIVITÉ D'ALERTE / VERROUILLAGE
 * Gère les deux modes configurés par l'utilisateur :
 * - Mode Strict : compte à rebours + fermeture obligatoire.
 * - Mode Souple : avertissement simple avec option de continuer quand même.
 */
public class LockActivity extends AppCompatActivity {

    private TextView tvAlertTitle;
    private TextView tvRealBlockedName;
    private TextView tvRealBlockedDetails;
    private TextView tvCountdown;
    private View layoutCountdown;

    private Button btnExitToHome;
    private Button btnContinueAnyway;
    private Button btnOpenFocusGuard;

    private CountDownTimer countDownTimer;
    private String appName = "YouTube";
    private boolean isStrict = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lock);

        tvAlertTitle = findViewById(R.id.tvAlertTitle);
        tvRealBlockedName = findViewById(R.id.tvRealBlockedName);
        tvRealBlockedDetails = findViewById(R.id.tvRealBlockedDetails);
        tvCountdown = findViewById(R.id.tvCountdown);
        layoutCountdown = findViewById(R.id.layoutCountdown);

        btnExitToHome = findViewById(R.id.btnExitToHome);
        btnContinueAnyway = findViewById(R.id.btnContinueAnyway);
        btnOpenFocusGuard = findViewById(R.id.btnOpenFocusGuard);

        // Nom de l'app
        String nomRecu = getIntent().getStringExtra("blockedName");
        if (nomRecu != null && !nomRecu.isEmpty()) {
            appName = nomRecu;
        }
        tvRealBlockedName.setText(appName);

        // Récupérer le mode choisi (Strict ou Souple)
        isStrict = getIntent().getBooleanExtra("isStrict", true);

        if (isStrict) {
            // ===== 1. MODE STRICT : FERMETURE OBLIGATOIRE =====
            tvAlertTitle.setText("⚠️ VERROUILLAGE STRICT !");
            tvRealBlockedDetails.setText(String.format(
                    "Vous avez atteint votre quota quotidien pour %s. Le Mode Strict est actif : l'accès est bloqué.",
                    appName
            ));
            layoutCountdown.setVisibility(View.VISIBLE);
            btnContinueAnyway.setVisibility(View.GONE); // Pas de bouton continuer en mode strict
            btnExitToHome.setText(String.format("Quitter %s maintenant 🚪", appName));

            lancerCompteARebours();
        } else {
            // ===== 2. MODE SOUPLE : AVERTISSEMENT SIMPLE =====
            tvAlertTitle.setText("💡 RAPPEL BIENVEILLANT : LIMITE ATTEINTE");
            tvRealBlockedDetails.setText(String.format(
                    "Vous avez atteint votre quota fixé pour %s. En Mode Souple, nous vous conseillons de faire une pause, mais le choix vous appartient !",
                    appName
            ));
            layoutCountdown.setVisibility(View.GONE); // Pas de compte à rebours forcé
            btnContinueAnyway.setVisibility(View.VISIBLE); // Bouton pour continuer autorisé !
            btnContinueAnyway.setText(String.format("Continuer sur %s quand même", appName));
            btnExitToHome.setText("Faire une pause et quitter 🚪");
        }

        // Clic sur Continuer quand même (Mode Souple)
        btnContinueAnyway.setOnClickListener(v -> {
            arreterCompteARebours();
            Toast.makeText(this, "Bon visionnage ! N'oubliez pas de faire une pause bientôt.", Toast.LENGTH_SHORT).show();
            // Ferme l'alerte FocusGuard et laisse l'utilisateur sur YouTube !
            finish();
        });

        // Clic sur Quitter / Faire une pause
        btnExitToHome.setOnClickListener(v -> sortirVersAccueil());

        // Clic sur Ajuster la limite
        btnOpenFocusGuard.setOnClickListener(v -> {
            arreterCompteARebours();
            Intent intent = new Intent(LockActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void lancerCompteARebours() {
        countDownTimer = new CountDownTimer(10000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int secondesRestantes = (int) (millisUntilFinished / 1000);
                tvCountdown.setText(String.format("Fermeture automatique dans %d seconde(s)...", secondesRestantes));
            }

            @Override
            public void onFinish() {
                tvCountdown.setText("Temps écoulé ! Fermeture en cours...");
                Toast.makeText(LockActivity.this, "🛑 Limite atteinte : pause obligatoire !", Toast.LENGTH_SHORT).show();
                sortirVersAccueil();
            }
        }.start();
    }

    private void arreterCompteARebours() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }

    private void sortirVersAccueil() {
        arreterCompteARebours();
        Intent homeIntent = new Intent(Intent.ACTION_MAIN);
        homeIntent.addCategory(Intent.CATEGORY_HOME);
        homeIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(homeIntent);
        finish();
    }

    @Override
    public void onBackPressed() {
        if (isStrict) {
            sortirVersAccueil();
        } else {
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        arreterCompteARebours();
        super.onDestroy();
    }
}
