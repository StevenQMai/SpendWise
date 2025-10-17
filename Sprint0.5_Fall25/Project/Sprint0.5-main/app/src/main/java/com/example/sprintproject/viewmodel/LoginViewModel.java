package com.example.sprintproject.viewmodel;

import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.sprintproject.model.AuthResult;
import com.example.sprintproject.model.User;
import com.example.sprintproject.util.InputValidator;
import com.example.sprintproject.view.LoginActivity;
import com.example.sprintproject.view.MainActivity;
import com.example.sprintproject.view.RegisterActivity;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.concurrent.Executor;

public class LoginViewModel extends ViewModel {

    private final MutableLiveData<AuthResult> authResult = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    /**
     * Attempts to login with email and password
     * @param email User's email
     * @param password User's password
     */
    public void login(String email, String password, FirebaseAuth mAuth) {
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

        mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            isLoading.setValue(false);
            if (task.isSuccessful()) {
                authResult.setValue(new AuthResult(true, "Login Successful"));
            } else {
                String msg = task.getException() != null ? task.getException().getMessage() : "Login failed";
                authResult.setValue(new AuthResult(false, msg));
            }
        });

    }

    public void createAccount(String email, String password, FirebaseAuth mAuth) {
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

        mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            isLoading.setValue(false);
            if (task.isSuccessful()) {
                // Get the newly created user
                com.google.firebase.auth.FirebaseUser firebaseUser = mAuth.getCurrentUser();
                if (firebaseUser != null) {
                    String userId = firebaseUser.getUid();
                    String userEmail = firebaseUser.getEmail();

                    // Extract username from email (part before @)
                    String username = userEmail != null ? userEmail.split("@")[0] : "user";

                    // Create User object using 3-parameter constructor
                    User user = new User(userId, userEmail, username);

                    // Set username separately
                    user.setUsername(username);

                    // Save to Firestore
                    createUserDocumentInFirestore(user);
                } else {
                    authResult.setValue(new AuthResult(true, "Account Creation Successful!"));
                }
            } else {
                String errorMsg;
                try {
                    throw task.getException();
                } catch (FirebaseAuthInvalidCredentialsException e) {
                    errorMsg = "Invalid email format.";
                } catch (FirebaseAuthUserCollisionException e) {
                    errorMsg = "This user already exists";
                } catch (Exception e) {
                    errorMsg = "Registration Failed";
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
     */
    private void createUserDocumentInFirestore(User user) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("users")
                .document(user.getUid())
                .set(user)
                .addOnSuccessListener(aVoid -> {
                    authResult.setValue(new AuthResult(true, "Account Creation Successful!"));
                })
                .addOnFailureListener(e -> {
                    authResult.setValue(new AuthResult(false, "Error creating user profile: " + e.getMessage()));
                });
    }
}

