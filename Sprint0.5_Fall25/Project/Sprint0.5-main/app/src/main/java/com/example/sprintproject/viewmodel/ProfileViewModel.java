package com.example.sprintproject.viewmodel;

import android.net.Uri;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.Friend;
import com.example.sprintproject.model.User;
import com.example.sprintproject.repository.BudgetRepository;
import com.example.sprintproject.repository.ExpenseRepository;
import com.example.sprintproject.repository.StorageRepository;
import com.example.sprintproject.repository.UserRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for ProfileActivity
 * Manages user profile data, statistics, and friends
 */
public class ProfileViewModel extends ViewModel {
    private final UserRepository userRepository;
    private final StorageRepository storageRepository;
    private final BudgetRepository budgetRepository;
    private final ExpenseRepository expenseRepository;
    private final FirebaseAuth auth;

    private final MutableLiveData<User> currentUser = new MutableLiveData<>();
    private final MutableLiveData<String> profilePictureUrl = new MutableLiveData<>();
    private final MutableLiveData<Integer> totalExpenses = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> totalBudgets = new MutableLiveData<>(0);
    private final MutableLiveData<List<Friend>> friendsList = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Friend>> friendRequests = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<User>> searchResults = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Integer> uploadProgress = new MutableLiveData<>(0);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<String> successMessage = new MutableLiveData<>();
    
    // Track statistics loading completion
    private boolean expensesLoaded = false;
    private boolean budgetsLoaded = false;

    public ProfileViewModel() {
        userRepository = UserRepository.getInstance();
        storageRepository = StorageRepository.getInstance();
        budgetRepository = BudgetRepository.getInstance();
        expenseRepository = ExpenseRepository.getInstance();
        auth = FirebaseAuth.getInstance();
    }

    // Getters for LiveData
    public LiveData<User> getCurrentUser() {
        return currentUser;
    }

    public LiveData<String> getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public LiveData<Integer> getTotalExpenses() {
        return totalExpenses;
    }

    public LiveData<Integer> getTotalBudgets() {
        return totalBudgets;
    }

    public LiveData<List<Friend>> getFriendsList() {
        return friendsList;
    }

    public LiveData<List<Friend>> getFriendRequests() {
        return friendRequests;
    }

    public LiveData<List<User>> getSearchResults() {
        return searchResults;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<Integer> getUploadProgress() {
        return uploadProgress;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<String> getSuccessMessage() {
        return successMessage;
    }

    /**
     * Load current user profile data
     */
    public void loadUserProfile() {
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) {
            errorMessage.setValue("User not authenticated");
            return;
        }

        isLoading.setValue(true);
        String userId = firebaseUser.getUid();

        userRepository.getUserById(userId, new UserRepository.UserCallback() {
            @Override
            public void onSuccess(User user) {
                currentUser.setValue(user);
                profilePictureUrl.setValue(user.getProfilePictureUrl());
                
                // Calculate actual statistics from collections instead of counter fields
                calculateActualStatistics(userId);
                
                // Load friends and requests
                loadFriendsList();
                loadFriendRequests();
            }

            @Override
            public void onError(String error) {
                errorMessage.setValue(error);
                isLoading.setValue(false);
            }
        });
    }

    /**
     * Calculate actual statistics by querying collections
     * @param userId the user ID
     */
    private void calculateActualStatistics(String userId) {
        // Reset completion flags
        expensesLoaded = false;
        budgetsLoaded = false;
        
        // Count expenses
        expenseRepository.getExpensesSorted(new ExpenseRepository.ExpenseCallback() {
            @Override
            public void onSuccess(java.util.List<com.example.sprintproject.model.Expense> expenses) {
                totalExpenses.setValue(expenses != null ? expenses.size() : 0);
                expensesLoaded = true;
                checkStatisticsComplete();
            }

            @Override
            public void onError(String error) {
                totalExpenses.setValue(0);
                expensesLoaded = true;
                checkStatisticsComplete();
            }
        });

        // Count budgets
        budgetRepository.getBudgetsSorted(new BudgetRepository.BudgetCallback() {
            @Override
            public void onSuccess(java.util.List<com.example.sprintproject.model.Budget> budgets) {
                totalBudgets.setValue(budgets != null ? budgets.size() : 0);
                budgetsLoaded = true;
                checkStatisticsComplete();
            }

            @Override
            public void onError(String error) {
                totalBudgets.setValue(0);
                budgetsLoaded = true;
                checkStatisticsComplete();
            }
        });
    }

    /**
     * Check if both statistics have been loaded and set loading to false
     */
    private void checkStatisticsComplete() {
        if (expensesLoaded && budgetsLoaded) {
            isLoading.setValue(false);
        }
    }

    /**
     * Upload profile picture
     */
    public void uploadProfilePicture(Uri imageUri) {
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) {
            errorMessage.setValue("User not authenticated");
            return;
        }

        isLoading.setValue(true);
        String userId = firebaseUser.getUid();

        storageRepository.uploadProfilePicture(imageUri, userId, 
            new StorageRepository.UploadCallback() {
                @Override
                public void onSuccess(String downloadUrl) {
                    // Update user profile with new picture URL
                    userRepository.updateProfilePicture(userId, downloadUrl,
                        new UserRepository.OperationCallback() {
                            @Override
                            public void onSuccess(String message) {
                                profilePictureUrl.setValue(downloadUrl);
                                successMessage.setValue("Profile picture updated");
                                isLoading.setValue(false);
                            }

                            @Override
                            public void onError(String error) {
                                errorMessage.setValue(error);
                                isLoading.setValue(false);
                            }
                        });
                }

                @Override
                public void onProgress(int progress) {
                    uploadProgress.setValue(progress);
                }

                @Override
                public void onError(String error) {
                    errorMessage.setValue(error);
                    isLoading.setValue(false);
                }
            });
    }

