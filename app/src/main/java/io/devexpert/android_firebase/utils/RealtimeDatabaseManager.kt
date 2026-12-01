package io.devexpert.android_firebase.utils

import android.util.Log
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class RealtimeDatabaseManager {
    private val database: FirebaseDatabase? by lazy {
        try {
            FirebaseDatabase.getInstance()
        } catch (e: Exception) {
            Log.e("RealtimeDBManager", "Error al obtener FirebaseDatabase", e)
            null
        }
    }

    private val contactsRef by lazy {
        database?.getReference("contacts")
    }

    fun listenToContacts(
        onContactsUpdated: (List<ContactItem>) -> Unit,
        onError: (Exception) -> Unit = {}
    ): ValueEventListener? {
        val ref = contactsRef ?: run {
            onError(Exception("Database reference null"))
            return null
        }

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<ContactItem>()
                for (child in snapshot.children) {
                    val id = child.key ?: continue
                    val name = child.child("name").getValue(String::class.java) ?: continue
                    val email = child.child("email").getValue(String::class.java) ?: ""
                    list.add(ContactItem(id = id, name = name, email = email))
                }
                onContactsUpdated(list)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("RealtimeDBManager", "Error escuchando contactos", error.toException())
                onError(error.toException())
            }
        }

        ref.addValueEventListener(listener)
        return listener
    }

    fun removeListener(listener: ValueEventListener?) {
        if (listener != null) {
            contactsRef?.removeEventListener(listener)
        }
    }

    fun addContact(name: String, email: String, onSuccess: () -> Unit = {}, onError: (Exception) -> Unit = {}) {
        val ref = contactsRef ?: return
        val newRef = ref.push()
        val contactMap = hashMapOf(
            "name" to name,
            "email" to email,
            "timestamp" to System.currentTimeMillis()
        )
        newRef.setValue(contactMap)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e ->
                Log.e("RealtimeDBManager", "Error agregando contacto", e)
                onError(e)
            }
    }

    fun deleteContact(contactId: String, onSuccess: () -> Unit = {}, onError: (Exception) -> Unit = {}) {
        val ref = contactsRef ?: return
        ref.child(contactId).removeValue()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e ->
                Log.e("RealtimeDBManager", "Error eliminando contacto", e)
                onError(e)
            }
    }
}
