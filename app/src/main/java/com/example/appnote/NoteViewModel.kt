package com.example.appnote

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.UUID

class NoteViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    var notes = mutableStateOf<List<Note>>(emptyList())
    var isAdmin = mutableStateOf(false)

    fun checkUserRole() {
        auth.currentUser?.let { user ->
            // Thay bằng email bạn dùng làm Admin
            isAdmin.value = user.email == "admin@gmail.com"
            getNotes()
        }
    }

    fun getNotes() {
        db.collection("Notes").addSnapshotListener { snapshot, _ ->
            snapshot?.let {
                notes.value = it.documents.mapNotNull { doc -> doc.toObject(Note::class.java) }
            }
        }
    }

    private fun uploadImageToCloudinary(context: Context, imageUri: Uri, onResult: (String?) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val bytes = context.contentResolver.openInputStream(imageUri)?.readBytes()
                bytes?.let {
                    val client = OkHttpClient()
                    val requestBody = MultipartBody.Builder()
                        .setType(MultipartBody.FORM)
                        .addFormDataPart("file", "upload.jpg", it.toRequestBody("image/jpeg".toMediaTypeOrNull()))
                        .addFormDataPart("upload_preset", "ml_default") // Upload Preset của bạn
                        .build()

                    val request = Request.Builder()
                        .url("https://api.cloudinary.com/v1_1/dfqrbtq3o/image/upload") // Cloud Name của bạn
                        .post(requestBody)
                        .build()

                    val response = client.newCall(request).execute()
                    val responseBody = response.body?.string()
                    if (response.isSuccessful && responseBody != null) {
                        val secureUrl = JSONObject(responseBody).getString("secure_url")
                        withContext(Dispatchers.Main) { onResult(secureUrl) }
                    } else { withContext(Dispatchers.Main) { onResult(null) } }
                }
            } catch (e: Exception) { withContext(Dispatchers.Main) { onResult(null) } }
        }
    }

    fun saveNote(context: Context, existingId: String?, title: String, decription: String, newImageUri: Uri?, oldImageUrl: String, onComplete: () -> Unit) {
        val noteId = existingId ?: UUID.randomUUID().toString()
        if (newImageUri != null) {
            uploadImageToCloudinary(context, newImageUri) { url ->
                val note = Note(noteId, title, decription, url ?: oldImageUrl)
                db.collection("Notes").document(noteId).set(note).addOnSuccessListener { onComplete() }
            }
        } else {
            val note = Note(noteId, title, decription, oldImageUrl)
            db.collection("Notes").document(noteId).set(note).addOnSuccessListener { onComplete() }
        }
    }

    fun deleteNote(noteId: String, onComplete: () -> Unit) {
        db.collection("Notes").document(noteId).delete().addOnSuccessListener { onComplete() }
    }
}