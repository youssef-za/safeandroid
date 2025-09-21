package com.safewomen.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.safewomen.app.R;
import com.safewomen.app.data.database.entity.SOSAlert;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class SOSAlertAdapter extends RecyclerView.Adapter<SOSAlertAdapter.AlertViewHolder> {
    private List<SOSAlert> alerts;
    private final AlertItemListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());

    public interface AlertItemListener {
        void onAlertClick(SOSAlert alert);
        void onStatusChange(SOSAlert alert, String newStatus);
    }

    public SOSAlertAdapter(List<SOSAlert> alerts, AlertItemListener listener) {
        this.alerts = alerts;
        this.listener = listener;
    }

    public void updateAlerts(List<SOSAlert> newAlerts) {
        this.alerts = newAlerts;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AlertViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_sos_alert, parent, false);
        return new AlertViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AlertViewHolder holder, int position) {
        SOSAlert alert = alerts.get(position);
        holder.bind(alert);
    }

    @Override
    public int getItemCount() {
        return alerts.size();
    }

    class AlertViewHolder extends RecyclerView.ViewHolder {
        private final TextView dateTimeText;
        private final TextView statusText;
        private final Button resolveButton;
        private final Button cancelButton;

        AlertViewHolder(@NonNull View itemView) {
            super(itemView);
            dateTimeText = itemView.findViewById(R.id.dateTimeText);
            statusText = itemView.findViewById(R.id.statusText);
            resolveButton = itemView.findViewById(R.id.resolveButton);
            cancelButton = itemView.findViewById(R.id.cancelButton);
        }

        void bind(SOSAlert alert) {
            dateTimeText.setText(dateFormat.format(alert.getCreatedAt()));
            statusText.setText(alert.getStatus());

            // Show/hide action buttons based on status
            boolean isActive = "ACTIVE".equals(alert.getStatus());
            resolveButton.setVisibility(isActive ? View.VISIBLE : View.GONE);
            cancelButton.setVisibility(isActive ? View.VISIBLE : View.GONE);

            itemView.setOnClickListener(v -> listener.onAlertClick(alert));
            
            resolveButton.setOnClickListener(v -> 
                listener.onStatusChange(alert, "RESOLVED")
            );
            
            cancelButton.setOnClickListener(v -> 
                listener.onStatusChange(alert, "CANCELLED")
            );

            // Set background color based on status
            int bgColorRes;
            switch (alert.getStatus()) {
                case "ACTIVE":
                    bgColorRes = R.color.alert_active_bg;
                    break;
                case "RESOLVED":
                    bgColorRes = R.color.alert_resolved_bg;
                    break;
                case "CANCELLED":
                    bgColorRes = R.color.alert_cancelled_bg;
                    break;
                default:
                    bgColorRes = android.R.color.transparent;
            }
            itemView.setBackgroundResource(bgColorRes);
        }
    }
} 