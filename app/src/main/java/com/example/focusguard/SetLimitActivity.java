/*
 * Projet : FocusGuard
 * Fichier : SetLimitActivity.java
 * Description : Interface de configuration des limites et détox
 * Responsable : Othman EL MATLINI (Membre 4)
 */
package com.example.focusguard;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.Locale;

public class SetLimitActivity extends AppCompatActivity {

    private static final String TAG = "SetLimitActivity";

    // Composants graphiques
    private TextView tvAppName, tvAppUsage, tvLimitValue, tvTargetInitial, tvStartTime, tvEndTime;
    private SeekBar seekBarLimit;
    private RadioButton radioStrict;
    private CheckBox chkNotifications;

    // Données de l'application sélectionnée
    private String appName = "";
    private String packageName = "";
    private int appUsageTime = 0;
    private int limiteEnMinutes = 5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_set_limit);

        // 1. Toolbar avec bouton retour
        Toolbar toolbar = findViewById(R.id.toolbarLimit);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        // 2. Liaison des vues XML -> Java
        tvTargetInitial = findViewById(R.id.tvTargetInitial);
        tvAppName = findViewById(R.id.tvAppName);
        tvAppUsage = findViewById(R.id.tvAppUsage);
        tvLimitValue = findViewById(R.id.tvLimitValue);
        seekBarLimit = findViewById(R.id.seekBarLimit);
        radioStrict = findViewById(R.id.radioStrict);
        chkNotifications = findViewById(R.id.chkNotifications);
        tvStartTime = findViewById(R.id.tvStartTime);
        tvEndTime = findViewById(R.id.tvEndTime);
        Button btnStartTime = findViewById(R.id.btnStartTime);
        Button btnEndTime = findViewById(R.id.btnEndTime);
        Button btnSaveLimit = findViewById(R.id.btnSaveLimit);

        // 3. Récupération des données envoyées par AppUsageActivity
        appName = getIntent().getStringExtra("appName");
        packageName = getIntent().getStringExtra("packageName");
        appUsageTime = getIntent().getIntExtra("appUsageTime", 0);
        int currentLimit = getIntent().getIntExtra("currentLimit", 0);
        if (currentLimit > 0) limiteEnMinutes = currentLimit;

        if (appName != null && !appName.isEmpty()) {
            tvAppName.setText(appName);
            tvTargetInitial.setText(appName.substring(0, 1).toUpperCase());
        }
        tvAppUsage.setText(getString(R.string.target_app_usage, appUsageTime));

        // 4. Initialisation et écoute du SeekBar (1 à 180 minutes)
        seekBarLimit.setProgress(limiteEnMinutes);
        tvLimitValue.setText(getString(R.string.limit_duration_text, limiteEnMinutes));
        seekBarLimit.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                limiteEnMinutes = Math.max(progress, 1);
                tvLimitValue.setText(getString(R.string.limit_duration_text, limiteEnMinutes));
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // 5. Boutons TimePickerDialog (heure de début et de fin)
        btnStartTime.setOnClickListener(v -> ouvrirTimePicker(tvStartTime, "Début", 22));
        btnEndTime.setOnClickListener(v -> ouvrirTimePicker(tvEndTime, "Fin", 7));

        // 6. Bouton Enregistrer -> AlertDialog de confirmation
        btnSaveLimit.setOnClickListener(v -> confirmerEnregistrement());
    }

    /** Ouvre un TimePickerDialog et affiche l'heure choisie dans le TextView donné. */
    private void ouvrirTimePicker(TextView cible, String prefixe, int heureDefaut) {
        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            String heure = String.format(Locale.getDefault(), "%s : %02d:%02d", prefixe, hourOfDay, minute);
            cible.setText(heure);
        }, heureDefaut, 0, true).show();
    }

    /** Affiche une boîte de dialogue AlertDialog pour confirmer la limite. */
    private void confirmerEnregistrement() {
        boolean isStrict = radioStrict.isChecked();
        boolean estDepassee = appUsageTime >= limiteEnMinutes;
        String message = getString(R.string.dialog_save_message, limiteEnMinutes, appName);

        if (isStrict && estDepassee) {
            message += "\n\n⚠️ ATTENTION : Limite déjà dépassée (" + appUsageTime + " min). "
                    + appName + " sera bloquée en mode strict !";
        }

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_save_title))
                .setMessage(message)
                .setIcon(isStrict && estDepassee ? R.drawable.ic_lock_red : R.drawable.ic_lock)
                .setPositiveButton(getString(R.string.dialog_confirm), (dialog, which) -> enregistrerEtFermer(isStrict, estDepassee))
                .setNegativeButton(getString(R.string.dialog_no), null)
                .show();
    }

    /** Renvoie la nouvelle limite à l'activité précédente et ferme l'écran. */
    private void enregistrerEtFermer(boolean isStrict, boolean estDepassee) {
        Intent resultIntent = new Intent();
        resultIntent.putExtra("appName", appName);
        resultIntent.putExtra("packageName", packageName);
        resultIntent.putExtra("newLimit", limiteEnMinutes);
        resultIntent.putExtra("isStrict", isStrict);
        resultIntent.putExtra("notifications", chkNotifications.isChecked());
        resultIntent.putExtra("successMessage", getString(R.string.toast_limit_saved, appName));
        setResult(RESULT_OK, resultIntent);

        if (packageName != null && !packageName.isEmpty()) {
            DatabaseHelper dbHelper = new DatabaseHelper(this);
            dbHelper.saveAppLimit(appName, packageName, limiteEnMinutes, isStrict, (isStrict && estDepassee));
            dbHelper.close();
        }

        Toast.makeText(this, getString(R.string.toast_limit_saved, appName), Toast.LENGTH_SHORT).show();
        finish();
    }

    // ===== Cycle de vie de l'activité (démonstration Logcat pour le TP) =====
    @Override protected void onStart()   { super.onStart();   Log.d(TAG, "onStart()"); }
    @Override protected void onResume()  { super.onResume();  Log.d(TAG, "onResume()"); }
    @Override protected void onPause()   { super.onPause();   Log.d(TAG, "onPause()"); }
    @Override protected void onStop()    { super.onStop();    Log.d(TAG, "onStop()"); }
    @Override protected void onDestroy() { super.onDestroy(); Log.d(TAG, "onDestroy()"); }
}