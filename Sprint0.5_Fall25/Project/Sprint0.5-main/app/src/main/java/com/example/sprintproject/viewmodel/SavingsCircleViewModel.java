package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.CircleInvitation;
import com.example.sprintproject.model.CircleMember;
import com.example.sprintproject.model.SavingsCircle;
import com.example.sprintproject.repository.SavingsCircleRepository;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class SavingsCircleViewModel extends ViewModel {
    // Constants (SonarQube: avoid magic strings)
    private static final String ERROR_PREFIX = "Error: ";
    
    private final SavingsCircleRepository repository = 
        SavingsCircleRepository.getInstance();
    
    private final MutableLiveData<String> operationResult = new MutableLiveData<>();
    private final MutableLiveData<List<SavingsCircle>> userCircles = 
        new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<CircleInvitation>> pendingInvitations = 
        new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<SavingsCircle> currentCircle = new MutableLiveData<>();
    
    // Listener registration for cleanup (SonarQube: resource management)
    private ListenerRegistration circleListener;
    
    // Getters for LiveData
    public LiveData<String> getOperationResult() {
        return operationResult;
    }
    
    public LiveData<List<SavingsCircle>> getUserCircles() {
        return userCircles;
    }
    
    public LiveData<List<CircleInvitation>> getPendingInvitations() {
        return pendingInvitations;
    }
    
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }
    
    public LiveData<SavingsCircle> getCurrentCircle() {
        return currentCircle;
    }
    
    // Helper methods to reduce duplication (SonarQube: DRY principle)
    private void handleSuccess(String message) {
        isLoading.setValue(false);
        operationResult.setValue(message);
    }
    
    private void handleError(String error) {
        isLoading.setValue(false);
        operationResult.setValue(ERROR_PREFIX + error);
    }
    
    /**
     * Create a new savings circle
     * @param groupName Name of the group
     * @param creatorEmail Email of circle creator
     * @param challengeTitle Title of the savings challenge
     * @param goalAmount Target amount to save
     * @param frequency Savings frequency (weekly/monthly)
     * @param notes Optional notes for the circle
     */
    public void createCircle(String groupName, String creatorEmail, 
                           String challengeTitle, double goalAmount,
                           String frequency, String notes) {
        isLoading.setValue(true);
        
        SavingsCircle circle = new SavingsCircle(
            groupName, null, creatorEmail, challengeTitle,
            goalAmount, frequency, notes
        );
        
        repository.createCircle(circle, new SavingsCircleRepository.OperationCallback() {
            @Override
            public void onSuccess(String message) {
                handleSuccess(message);
                loadUserCircles(); // Refresh list
            }
            
            @Override
            public void onError(String error) {
                handleError(error);
            }
        });
    }
    
    /**
     * Load all circles for current user
     */
    public void loadUserCircles() {
        isLoading.setValue(true);
        
        repository.getUserCircles(new SavingsCircleRepository.CircleCallback() {
            @Override
            public void onSuccess(List<SavingsCircle> circles) {
                isLoading.setValue(false);
                userCircles.setValue(circles);
            }
            
            @Override
            public void onError(String error) {
                handleError(error);
                userCircles.setValue(new ArrayList<>());
            }
        });
    }
    
    /**
     * Load pending invitations for current user
     */
    public void loadPendingInvitations() {
        isLoading.setValue(true);
        
        repository.getPendingInvitations(
            new SavingsCircleRepository.InvitationCallback() {
                @Override
                public void onSuccess(List<CircleInvitation> invitations) {
                    isLoading.setValue(false);
                    pendingInvitations.setValue(invitations);
                }
                
                @Override
                public void onError(String error) {
                    handleError(error);
                    pendingInvitations.setValue(new ArrayList<>());
                }
            }
        );
    }
    
    /**
     * Send invitation to join circle
     * @param circleId ID of the savings circle
     * @param inviteeEmail Email of person to invite
     */
    public void sendInvitation(String circleId, String inviteeEmail) {
        isLoading.setValue(true);
        
        repository.sendInvitation(circleId, inviteeEmail,
            new SavingsCircleRepository.OperationCallback() {
                @Override
                public void onSuccess(String message) {
                    handleSuccess(message);
                }
                
                @Override
                public void onError(String error) {
                    handleError(error);
                }
            }
        );
    }
    
    /**
     * Accept an invitation
     * @param circleId ID of the savings circle
     * @param invitationId ID of the invitation to accept
     */
    public void acceptInvitation(String circleId, String invitationId) {
        isLoading.setValue(true);
        
        repository.acceptInvitation(circleId, invitationId,
            new SavingsCircleRepository.OperationCallback() {
                @Override
                public void onSuccess(String message) {
                    handleSuccess(message);
                    loadPendingInvitations(); // Refresh invitations
                    loadUserCircles(); // Refresh circles
                }
                
                @Override
                public void onError(String error) {
                    handleError(error);
                }
            }
        );
    }
    
    /**
     * Decline an invitation
     * @param circleId ID of the savings circle
     * @param invitationId ID of the invitation to decline
     */
    public void declineInvitation(String circleId, String invitationId) {
        isLoading.setValue(true);
        
        repository.declineInvitation(circleId, invitationId,
            new SavingsCircleRepository.OperationCallback() {
                @Override
                public void onSuccess(String message) {
                    handleSuccess(message);
                    loadPendingInvitations(); // Refresh invitations
                }
                
                @Override
                public void onError(String error) {
                    handleError(error);
                }
            }
        );
    }
    
    /**
     * Delete a circle (creator only)
     * @param circleId ID of the circle to delete
     */
    public void deleteCircle(String circleId) {
        isLoading.setValue(true);
        
        repository.deleteCircle(circleId,
            new SavingsCircleRepository.OperationCallback() {
                @Override
                public void onSuccess(String message) {
                    handleSuccess(message);
                    loadUserCircles(); // Refresh list
                }
                
                @Override
                public void onError(String error) {
                    handleError(error);
                }
            }
        );
    }
    
    /**
     * Subscribe to real-time updates for a circle
     * @param circleId ID of the circle to monitor
     */
    public void subscribeToCircleUpdates(String circleId) {
        // Remove existing listener if any (resource management)
        if (circleListener != null) {
            circleListener.remove();
        }
        
        circleListener = repository.addCircleListener(circleId,
            new SavingsCircleRepository.CircleUpdateListener() {
                @Override
                public void onCircleUpdated(SavingsCircle circle) {
                    currentCircle.setValue(circle);
                }
                
                @Override
                public void onError(String error) {
                    operationResult.setValue(ERROR_PREFIX + error);
                }
            }
        );
    }
    
    /**
     * Get members of a circle with callback
     * @param circleId Circle ID
     * @param callback Callback for results
     */
    public void getCircleMembers(String circleId, MembersLoadCallback callback) {
        repository.getCircleMembers(circleId, 
            new SavingsCircleRepository.MemberCallback() {
                @Override
                public void onSuccess(List<CircleMember> members) {
                    callback.onSuccess(members);
                }
                
                @Override
                public void onError(String error) {
                    callback.onError(error);
                }
            }
        );
    }
    
    @Override
    protected void onCleared() {
        super.onCleared();
        // Clean up listeners (SonarQube: resource leak prevention)
        if (circleListener != null) {
            circleListener.remove();
            circleListener = null;
        }
    }
    
    /**
     * Callback interface for loading members
     */
    public interface MembersLoadCallback {
        void onSuccess(List<CircleMember> members);
        void onError(String error);
    }
}
