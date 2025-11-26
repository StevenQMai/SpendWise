package com.example.sprintproject.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.repository.AuthRepository;
import com.example.sprintproject.repository.UserRepository;
import com.example.sprintproject.util.ThemeManager;
import com.example.sprintproject.viewmodel.LoginViewModel;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private TextInputEditText emailText;
    private TextInputEditText passwordText;
    private Button btnLogin;
    private Button btnCreateAccount;
    private Button btnQuit;
    private LoginViewModel loginViewModel;

    //On create for Login activity
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseApp.initializeApp(this);
        
        // Apply theme before setting content view
        // Check if user is already logged in to fetch their theme preference
        com.google.firebase.auth.FirebaseUser currentUser =
                FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            // User is logged in, fetch theme preference from database
            fetchAndApplyUserTheme(currentUser.getUid());
        } else {
            // Not logged in, use SharedPreferences (defaults to Light Mode)
            ThemeManager themeManager = ThemeManager.getInstance(this);
            themeManager.applyTheme(this);
        }
        
        setContentView(R.layout.activity_login);

        // Initialize UI components
        initializeViews();

        // Set up click listeners
        setupClickListeners();

        loginViewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        loginViewModel.getAuthResult().observe(this, authResult -> {
            if (authResult.isSuccess()) {
                ensureUserDocumentExists();
                
                // Fetch and apply user's theme preference from database
                com.google.firebase.auth.FirebaseUser loggedInUser = 
                        AuthRepository.getInstance().getCurrentUser();
                if (loggedInUser != null) {
                    fetchAndApplyUserTheme(loggedInUser.getUid());
                }
                
                Toast.makeText(LoginActivity.this, authResult.getMessage(),
                        Toast.LENGTH_SHORT).show();
                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                finish();
            } else {
                Toast.makeText(LoginActivity.this, authResult.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });

        loginViewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(LoginActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void initializeViews() {
        emailText = findViewById(R.id.emailText);
        passwordText = findViewById(R.id.passwordText);
        btnLogin = findViewById(R.id.btnLogin);
        btnCreateAccount = findViewById(R.id.btnCreateAccount);
        btnQuit = findViewById(R.id.btnQuit);
    }

    private void setupClickListeners() {
        // Login button click listener
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleLogin();
            }
        });

        // Create Account button click listener
        btnCreateAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToRegister();
            }
        });

        // Quit button click listener
        btnQuit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                exitApp();
            }
        });
    }

    private void handleLogin() {
        String email = emailText.getText().toString().trim();
        String password = passwordText.getText().toString().trim();

        // Validate inputs
        if (!validateInputs(email, password)) {
            return;
        }

        loginViewModel.login(email, password);
    }

    private boolean validateInputs(String email, String password) {
        // Check if email is empty
        if (TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show();
            emailText.requestFocus();
            return false;
        }

        // Check if email is valid format
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Please enter a valid email address", Toast.LENGTH_SHORT).show();
            emailText.requestFocus();
            return false;
        }

        // Check if password is empty
        if (TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please enter your password", Toast.LENGTH_SHORT).show();
            passwordText.requestFocus();
            return false;
        }

        // Check password minimum length
        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters",
                    Toast.LENGTH_SHORT).show();
            passwordText.requestFocus();
            return false;
        }

        return true;
    }

    private void navigateToRegister() {
        Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
        startActivity(intent);
    }

    private void exitApp() {
        // Exit the app completely
        finishAffinity();
    }

    private void ensureUserDocumentExists() {
        com.google.firebase.auth.FirebaseUser currentUser =
                AuthRepository.getInstance().getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            String email = currentUser.getEmail();

            UserRepository.getInstance().checkAndCreateUserDocument(userId, email,
                    new UserRepository.OperationCallback() {
                        @Override
                        public void onSuccess(String message) {
                            Log.d(TAG, "User document check/create successful: " + message);
                        }

                        @Override
                        public void onError(String error) {
                            Log.e(TAG, "Error checking/creating user document: " + error);
                        }
                    });
        }
    }

    /**
     * Fetch user's theme preference from database and apply it
     * @param userId the user ID
     */
    private void fetchAndApplyUserTheme(String userId) {
        UserRepository.getInstance().getUserThemePreference(userId,
                new UserRepository.ThemeCallback() {
                    @Override
                    public void onSuccess(String themePreference) {
                        ThemeManager themeManager = ThemeManager.getInstance(LoginActivity.this);
                        if (themePreference != null) {
                            // User has a saved preference, apply it
                            themeManager.setThemeFromPreference(themePreference);
                        } else {
                            // No preference saved, use SharedPreferences (defaults to Light Mode)
                            themeManager.applyTheme(LoginActivity.this);
                        }
                    }

                    @Override
                    public void onError(String error) {
                        // On error, use SharedPreferences (defaults to Light Mode)
                        Log.e(TAG, "Error fetching theme preference: " + error);
                        ThemeManager themeManager = ThemeManager.getInstance(LoginActivity.this);
                        themeManager.applyTheme(LoginActivity.this);
                    }
                });
    }
}

