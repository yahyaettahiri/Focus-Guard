package com.example.focusguard;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.util.List;

/**
 * Adaptateur personnalisé étendant ArrayAdapter.
 * Gère l'affichage visuel dynamique des applications (actif ou BLOQUÉ 🔒).
 */
public class AppAdapter extends ArrayAdapter<AppItem> {

    public AppAdapter(@NonNull Context context, @NonNull List<AppItem> objects) {
        super(context, 0, objects);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_app, parent, false);
        }

        AppItem item = getItem(position);
        if (item != null) {
            FrameLayout layoutCircle = (FrameLayout) convertView.findViewById(R.id.tvAppInitial).getParent();
            TextView tvInitial = convertView.findViewById(R.id.tvAppInitial);
            TextView tvName = convertView.findViewById(R.id.tvItemAppName);
            TextView tvCategory = convertView.findViewById(R.id.tvItemAppCategory);
            TextView tvTime = convertView.findViewById(R.id.tvItemAppTime);

            tvName.setText(item.getName());
            tvCategory.setText(item.getCategory());

            if (!item.getName().isEmpty()) {
                tvInitial.setText(item.getName().substring(0, 1).toUpperCase());
            }

            // Statut BLOQUÉ ou NORMAL
            if (item.isBlocked()) {
                // Style d'alerte rouge
                tvTime.setBackgroundResource(R.drawable.bg_badge_red);
                tvTime.setText("BLOQUÉE 🔒");
                tvTime.setTextColor(ContextCompat.getColor(getContext(), R.color.accent_red));

                layoutCircle.setBackgroundResource(R.drawable.bg_circle_red);
                tvInitial.setTextColor(ContextCompat.getColor(getContext(), R.color.accent_red));
            } else {
                // Style normal teal
                tvTime.setBackgroundResource(R.drawable.bg_badge_teal);
                tvTime.setText(item.getFormattedTime());
                tvTime.setTextColor(ContextCompat.getColor(getContext(), R.color.primary_dark));

                layoutCircle.setBackgroundResource(R.drawable.bg_circle_teal);
                tvInitial.setTextColor(ContextCompat.getColor(getContext(), R.color.primary));
            }
        }

        return convertView;
    }
}
