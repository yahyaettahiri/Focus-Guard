/*
 * Projet : FocusGuard
 * Fichier : MainActivity.java
 * Description : Interface d'accueil et tableau de bord
 * Responsable : Yahya Drissi Ettahiri (Membre 2)
 * TP 1 : Gestion des composants graphiques, Intent, Toolbar, Menu et AlertDialog
 */
package com.example.focusguard;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

/**
 * ACTIVITÉ 2 : MainActivity (Membre 2)
 * Concepts du TP illustrés :
 * 1. Récupération de données avec getStringExtra()
 * 2. Toolbar avec Menu d'options (onCreateOptionsMenu / onOptionsItemSelected)
 * 3. Boîte de dialogue de confirmation avec AlertDialog
 * 4. Composants graphiques : TextView, ProgressBar, ImageView, CardView
 * 5. Navigation vers une autre activité avec Intent et putExtra()
 * 6. Réception de résultat avec onActivityResult() et affichage d'un Toast
 */
public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_APPS = 101;

    // Déclaration des vues
    private TextView tvGreeting, tvScreenTime, tvTopApp1, tvTopApp2, tvTopApp3;
    private ProgressBar progressGoal;
    private Button btnViewApps;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Configuration de la Toolbar (ActionBar)
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // 2. Liaison des composants graphiques
        tvGreeting = findViewById(R.id.tvGreeting);
        tvScreenTime = findViewById(R.id.tvScreenTime);
        progressGoal = findViewById(R.id.progressGoal);
        tvTopApp1 = findViewById(R.id.tvTopApp1);
        tvTopApp2 = findViewById(R.id.tvTopApp2);
        tvTopApp3 = findViewById(R.id.tvTopApp3);
        btnViewApps = findViewById(R.id.btnViewApps);

        // 3. Récupérer l'identifiant envoyé par LoginActivity via Intent
        String username = getIntent().getStringExtra("username");
        if (username != null && !username.trim().isEmpty()) {
            String nomAffiche = username.substring(0, 1).toUpperCase() + username.substring(1);
            tvGreeting.setText(getString(R.string.greeting_user, nomAffiche));
        }

        // 4. Navigation vers AppUsageActivity avec transmission d'une donnée
        btnViewApps.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AppUsageActivity.class);
            intent.putExtra("userCategory", "Aujourd'hui");
            startActivityForResult(intent, REQUEST_CODE_APPS);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualiserDashboardDynamique();
    }

    private void actualiserDashboardDynamique() {
        UsageStatsHelper.DashboardStats stats = UsageStatsHelper.getRealDashboardStats(this);
        tvScreenTime.setText(stats.getFormattedTotalTime());
        progressGoal.setProgress(Math.min(100, (stats.totalMinutes * 100) / 240));

        TextView[] topViews = {tvTopApp1, tvTopApp2, tvTopApp3};
        for (int i = 0; i < topViews.length; i++) {
            if (i < stats.topApps.size()) {
                UsageStatsHelper.AppUsageStat app = stats.topApps.get(i);
                topViews[i].setText((i + 1) + ". " + app.name + " — " + app.getFormattedTime());
            } else {
                topViews[i].setText((i + 1) + ". —");
            }
        }
    }

    // ============================================================
    // MENU D'OPTIONS ET BOÎTE DE DIALOGUE (Exigences TP 1)
    // ============================================================

    /**
     * Crée le menu d'options dans la Toolbar.
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    /**
     * Gère les clics sur les éléments du menu.
     */
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            // Afficher l'AlertDialog de confirmation de déconnexion
            afficherDialogueDeconnexion();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Affiche une AlertDialog pour confirmer la déconnexion.
     */
    private void afficherDialogueDeconnexion() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_logout_title))
                .setMessage(getString(R.string.dialog_logout_message))
                .setIcon(R.drawable.ic_lock)
                .setPositiveButton(getString(R.string.dialog_yes), (dialog, which) -> {
                    // Retour à LoginActivity
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(getString(R.string.dialog_no), null)
                .show();
    }

    // ============================================================
    // GESTION DU RETOUR DEPUIS UNE AUTRE ACTIVITÉ
    // ============================================================

    /**
     * Affiche un Toast de confirmation si une limite a été enregistrée dans SetLimitActivity.
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_APPS && resultCode == RESULT_OK && data != null) {
            String message = data.getStringExtra("successMessage");
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            }
        }
    }
}