    /**
     * Load friends list
     */
    public void loadFriendsList() {
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) {
            return;
        }

        String userId = firebaseUser.getUid();
        userRepository.getFriendsList(userId, new UserRepository.FriendsCallback() {
            @Override
            public void onSuccess(List<Friend> friends) {
                friendsList.setValue(friends);
            }

            @Override
            public void onError(String error) {
                errorMessage.setValue(error);
            }
        });
    }

    /**
     * Load pending friend requests
     */
    public void loadFriendRequests() {
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) {
            return;
        }

        String userId = firebaseUser.getUid();
        userRepository.getPendingFriendRequests(userId, new UserRepository.FriendsCallback() {
            @Override
            public void onSuccess(List<Friend> requests) {
                friendRequests.setValue(requests);
            }

            @Override
            public void onError(String error) {
                errorMessage.setValue(error);
            }
        });
    }

    /**
     * Search users by email or username
     */
    public void searchUsers(String query) {
        if (query == null || query.trim().isEmpty()) {
            searchResults.setValue(new ArrayList<>());
            return;
        }

        isLoading.setValue(true);

        // Try email search first
        userRepository.searchUsersByEmail(query, new UserRepository.UsersCallback() {
            @Override
            public void onSuccess(List<User> users) {
                if (users.isEmpty()) {
                    // Try username search
                    userRepository.searchUsersByUsername(query, new UserRepository.UsersCallback() {
                        @Override
                        public void onSuccess(List<User> usernameUsers) {
                            searchResults.setValue(filterCurrentUser(usernameUsers));
                            isLoading.setValue(false);
                        }

                        @Override
                        public void onError(String error) {
                            errorMessage.setValue(error);
                            isLoading.setValue(false);
                        }
                    });
                } else {
                    searchResults.setValue(filterCurrentUser(users));
                    isLoading.setValue(false);
                }
            }

            @Override
            public void onError(String error) {
                errorMessage.setValue(error);
                isLoading.setValue(false);
            }
        });
    }

    /**
     * Filter out current user from search results
     */
    private List<User> filterCurrentUser(List<User> users) {
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) {
            return users;
        }

        String currentUserId = firebaseUser.getUid();
        List<User> filtered = new ArrayList<>();
        for (User user : users) {
            if (!currentUserId.equals(user.getUid())) {
                filtered.add(user);
            }
        }
        return filtered;
    }

    /**
     * Send friend request
     */
    public void sendFriendRequest(String friendId) {
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) {
            errorMessage.setValue("User not authenticated");
            return;
        }

        String userId = firebaseUser.getUid();
        isLoading.setValue(true);

        userRepository.sendFriendRequest(userId, friendId,
            new UserRepository.OperationCallback() {
                @Override
                public void onSuccess(String message) {
                    successMessage.setValue("Friend request sent");
                    isLoading.setValue(false);
                }

                @Override
                public void onError(String error) {
                    errorMessage.setValue(error);
                    isLoading.setValue(false);
                }
            });
    }

    /**
     * Accept friend request
     */
    public void acceptFriendRequest(String friendId) {
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) {
            errorMessage.setValue("User not authenticated");
            return;
        }

        String userId = firebaseUser.getUid();
        isLoading.setValue(true);

        userRepository.acceptFriendRequest(userId, friendId,
            new UserRepository.OperationCallback() {
                @Override
                public void onSuccess(String message) {
                    successMessage.setValue("Friend request accepted");
                    loadFriendsList();
                    loadFriendRequests();
                    isLoading.setValue(false);
                }

                @Override
                public void onError(String error) {
                    errorMessage.setValue(error);
                    isLoading.setValue(false);
                }
            });
    }

    /**
     * Decline friend request
     */
    public void declineFriendRequest(String friendId) {
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) {
            errorMessage.setValue("User not authenticated");
            return;
        }

        String userId = firebaseUser.getUid();
        isLoading.setValue(true);

        userRepository.declineFriendRequest(userId, friendId,
            new UserRepository.OperationCallback() {
                @Override
                public void onSuccess(String message) {
                    successMessage.setValue("Friend request declined");
                    loadFriendRequests();
                    isLoading.setValue(false);
                }

                @Override
                public void onError(String error) {
                    errorMessage.setValue(error);
                    isLoading.setValue(false);
                }
            });
    }

    /**
     * Remove friend
     */
    public void removeFriend(String friendId) {
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) {
            errorMessage.setValue("User not authenticated");
            return;
        }

        String userId = firebaseUser.getUid();
        isLoading.setValue(true);

        userRepository.removeFriend(userId, friendId,
            new UserRepository.OperationCallback() {
                @Override
                public void onSuccess(String message) {
                    successMessage.setValue("Friend removed");
                    loadFriendsList();
                    isLoading.setValue(false);
                }

                @Override
                public void onError(String error) {
                    errorMessage.setValue(error);
                    isLoading.setValue(false);
                }
            });
    }

    /**
     * Clear error message
     */
    public void clearError() {
        errorMessage.setValue(null);
    }

    /**
     * Clear success message
     */
    public void clearSuccess() {
        successMessage.setValue(null);
    }

    /**
     * Clear search results
     */
    public void clearSearchResults() {
        searchResults.setValue(new ArrayList<>());
    }
}
