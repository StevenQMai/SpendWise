package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.sprintproject.constants.SuccessMessages;
import com.example.sprintproject.model.AuthResult;
import com.example.sprintproject.model.User;
import com.example.sprintproject.repository.AuthRepository;
import com.example.sprintproject.repository.ExpenseRepository;
import com.example.sprintproject.repository.UserRepository;
import com.example.sprintproject.util.InputValidator;
import com.example.sprintproject.util.ThemeManager;
import com.google.firebase.auth.FirebaseUser;

public class LoginViewModel extends ViewModel {

    private final AuthRepository authRepository = AuthRepository.getInstance();
    private final MutableLiveData<AuthResult> authResult = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    /**
     * Helper method to validate email and password
     * @param email User's email
     * @param password User's password
     * @return true if valid, false if validation fails (and sets error messages)
     */
    private boolean validateCredentials(String email, String password) {
        String emailError = InputValidator.validateEmailWithMessage(email);
        if (emailError != null) {
            errorMessage.setValue(emailError);
            authResult.setValue(new AuthResult(false, emailError));
            return false;
        }

        String passwordError = InputValidator.validatePasswordWithMessage(password);
        if (passwordError != null) {
            errorMessage.setValue(passwordError);
            authResult.setValue(new AuthResult(false, passwordError));
            return false;
        }

        return true;
    }

    /**
     * Attempts to login with email and password
     * @param email User's email
     * @param password User's password
     */
    public void login(String email, String password) {
        if (!validateCredentials(email, password)) {
            return;
        }

        isLoading.setValue(true);

        authRepository.signInWithEmailAndPassword(email, password,
                new AuthRepository.AuthCallback() {
                    @Override
                    public void onSuccess(FirebaseUser user) {
                        isLoading.setValue(false);
                        authResult.setValue(new AuthResult(true, "Login Successful"));
                    }

                    @Override
                    public void onError(String error) {
                        isLoading.setValue(false);
                        authResult.setValue(new AuthResult(false, error));
                    }
                });
    }

    /**
     * Creates a new user account with email and password
     * @param email the user's email
     * @param password the user's password
     */
    public void createAccount(String email, String password) {
        if (!validateCredentials(email, password)) {
            return;
        }

        isLoading.setValue(true);

        authRepository.createUserWithEmailAndPassword(email, password,
                new AuthRepository.AuthCallback() {
                    @Override
                    public void onSuccess(FirebaseUser firebaseUser) {
                        isLoading.setValue(false);
                        if (firebaseUser != null) {
                            String userId = firebaseUser.getUid();
                            String userEmail = firebaseUser.getEmail();

                            // Extract username from email (part before @)
                            String username = userEmail != null
                                    ? userEmail.split("@")[0] : "user";

                            // Create User object using 3-parameter constructor
                            User user = new User(userId, userEmail, username);

                            // Set username separately
                            user.setUsername(username);
                            
                            // Set default theme preference to light mode for new users
                            user.setThemePreference(ThemeManager.PREFERENCE_LIGHT);

                            // Save to Firestore
                            createUserDocumentInFirestore(user);
                        } else {
                            authResult.setValue(new AuthResult(true,
                                    SuccessMessages.ACCOUNT_CREATED));
                        }
                    }

                    @Override
                    public void onError(String error) {
                        isLoading.setValue(false);
                        // Parse error message for more user-friendly errors
                        String errorMsg;
                        if (error.contains("email")) {
                            errorMsg = "Invalid email format.";
                        } else if (error.contains("already in use")
                                || error.contains("exists")) {
                            errorMsg = "This user already exists";
                        } else {
                            errorMsg = "Registration Failed: " + error;
                        }
                        authResult.setValue(new AuthResult(false, errorMsg));
                    }
                });
    }

    /**
     * Validates inputs without attempting login
     * @param email User's email
     * @param password User's password
     * @return true if inputs are valid, false otherwise
     */
    public boolean validateInputs(String email, String password) {
        String emailError = InputValidator.validateEmailWithMessage(email);
        if (emailError != null) {
            errorMessage.setValue(emailError);
            return false;
        }

        String passwordError = InputValidator.validatePasswordWithMessage(password);
        if (passwordError != null) {
            errorMessage.setValue(passwordError);
            return false;
        }

        return true;
    }

    // LiveData getters for observers
    public LiveData<AuthResult> getAuthResult() {
        return authResult;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    /**
     * Clears any previous error messages
     */
    public void clearError() {
        errorMessage.setValue(null);
    }

    /**
     * Creates user document in Firestore
     * @param user the user to create in Firestore
     */
    private void createUserDocumentInFirestore(User user) {
        UserRepository.getInstance().createUser(user, new UserRepository.OperationCallback() {
            @Override
            public void onSuccess(String message) {
                // Initialize expenses collection for the new user
                String userId = user.getUid();
                ExpenseRepository.getInstance().initializeExpensesCollection(userId,
                        new ExpenseRepository.OperationCallback() {
                            @Override
                            public void onSuccess(String initMessage) {
                                // Expenses collection initialized successfully
                                authResult.setValue(new AuthResult(true,
                                        SuccessMessages.ACCOUNT_CREATED));
                            }

                            @Override
                            public void onError(String initError) {
                                // Even if initialization fails, account creation was successful
                                // Log the error but don't block account creation
                                authResult.setValue(new AuthResult(true,
                                        SuccessMessages.ACCOUNT_CREATED));
                            }
                        });
            }

            @Override
            public void onError(String error) {
                authResult.setValue(new AuthResult(false,
                        "Error creating user profile: " + error));
            }
        });
    }
}

