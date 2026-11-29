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
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.Locale;

/**
 * ============================================================
 * ACTIVITÉ 4 : SetLimitActivity (Membre 4)
 * ============================================================
 * Configuration des limites réelles avec répercussion sur le système Android.
 * ============================================================
 */
public class SetLimitActivity extends AppCompatActivity {

    private static final String TAG = "SetLimitActivity";

    private TextView tvAppName, tvAppUsage, tvLimitValue, tvTargetInitial;
    private SeekBar seekBarLimit;
    private RadioGroup radioGroupMode;
    private RadioButton radioStrict;
    private CheckBox chkNotifications;
    private Button btnStartTime, btnEndTime, btnSaveLimit;
    private TextView tvStartTime, tvEndTime;

    private String appName = "";
    private String packageName = "";
    private int appUsageTime = 0;
    private int limiteEnMinutes = 5; // Permet de tester facilement dès 1 minute

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_set_limit);

        Toolbar toolbar = findViewById(R.id.toolbarLimit);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        tvTargetInitial = findViewById(R.id.tvTargetInitial);
        tvAppName = findViewById(R.id.tvAppName);
        tvAppUsage = findViewById(R.id.tvAppUsage);
        tvLimitValue = findViewById(R.id.tvLimitValue);
        seekBarLimit = findViewById(R.id.seekBarLimit);
        radioGroupMode = findViewById(R.id.radioGroupMode);
        radioStrict = findViewById(R.id.radioStrict);
        chkNotifications = findViewById(R.id.chkNotifications);
        btnStartTime = findViewById(R.id.btnStartTime);
        btnEndTime = findViewById(R.id.btnEndTime);
        tvStartTime = findViewById(R.id.tvStartTime);
        tvEndTime = findViewById(R.id.tvEndTime);
        btnSaveLimit = findViewById(R.id.btnSaveLimit);

        // Données reçues via Intent
        appName = getIntent().getStringExtra("appName");
        packageName = getIntent().getStringExtra("packageName");
        appUsageTime = getIntent().getIntExtra("appUsageTime", 0);
        int currentLimit = getIntent().getIntExtra("currentLimit", 0);
        if (currentLimit > 0) {
            limiteEnMinutes = currentLimit;
        }

        if (appName != null && !appName.isEmpty()) {
            tvAppName.setText(appName);
            tvTargetInitial.setText(appName.substring(0, 1).toUpperCase());
        }
        tvAppUsage.setText(getString(R.string.target_app_usage, appUsageTime));

        seekBarLimit.setProgress(limiteEnMinutes);
        mettreAJourTexteLimite(limiteEnMinutes);

        configurerSeekBar();
        configurerHeures();
        btnSaveLimit.setOnClickListener(v -> confirmerEnregistrement());
    }

    private void mettreAJourTexteLimite(int minutes) {
        limiteEnMinutes = minutes;
        tvLimitValue.setText(getString(R.string.limit_duration_text, minutes));
    }

    private void configurerSeekBar() {
        seekBarLimit.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                // Minimum 1 minute pour faciliter les tests
                int valeur = Math.max(progress, 1);
                mettreAJourTexteLimite(valeur);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void configurerHeures() {
        btnStartTime.setOnClickListener(v -> {
            TimePickerDialog dialog = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                String texte = String.format(Locale.getDefault(), "Début : %02d:%02d", hourOfDay, minute);
                tvStartTime.setText(texte);
            }, 22, 0, true);
            dialog.show();
        });

        btnEndTime.setOnClickListener(v -> {
            TimePickerDialog dialog = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                String texte = String.format(Locale.getDefault(), "Fin : %02d:%02d", hourOfDay, minute);
                tvEndTime.setText(texte);
            }, 7, 0, true);
            dialog.show();
        });
    }

    private void confirmerEnregistrement() {
        boolean isStrict = radioStrict.isChecked();
        boolean estDepassee = appUsageTime >= limiteEnMinutes;

        String avertissement = "";
        if (isStrict && estDepassee) {
            avertissement = "\n\n⚠️ ATTENTION : Vous avez déjà consommé " + appUsageTime + " min. "
                    + appName + " sera IMMÉDIATEMENT BLOQUÉE en mode strict !";
        }

        String message = getString(R.string.dialog_save_message, limiteEnMinutes, appName) + avertissement;

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_save_title))
                .setMessage(message)
                .setIcon(isStrict && estDepassee ? R.drawable.ic_lock_red : R.drawable.ic_lock)
                .setPositiveButton(getString(R.string.dialog_confirm), (dialog, which) -> {
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("appName", appName);
                    resultIntent.putExtra("packageName", packageName);
                    resultIntent.putExtra("newLimit", limiteEnMinutes);
                    resultIntent.putExtra("isStrict", isStrict);
                    resultIntent.putExtra("successMessage", getString(R.string.toast_limit_saved, appName));
                    setResult(RESULT_OK, resultIntent);

                    // Sauvegarder également directement dans SharedPreferences
                    if (packageName != null && !packageName.isEmpty()) {
                        SharedPreferencesHelper.saveAppLimit(this, packageName, limiteEnMinutes, isStrict, (isStrict && estDepassee));
                    }

                    Toast.makeText(this, getString(R.string.toast_limit_saved, appName), Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(getString(R.string.dialog_no), null)
                .show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause() exécuté.");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume() exécuté.");
    }
}
