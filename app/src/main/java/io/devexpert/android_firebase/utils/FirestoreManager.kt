package io.devexpert.android_firebase.utils

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import io.devexpert.android_firebase.ui.screens.login.NoteItem

class FirestoreManager {
    private val db: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error initializing Firestore", e)
            null
        }
    }

    fun listenToNotes(
        onNotesUpdated: (List<NoteItem>) -> Unit,
        onError: (Exception) -> Unit = {}
    ): ListenerRegistration? {
        val database = db ?: run {
            onError(Exception("Firestore not initialized"))
            return null
        }
        return try {
            database.collection("notes")
                .addSnapshotListener { snapshot, e ->
                    if (e != null) {
                        Log.e("FirestoreManager", "Error in notes listener", e)
                        onError(e)
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        val list = snapshot.documents.mapNotNull { doc ->
                            val title = doc.getString("title") ?: return@mapNotNull null
                            val description = doc.getString("description") ?: ""
                            NoteItem(id = doc.id, title = title, description = description)
                        }
                        onNotesUpdated(list)
                    }
                }
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Exception setting notes listener", e)
            onError(e)
            null
        }
    }

    fun addNote(title: String, description: String, onSuccess: () -> Unit = {}, onError: (Exception) -> Unit = {}) {
        val database = db ?: run {
            onError(Exception("Firestore not initialized"))
            return
        }
        val noteData = hashMapOf(
            "title" to title,
            "description" to description,
            "timestamp" to System.currentTimeMillis()
        )
        database.collection("notes").add(noteData)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e ->
                Log.e("FirestoreManager", "Error adding note", e)
                onError(e)
            }
    }

    fun deleteNote(noteId: String, onSuccess: () -> Unit = {}, onError: (Exception) -> Unit = {}) {
        val database = db ?: return
        database.collection("notes").document(noteId).delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e ->
                Log.e("FirestoreManager", "Error deleting note", e)
                onError(e)
            }
    }

    fun listenToContacts(
        onContactsUpdated: (List<ContactItem>) -> Unit,
        onError: (Exception) -> Unit = {}
    ): ListenerRegistration? {
        val database = db ?: run {
            onError(Exception("Firestore not initialized"))
            return null
        }
        return try {
            database.collection("contacts")
                .addSnapshotListener { snapshot, e ->
                    if (e != null) {
                        Log.e("FirestoreManager", "Error in contacts listener", e)
                        onError(e)
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        val list = snapshot.documents.mapNotNull { doc ->
                            val name = doc.getString("name") ?: return@mapNotNull null
                            val email = doc.getString("email") ?: ""
                            ContactItem(id = doc.id, name = name, email = email)
                        }
                        onContactsUpdated(list)
                    }
                }
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Exception setting contacts listener", e)
            onError(e)
            null
        }
    }

    fun addContact(name: String, email: String, onSuccess: () -> Unit = {}, onError: (Exception) -> Unit = {}) {
        val database = db ?: run {
            onError(Exception("Firestore not initialized"))
            return
        }
        val contactData = hashMapOf(
            "name" to name,
            "email" to email,
            "timestamp" to System.currentTimeMillis()
        )
        database.collection("contacts").add(contactData)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e ->
                Log.e("FirestoreManager", "Error adding contact", e)
                onError(e)
            }
    }

    fun deleteContact(contactId: String, onSuccess: () -> Unit = {}, onError: (Exception) -> Unit = {}) {
        val database = db ?: return
        database.collection("contacts").document(contactId).delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e ->
                Log.e("FirestoreManager", "Error deleting contact", e)
                onError(e)
            }
    }
}

data class ContactItem(
    val id: String,
    val name: String,
    val email: String
)
