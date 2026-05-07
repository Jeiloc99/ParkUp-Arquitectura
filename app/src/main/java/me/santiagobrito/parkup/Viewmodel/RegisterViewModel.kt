package me.santiagobrito.parkup.Viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegisterViewModel : ViewModel() {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: State<String?> = _errorMessage

    fun register(email: String, pass: String, name: String, onSuccess: () -> Unit) {
        if (email.isEmpty() || pass.isEmpty() || name.isEmpty()) {
            _errorMessage.value = "Todos los campos son obligatorios"
            return
        }

        _isLoading.value = true
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid
                    val user = hashMapOf("name" to name, "email" to email)

                    userId?.let {
                        db.collection("users").document(it).set(user)
                            .addOnSuccessListener {
                                _isLoading.value = false
                                onSuccess()
                            }
                    }
                } else {
                    _isLoading.value = false
                    _errorMessage.value = task.exception?.message
                }
            }
    }
}

