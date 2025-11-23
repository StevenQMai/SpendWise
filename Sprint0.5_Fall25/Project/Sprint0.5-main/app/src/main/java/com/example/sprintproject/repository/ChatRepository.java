package com.example.sprintproject.repository;

import android.util.Log;

import com.example.sprintproject.model.ChatConversation;
import com.example.sprintproject.model.ChatMessage;
import com.example.sprintproject.model.ConversationReference;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Singleton repository for managing Chat data access
 * Handles all Firestore operations for conversations and messages
 */
public class ChatRepository {
    private static final String TAG = "ChatRepository";
    private static final String ERROR_USER_NOT_AUTHENTICATED = "User not authenticated";
    private static final String COLLECTION_USERS = "users";
    private static final String COLLECTION_CONVERSATIONS = "conversations";
    private static final String COLLECTION_MESSAGES = "messages";
    private static final String COLLECTION_REFERENCES = "conversation_references";

    private static ChatRepository instance;
    private final FirebaseFirestore db;
    private final FirebaseAuth auth;

    // Private constructor to prevent direct instantiation
    private ChatRepository() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }

    /**
     * Get the singleton instance of ChatRepository
     * @return The singleton instance
     */
    public static synchronized ChatRepository getInstance() {
        if (instance == null) {
            instance = new ChatRepository();
        }
        return instance;
    }

    /**
     * Save a new conversation or update existing one
     * @param conversation The conversation to save
     * @param callback Callback for result
     */
    public void saveConversation(ChatConversation conversation, OperationCallback callback) {
        if (auth.getCurrentUser() == null) {
            if (callback != null) {
                callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            }
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        // Generate ID if new conversation
        if (conversation.getConversationId() == null
                || conversation.getConversationId().isEmpty()) {
            String conversationId = db.collection(COLLECTION_USERS)
                    .document(userId)
                    .collection(COLLECTION_CONVERSATIONS)
                    .document()
                    .getId();
            conversation.setConversationId(conversationId);
            conversation.setUserId(userId);
        }

        db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_CONVERSATIONS)
                .document(conversation.getConversationId())
                .set(conversation)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Conversation saved successfully");
                    if (callback != null) {
                        callback.onSuccess("Conversation saved");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error saving conversation: " + e.getMessage());
                    if (callback != null) {
                        callback.onError("Error saving conversation: " + e.getMessage());
                    }
                });
    }

    /**
     * Save a chat message to a conversation
     * @param message The message to save
     * @param callback Callback for result
     */
    public void saveMessage(ChatMessage message, OperationCallback callback) {
        if (auth.getCurrentUser() == null) {
            if (callback != null) {
                callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            }
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        // Generate message ID if not set
        if (message.getMessageId() == null || message.getMessageId().isEmpty()) {
            String messageId = db.collection(COLLECTION_USERS)
                    .document(userId)
                    .collection(COLLECTION_CONVERSATIONS)
                    .document(message.getConversationId())
                    .collection(COLLECTION_MESSAGES)
                    .document()
                    .getId();
            message.setMessageId(messageId);
        }

        db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_CONVERSATIONS)
                .document(message.getConversationId())
                .collection(COLLECTION_MESSAGES)
                .document(message.getMessageId())
                .set(message)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Message saved successfully");
                    if (callback != null) {
                        callback.onSuccess("Message saved");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error saving message: " + e.getMessage());
                    if (callback != null) {
                        callback.onError("Error saving message: " + e.getMessage());
                    }
                });
    }

    /**
     * Update conversation summary
     * @param conversationId The conversation ID
     * @param summary The new summary text
     * @param callback Callback for result
     */
    public void updateConversationSummary(String conversationId, String summary, 
                                         OperationCallback callback) {
        if (auth.getCurrentUser() == null) {
            if (callback != null) {
                callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            }
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_CONVERSATIONS)
                .document(conversationId)
                .update("summary", summary, "lastUpdatedAt",
                        System.currentTimeMillis())
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Summary updated successfully");
                    if (callback != null) {
                        callback.onSuccess("Summary updated");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating summary: " + e.getMessage());
                    if (callback != null) {
                        callback.onError("Error updating summary: " + e.getMessage());
                    }
                });
    }

    /**
     * Get all conversations for current user, sorted by last updated
     * @param callback Callback for result
     */
    public void getConversationHistory(ConversationCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_CONVERSATIONS)
                .orderBy("lastUpdatedAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<ChatConversation> conversations = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        try {
                            ChatConversation conversation = doc.toObject(ChatConversation.class);
                            if (conversation != null) {
                                conversations.add(conversation);
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Error parsing conversation: "
                                    + e.getMessage());
                        }
                    }
                    callback.onSuccess(conversations);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching conversations: "
                            + e.getMessage());
                    callback.onError("Error fetching conversations: "
                            + e.getMessage());
                });
    }

    /**
     * Get all messages for a specific conversation
     * @param conversationId The conversation ID
     * @param callback Callback for result
     */
    public void getMessagesForConversation(String conversationId, MessageCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_CONVERSATIONS)
                .document(conversationId)
                .collection(COLLECTION_MESSAGES)
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<ChatMessage> messages = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        try {
                            ChatMessage message = doc.toObject(ChatMessage.class);
                            if (message != null) {
                                messages.add(message);
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Error parsing message: " + e.getMessage());
                        }
                    }
                    callback.onSuccess(messages);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching messages: " + e.getMessage());
                    callback.onError("Error fetching messages: " + e.getMessage());
                });
    }

    /**
     * Get a specific conversation by ID
     * @param conversationId The conversation ID
     * @param callback Callback for result
     */
    public void getConversationById(String conversationId, SingleConversationCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_CONVERSATIONS)
                .document(conversationId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        ChatConversation conversation =
                                documentSnapshot.toObject(ChatConversation.class);
                        callback.onSuccess(conversation);
                    } else {
                        callback.onError("Conversation not found");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching conversation: "
                            + e.getMessage());
                    callback.onError("Error fetching conversation: "
                            + e.getMessage());
                });
    }

    /**
     * Save a conversation reference
     * @param reference The reference to save
     * @param callback Callback for result
     */
    public void saveConversationReference(ConversationReference reference, 
                                         OperationCallback callback) {
        if (auth.getCurrentUser() == null) {
            if (callback != null) {
                callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            }
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        // Generate reference ID if not set
        if (reference.getReferenceId() == null || reference.getReferenceId().isEmpty()) {
            String referenceId = db.collection(COLLECTION_USERS)
                    .document(userId)
                    .collection(COLLECTION_REFERENCES)
                    .document()
                    .getId();
            reference.setReferenceId(referenceId);
        }

        db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_REFERENCES)
                .document(reference.getReferenceId())
                .set(reference)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Reference saved successfully");
                    if (callback != null) {
                        callback.onSuccess("Reference saved");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error saving reference: " + e.getMessage());
                    if (callback != null) {
                        callback.onError("Error saving reference: " + e.getMessage());
                    }
                });
    }

    /**
     * Delete a conversation and all its messages
     * @param conversationId The conversation ID to delete
     * @param callback Callback for result
     */
    public void deleteConversation(String conversationId, OperationCallback callback) {
        if (auth.getCurrentUser() == null) {
            if (callback != null) {
                callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            }
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        // First delete all messages
        db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_CONVERSATIONS)
                .document(conversationId)
                .collection(COLLECTION_MESSAGES)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        doc.getReference().delete();
                    }

                    // Then delete the conversation
                    db.collection(COLLECTION_USERS)
                            .document(userId)
                            .collection(COLLECTION_CONVERSATIONS)
                            .document(conversationId)
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                Log.d(TAG, "Conversation deleted successfully");
                                if (callback != null) {
                                    callback.onSuccess("Conversation deleted");
                                }
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "Error deleting conversation: "
                                        + e.getMessage());
                                if (callback != null) {
                                    callback.onError("Error deleting conversation: "
                                            + e.getMessage());
                                }
                            });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error deleting messages: "
                            + e.getMessage());
                    if (callback != null) {
                        callback.onError("Error deleting messages: "
                                + e.getMessage());
                    }
                });
    }

    // Callback interfaces
    public interface OperationCallback {
        /**
         * Called on success
         * @param message Success message
         */
        void onSuccess(String message);
        /**
         * Called on error
         * @param error Error message
         */
        void onError(String error);
    }

    public interface ConversationCallback {
        /**
         * Called on success
         * @param conversations List of conversations
         */
        void onSuccess(List<ChatConversation> conversations);
        /**
         * Called on error
         * @param error Error message
         */
        void onError(String error);
    }

    public interface MessageCallback {
        /**
         * Called on success
         * @param messages List of messages
         */
        void onSuccess(List<ChatMessage> messages);
        /**
         * Called on error
         * @param error Error message
         */
        void onError(String error);
    }

    public interface SingleConversationCallback {
        /**
         * Called on success
         * @param conversation The conversation
         */
        void onSuccess(ChatConversation conversation);
        /**
         * Called on error
         * @param error Error message
         */
        void onError(String error);
    }
}
