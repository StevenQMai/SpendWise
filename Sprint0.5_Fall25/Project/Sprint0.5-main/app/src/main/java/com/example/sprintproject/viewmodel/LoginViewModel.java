package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.sprintproject.model.AuthResult;
import com.example.sprintproject.model.User;
import com.example.sprintproject.util.InputValidator;

public class LoginViewModel extends ViewModel {

    private final MutableLiveData<AuthResult> authResult = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    /**
     * Attempts to login with email and password
     * @param email User's email
     * @param password User's password
     */
    public void login(String email, String password) {
        // Validate email
        String emailError = InputValidator.validateEmailWithMessage(email);
        if (emailError != null) {
            errorMessage.setValue(emailError);
            authResult.setValue(new AuthResult(false, emailError));
            return;
        }

        // Validate password
        String passwordError = InputValidator.validatePasswordWithMessage(password);
        if (passwordError != null) {
            errorMessage.setValue(passwordError);
            authResult.setValue(new AuthResult(false, passwordError));
            return;
        }

        // Set loading state
        isLoading.setValue(true);

        // TODO: Implement Firebase authentication here
        // For now, simulate successful login
        // When Firebase is integrated, this will call FirebaseAuth.getInstance().signInWithEmailAndPassword()

        // Simulate authentication delay
        simulateAuthentication(email, password);
    }

    /**
     * Simulates authentication - will be replaced with Firebase
     */
    private void simulateAuthentication(String email, String password) {
        // This is a placeholder - Firebase will replace this
        // For now, just set success
        User user = new User(email);
        authResult.setValue(new AuthResult(true, "Login successful"));
        isLoading.setValue(false);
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
}

