package io.devexpert.android_firebase.utils

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import io.devexpert.android_firebase.ui.screens.login.NoteItem

class FirestoreManager {
    private val db = FirebaseFirestore.getInstance()
    private val notesCollection = db.collection("notes")
    private val contactsCollection = db.collection("contacts")

    fun listenToNotes(
        onNotesUpdated: (List<NoteItem>) -> Unit,
        onError: (Exception) -> Unit = {}
    ): ListenerRegistration {
        return notesCollection
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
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
    }

    fun addNote(title: String, description: String, onSuccess: () -> Unit = {}, onError: (Exception) -> Unit = {}) {
        val noteData = hashMapOf(
            "title" to title,
            "description" to description,
            "timestamp" to System.currentTimeMillis()
        )
        notesCollection.add(noteData)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onError(e) }
    }

    fun deleteNote(noteId: String, onSuccess: () -> Unit = {}, onError: (Exception) -> Unit = {}) {
        notesCollection.document(noteId).delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onError(e) }
    }

    fun listenToContacts(
        onContactsUpdated: (List<ContactItem>) -> Unit,
        onError: (Exception) -> Unit = {}
    ): ListenerRegistration {
        return contactsCollection
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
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
    }

    fun addContact(name: String, email: String, onSuccess: () -> Unit = {}, onError: (Exception) -> Unit = {}) {
        val contactData = hashMapOf(
            "name" to name,
            "email" to email,
            "timestamp" to System.currentTimeMillis()
        )
        contactsCollection.add(contactData)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onError(e) }
    }

    fun deleteContact(contactId: String, onSuccess: () -> Unit = {}, onError: (Exception) -> Unit = {}) {
        contactsCollection.document(contactId).delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onError(e) }
    }
}

data class ContactItem(
    val id: String,
    val name: String,
    val email: String
)
