package com.safewomen.app.ui.fragment;

import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.safewomen.app.R;
import com.safewomen.app.data.database.entity.SOSAlert;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class AlertDetailsDialogFragment extends DialogFragment {
    private final SOSAlert alert;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm:ss", Locale.getDefault());

    public AlertDetailsDialogFragment(SOSAlert alert) {
        this.alert = alert;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_alert_details, null);

        // Initialize views
        TextView dateTimeText = view.findViewById(R.id.dateTimeText);
        TextView statusText = view.findViewById(R.id.statusText);
        Button viewLocationButton = view.findViewById(R.id.viewLocationButton);
        Button playAudioButton = view.findViewById(R.id.playAudioButton);
        Button closeButton = view.findViewById(R.id.closeButton);

        // Set values
        dateTimeText.setText(dateFormat.format(alert.getCreatedAt()));
        statusText.setText(getString(R.string.alert_status, alert.getStatus()));

        // Set up click listeners
        viewLocationButton.setOnClickListener(v -> {
            String uri = String.format(Locale.ENGLISH, "geo:%f,%f?q=%f,%f(Alert Location)",
                alert.getLatitude(), alert.getLongitude(),
                alert.getLatitude(), alert.getLongitude());
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            startActivity(intent);
        });

        if (alert.getAudioUrl() != null && !alert.getAudioUrl().isEmpty()) {
            playAudioButton.setVisibility(View.VISIBLE);
            playAudioButton.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(Uri.parse(alert.getAudioUrl()), "audio/*");
                startActivity(intent);
            });
        } else {
            playAudioButton.setVisibility(View.GONE);
        }

        closeButton.setOnClickListener(v -> dismiss());

        return new MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.alert_details)
            .setView(view)
            .create();
    }
} 