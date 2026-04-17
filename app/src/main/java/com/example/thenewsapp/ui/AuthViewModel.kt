package com.example.thenewsapp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.thenewsapp.util.Resource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private var firebaseAuth: FirebaseAuth? = null
    
    val userLiveData: MutableLiveData<Resource<FirebaseUser>> = MutableLiveData()
    val loggedOutLiveData: MutableLiveData<Boolean> = MutableLiveData()

    init {
        try {
            firebaseAuth = FirebaseAuth.getInstance()
            firebaseAuth?.currentUser?.let {
                userLiveData.postValue(Resource.Success(it))
            }
        } catch (e: Exception) {
            // Firebase not initialized
        }
    }

    fun login(email: String, password: String) = viewModelScope.launch {
        val auth = firebaseAuth ?: run {
            userLiveData.postValue(Resource.Error("Firebase not initialized. Check google-services.json"))
            return@launch
        }
        userLiveData.postValue(Resource.Loading())
        try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            userLiveData.postValue(Resource.Success(result.user!!))
        } catch (e: Exception) {
            userLiveData.postValue(Resource.Error(e.message ?: "Login Failed"))
        }
    }

    fun register(email: String, password: String, name: String) = viewModelScope.launch {
        val auth = firebaseAuth ?: run {
            userLiveData.postValue(Resource.Error("Firebase not initialized. Check google-services.json"))
            return@launch
        }
        userLiveData.postValue(Resource.Loading())
        try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user!!
            
            // 1. Update Firebase Auth Profile
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(name)
                .build()
            user.updateProfile(profileUpdates).await()

            // 2. Save user data to Firestore as requested
            val userMap = mapOf(
                "name" to name,
                "email" to email,
                "uid" to user.uid
            )
            FirebaseFirestore.getInstance().collection("users").document(user.uid).set(userMap).await()
            
            userLiveData.postValue(Resource.Success(user))
        } catch (e: Exception) {
            userLiveData.postValue(Resource.Error(e.message ?: "Registration Failed"))
        }
    }

    fun logout() {
        firebaseAuth?.signOut()
        loggedOutLiveData.postValue(true)
        userLiveData.postValue(Resource.Error("Logged Out"))
    }
}
