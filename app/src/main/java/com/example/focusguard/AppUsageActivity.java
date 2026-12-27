/*
 * Projet : FocusGuard
 * Fichier : AppUsageActivity.java
 * Description : Interface de suivi et statistiques d'utilisation
 * Responsable : Aimad Charaf (Membre 3)
 */
package com.example.focusguard;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;

/**
 * ============================================================
 * ACTIVITÉ 3 : AppUsageActivity (Membre 3)
 * ============================================================
 * Liaison avec les vraies API système Android :
 * - UsageStatsManager pour lire le vrai temps d'écran
 * - Service d'accessibilité pour intercepter et bloquer YouTube
 * ============================================================
 */
public class AppUsageActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_LIMIT = 201;

    private MaterialCardView cardSystemPermission;
    private TextView tvPermissionDesc;
    private Button btnActivateRealLink;
    private Spinner spinnerCategory;
    private ListView listViewApps;
    private TextView tvAppsCount;

    private final ArrayList<AppItem> toutesLesApps = new ArrayList<>();
    private final ArrayList<AppItem> appsFiltrees = new ArrayList<>();
    private AppAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_app_usage);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbarUsage);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Vues
        cardSystemPermission = findViewById(R.id.cardSystemPermission);
        tvPermissionDesc = findViewById(R.id.tvPermissionDesc);
        btnActivateRealLink = findViewById(R.id.btnActivateRealLink);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        listViewApps = findViewById(R.id.listViewApps);
        tvAppsCount = findViewById(R.id.tvAppsCount);

        // Données
        creerDonnees();

        adapter = new AppAdapter(this, appsFiltrees);
        listViewApps.setAdapter(adapter);

        configurerSpinner();

        // Clic sur un item
        listViewApps.setOnItemClickListener((parent, view, position, id) -> {
            AppItem appSelectionnee = appsFiltrees.get(position);
            if (appSelectionnee.isBlocked()) {
                afficherEcranDeVerrouillage(appSelectionnee);
            } else {
                ouvrirConfigurationLimite(appSelectionnee);
            }
        });

        // Gestion de la carte d'autorisation système
        btnActivateRealLink.setOnClickListener(v -> {
            if (!UsageStatsHelper.hasUsageStatsPermission(this)) {
                Toast.makeText(this, "Autorisez FocusGuard dans la liste...", Toast.LENGTH_LONG).show();
                UsageStatsHelper.openUsageAccessSettings(this);
            } else if (!UsageStatsHelper.isAccessibilityServiceEnabled(this)) {
                Toast.makeText(this, "Activez le service FocusGuard...", Toast.LENGTH_LONG).show();
                UsageStatsHelper.openAccessibilitySettings(this);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        verifierPermissionsEtActualiserTempsReel();
    }

    /**
     * Vérifie si l'accès système est actif et met à jour les vraies minutes d'utilisation.
     */
    private void verifierPermissionsEtActualiserTempsReel() {
        boolean hasUsage = UsageStatsHelper.hasUsageStatsPermission(this);
        boolean hasAccess = UsageStatsHelper.isAccessibilityServiceEnabled(this);

        if (hasUsage && hasAccess) {
            cardSystemPermission.setVisibility(View.GONE); // Permissions OK !
        } else {
            cardSystemPermission.setVisibility(View.VISIBLE);
            if (!hasUsage) {
                tvPermissionDesc.setText("Étape 1/2 : Autorisez le suivi du temps d'écran dans les paramètres.");
                btnActivateRealLink.setText("1. Activer le suivi du temps");
            } else {
                tvPermissionDesc.setText("Étape 2/2 : Activez le service FocusGuard dans Accessibilité pour bloquer la vraie application YouTube.");
                btnActivateRealLink.setText("2. Activer le service de blocage");
            }
        }

        // Si l'accès au temps d'écran est autorisé, lire les vraies minutes pour YouTube !
        if (hasUsage) {
            for (AppItem app : toutesLesApps) {
                if (app.getPackageName() != null && !app.getPackageName().isEmpty()) {
                    int realMinutes = UsageStatsHelper.getRealUsageMinutes(this, app.getPackageName());
                    if (realMinutes >= 0) {
                        app.setUsageMinutes(realMinutes);
                    }
                }
                // Vérifier si le blocage sauvegardé dans SQLite est actif
                DatabaseHelper dbHelper = new DatabaseHelper(this);
                int savedLimit = dbHelper.getAppLimit(app.getPackageName());
                if (savedLimit > 0) {
                    app.setLimitMinutes(savedLimit);
                }
                if (dbHelper.isAppBlocked(app.getPackageName())) {
                    app.setBlocked(true);
                }
                dbHelper.close();
            }
            if (adapter != null) {
                adapter.notifyDataSetChanged();
            }
        }
    }

    private void ouvrirConfigurationLimite(AppItem app) {
        Intent intent = new Intent(AppUsageActivity.this, SetLimitActivity.class);
        intent.putExtra("appName", app.getName());
        intent.putExtra("packageName", app.getPackageName());
        intent.putExtra("appUsageTime", app.getUsageMinutes());
        intent.putExtra("currentLimit", app.getLimitMinutes());
        startActivityForResult(intent, REQUEST_CODE_LIMIT);
    }

    private void afficherEcranDeVerrouillage(AppItem app) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_lock_screen, null);

        TextView tvName = dialogView.findViewById(R.id.tvBlockedAppName);
        TextView tvMsg = dialogView.findViewById(R.id.tvBlockedMessage);
        TextView tvStats = dialogView.findViewById(R.id.tvBlockedStats);
        Button btnTryLaunch = dialogView.findViewById(R.id.btnTryLaunch);
        Button btnChangeLimit = dialogView.findViewById(R.id.btnChangeLimit);
        Button btnClose = dialogView.findViewById(R.id.btnCloseDialog);

        tvName.setText(app.getName());
        tvStats.setText(String.format("Consommé : %d min  •  Limite : %d min", app.getUsageMinutes(), app.getLimitMinutes()));
        tvMsg.setText(String.format("Vous avez dépassé votre quota autorisé pour %s (%d min consommées / %d min autorisées). L'accès est strictement verrouillé.",
                app.getName(), app.getUsageMinutes(), app.getLimitMinutes()));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(true)
                .create();

        btnTryLaunch.setOnClickListener(v -> {
            Toast.makeText(AppUsageActivity.this,
                    "🛑 ACCÈS BLOQUÉ PAR FOCUSGUARD : " + app.getName() + " ne peut pas s'ouvrir !",
                    Toast.LENGTH_LONG).show();
        });

        btnChangeLimit.setOnClickListener(v -> {
            dialog.dismiss();
            ouvrirConfigurationLimite(app);
        });

        btnClose.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void creerDonnees() {
        // Paquet réel de YouTube : com.google.android.youtube
        toutesLesApps.add(new AppItem("YouTube", "com.google.android.youtube", getString(R.string.category_social), 45));
        toutesLesApps.add(new AppItem("Chrome", "com.android.chrome", getString(R.string.category_productivity), 35));
        toutesLesApps.add(new AppItem("Instagram", "com.instagram.android", getString(R.string.category_social), 85));
        toutesLesApps.add(new AppItem("TikTok", "com.zhiliaoapp.musically", getString(R.string.category_social), 70));
        toutesLesApps.add(new AppItem("WhatsApp", "com.whatsapp", getString(R.string.category_social), 38));
        toutesLesApps.add(new AppItem("Snapchat", "com.snapchat.android", getString(R.string.category_social), 25));
        toutesLesApps.add(new AppItem("Candy Crush", "com.king.candycrushsaga", getString(R.string.category_games), 32));
        toutesLesApps.add(new AppItem("Subway Surfers", "com.kiloo.subwaysurf", getString(R.string.category_games), 15));
        toutesLesApps.add(new AppItem("Google Docs", "com.google.android.apps.docs.editors.docs", getString(R.string.category_productivity), 22));
        toutesLesApps.add(new AppItem("Duolingo", "com.duolingo", getString(R.string.category_productivity), 18));
    }

    private void configurerSpinner() {
        String[] categories = {
                getString(R.string.category_all),
                getString(R.string.category_social),
                getString(R.string.category_games),
                getString(R.string.category_productivity)
        };

        ArrayAdapter<String> adapterSpinner = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapterSpinner);

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filtrerParCategorie(categories[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void filtrerParCategorie(String categorie) {
        appsFiltrees.clear();
        boolean afficherTout = categorie.equals(getString(R.string.category_all));

        for (AppItem app : toutesLesApps) {
            if (afficherTout || app.getCategory().equalsIgnoreCase(categorie)) {
                appsFiltrees.add(app);
            }
        }

        adapter.notifyDataSetChanged();
        tvAppsCount.setText(getString(R.string.total_apps_count, appsFiltrees.size()));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_LIMIT && resultCode == RESULT_OK && data != null) {
            String appName = data.getStringExtra("appName");
            String packageName = data.getStringExtra("packageName");
            int newLimit = data.getIntExtra("newLimit", 0);
            boolean isStrict = data.getBooleanExtra("isStrict", false);

            if (appName != null) {
                for (AppItem app : toutesLesApps) {
                    if (app.getName().equalsIgnoreCase(appName)) {
                        app.setLimitMinutes(newLimit);
                        boolean estBloquee = (isStrict && app.getUsageMinutes() >= newLimit);
                        app.setBlocked(estBloquee);

                        // Enregistrer dans SQLite pour le service de blocage en tâche de fond !
                        if (packageName != null) {
                            DatabaseHelper dbHelper = new DatabaseHelper(this);
                            dbHelper.saveAppLimit(appName, packageName, newLimit, isStrict, estBloquee);
                            dbHelper.close();
                        }

                        if (estBloquee) {
                            Toast.makeText(this, "🔒 " + appName + " est maintenant BLOQUÉE réellement !", Toast.LENGTH_LONG).show();
                        }
                        break;
                    }
                }
                String categorieCourante = spinnerCategory.getSelectedItem().toString();
                filtrerParCategorie(categorieCourante);
            }
        }
    }
}
