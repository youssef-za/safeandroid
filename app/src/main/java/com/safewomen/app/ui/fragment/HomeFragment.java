package com.safewomen.app.ui.fragment;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.safewomen.app.R;
import com.safewomen.app.viewmodel.EmergencyContactViewModel;
import com.safewomen.app.viewmodel.SOSAlertViewModel;
import com.safewomen.app.viewmodel.UserViewModel;

public class HomeFragment extends Fragment {
    private static final int LOCATION_PERMISSION_REQUEST = 1001;
    
    private UserViewModel userViewModel;
    private SOSAlertViewModel sosAlertViewModel;
    private EmergencyContactViewModel contactViewModel;
    private FusedLocationProviderClient fusedLocationClient;
    
    private Button sosButton;
    private FloatingActionButton contactsButton;
    private FloatingActionButton alertsButton;
    private TextView welcomeText;
    private View loadingView;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        sosAlertViewModel = new ViewModelProvider(requireActivity()).get(SOSAlertViewModel.class);
        contactViewModel = new ViewModelProvider(requireActivity()).get(EmergencyContactViewModel.class);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize views
        sosButton = view.findViewById(R.id.sosButton);
        contactsButton = view.findViewById(R.id.contactsButton);
        alertsButton = view.findViewById(R.id.alertsButton);
        welcomeText = view.findViewById(R.id.welcomeText);
        loadingView = view.findViewById(R.id.loadingView);

        // Set up observers
        userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                welcomeText.setText(getString(R.string.welcome_user, user.getFullName()));
                // Load contact count
                int contactCount = contactViewModel.getContactCount(user.getId());
                if (contactCount == 0) {
                    Toast.makeText(requireContext(), R.string.add_emergency_contacts_reminder, Toast.LENGTH_LONG).show();
                }
            }
        });

        sosAlertViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            loadingView.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            sosButton.setEnabled(!isLoading);
        });

        sosAlertViewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });

        // Set up click listeners
        sosButton.setOnClickListener(v -> triggerSOS());
        
        contactsButton.setOnClickListener(v -> 
            Navigation.findNavController(v).navigate(R.id.action_homeFragment_to_contactsFragment)
        );
        
        alertsButton.setOnClickListener(v -> 
            Navigation.findNavController(v).navigate(R.id.action_homeFragment_to_alertsFragment)
        );
    }

    private void triggerSOS() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                createSOSAlert(location);
            } else {
                Toast.makeText(requireContext(), R.string.location_not_available, Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(requireContext(), R.string.location_error, Toast.LENGTH_SHORT).show();
        });
    }

    private void createSOSAlert(Location location) {
        Integer userId = userViewModel.getCurrentUser().getValue() != null ? 
            userViewModel.getCurrentUser().getValue().getId() : null;
            
        if (userId != null) {
            sosAlertViewModel.createAlert(userId, location, null); // No audio for now
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                triggerSOS();
            } else {
                Toast.makeText(requireContext(), R.string.location_permission_required, Toast.LENGTH_SHORT).show();
            }
        }
    }
} 