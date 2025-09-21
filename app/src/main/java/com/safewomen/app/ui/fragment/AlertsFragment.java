package com.safewomen.app.ui.fragment;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.tabs.TabLayout;
import com.safewomen.app.R;
import com.safewomen.app.data.database.entity.SOSAlert;
import com.safewomen.app.ui.adapter.SOSAlertAdapter;
import com.safewomen.app.viewmodel.SOSAlertViewModel;
import com.safewomen.app.viewmodel.UserViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AlertsFragment extends Fragment implements SOSAlertAdapter.AlertItemListener {
    private SOSAlertViewModel alertViewModel;
    private UserViewModel userViewModel;
    private SOSAlertAdapter adapter;
    
    private SwipeRefreshLayout swipeRefreshLayout;
    private TabLayout tabLayout;
    private RecyclerView recyclerView;
    private View loadingView;
    private View emptyView;
    private TextView emptyText;
    private View dateFilterLayout;
    private Button startDateButton;
    private Button endDateButton;
    private Button applyFilterButton;
    
    private Calendar startDate = Calendar.getInstance();
    private Calendar endDate = Calendar.getInstance();
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private SimpleDateFormat displayDateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        alertViewModel = new ViewModelProvider(requireActivity()).get(SOSAlertViewModel.class);
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_alerts, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        tabLayout = view.findViewById(R.id.tabLayout);
        recyclerView = view.findViewById(R.id.alertsRecyclerView);
        loadingView = view.findViewById(R.id.loadingView);
        emptyView = view.findViewById(R.id.emptyView);
        emptyText = view.findViewById(R.id.emptyText);
        dateFilterLayout = view.findViewById(R.id.dateFilterLayout);
        startDateButton = view.findViewById(R.id.startDateButton);
        endDateButton = view.findViewById(R.id.endDateButton);
        applyFilterButton = view.findViewById(R.id.applyFilterButton);

        // Setup RecyclerView
        adapter = new SOSAlertAdapter(new ArrayList<>(), this);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        // Setup SwipeRefreshLayout
        swipeRefreshLayout.setOnRefreshListener(this::refreshAlerts);

        // Setup TabLayout
        tabLayout.addTab(tabLayout.newTab().setText(R.string.active_alerts));
        tabLayout.addTab(tabLayout.newTab().setText(R.string.alert_history));
        
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                dateFilterLayout.setVisibility(tab.getPosition() == 1 ? View.VISIBLE : View.GONE);
                refreshAlerts();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        // Setup date buttons
        startDateButton.setOnClickListener(v -> showDatePicker(true));
        endDateButton.setOnClickListener(v -> showDatePicker(false));
        applyFilterButton.setOnClickListener(v -> loadAlertHistory());

        updateDateButtonsText();

        // Set up observers
        alertViewModel.getAlerts().observe(getViewLifecycleOwner(), alerts -> {
            adapter.updateAlerts(alerts);
            updateEmptyState(alerts);
            swipeRefreshLayout.setRefreshing(false);
        });

        alertViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            loadingView.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            if (!isLoading) {
                swipeRefreshLayout.setRefreshing(false);
            }
        });

        alertViewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
                swipeRefreshLayout.setRefreshing(false);
            }
        });

        // Initial load
        refreshAlerts();
    }

    private void refreshAlerts() {
        Integer userId = userViewModel.getCurrentUser().getValue() != null ?
            userViewModel.getCurrentUser().getValue().getId() : null;
        if (userId != null) {
            if (tabLayout.getSelectedTabPosition() == 0) {
                alertViewModel.loadActiveAlerts(userId);
                emptyText.setText(R.string.no_active_alerts);
            } else {
                loadAlertHistory();
                emptyText.setText(R.string.no_alerts_in_date_range);
            }
        }
    }

    private void updateEmptyState(List<SOSAlert> alerts) {
        if (alerts.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void showDatePicker(boolean isStartDate) {
        Calendar calendar = isStartDate ? startDate : endDate;
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            requireContext(),
            (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateDateButtonsText();
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void updateDateButtonsText() {
        startDateButton.setText(displayDateFormat.format(startDate.getTime()));
        endDateButton.setText(displayDateFormat.format(endDate.getTime()));
    }

    private void loadAlertHistory() {
        Integer userId = userViewModel.getCurrentUser().getValue() != null ?
            userViewModel.getCurrentUser().getValue().getId() : null;
        if (userId != null) {
            String startDateStr = dateFormat.format(startDate.getTime());
            String endDateStr = dateFormat.format(endDate.getTime());
            alertViewModel.loadAlertHistory(userId, startDateStr, endDateStr);
        }
    }

    @Override
    public void onAlertClick(SOSAlert alert) {
        // Show alert details dialog
        new AlertDetailsDialogFragment(alert)
            .show(getChildFragmentManager(), "alert_details");
    }

    @Override
    public void onStatusChange(SOSAlert alert, String newStatus) {
        alertViewModel.updateAlertStatus(alert.getId(), newStatus);
    }
} 