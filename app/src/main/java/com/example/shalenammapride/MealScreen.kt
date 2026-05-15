package com.example.shalenammapride

import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MealScreen() {

    val context = LocalContext.current
    val prefs = context.getSharedPreferences("app", 0)

    val phone = prefs.getString("phone", "") ?: ""
    val isParent = prefs.getBoolean("isParent", false)

    val db = FirebaseDatabase.getInstance()
    val mealsRef = db.getReference("meals")

    var menu by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var isUploading by remember { mutableStateOf(false) }

    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    // 📸 Image Picker
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    // 🔥 Safe Base64 convert
    fun uriToBase64(uri: Uri): String {
        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                val bytes = input.readBytes()
                Base64.encodeToString(bytes, Base64.DEFAULT)
            } ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    // ❌ BLOCK PARENTS (UI LEVEL)
    if (isParent) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Text("🚫 Parents cannot upload meals")
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text("🍱 Upload Today's Meal", style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = menu,
            onValueChange = { menu = it },
            label = { Text("Today's Menu") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = { launcher.launch("image/*") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Select Meal Photo")
        }

        Spacer(Modifier.height(12.dp))

        imageUri?.let {
            Image(
                painter = rememberAsyncImagePainter(it),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {

                if (menu.isBlank() || imageUri == null) {
                    Toast.makeText(context, "Fill all fields", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                mealsRef.child(today).get().addOnSuccessListener { snapshot ->

                    if (snapshot.exists()) {
                        Toast.makeText(context, "Meal already uploaded today", Toast.LENGTH_SHORT).show()
                        return@addOnSuccessListener
                    }

                    isUploading = true

                    val base64Image = uriToBase64(imageUri!!)

                    val data = mapOf(
                        "menu" to menu,
                        "imageBase64" to base64Image,
                        "timestamp" to System.currentTimeMillis()
                    )

                    mealsRef.child(today)
                        .setValue(data)
                        .addOnSuccessListener {
                            Toast.makeText(context, "Meal Uploaded ✅", Toast.LENGTH_SHORT).show()
                            menu = ""
                            imageUri = null
                            isUploading = false
                        }
                        .addOnFailureListener {
                            isUploading = false
                            Toast.makeText(context, "Upload Failed ❌", Toast.LENGTH_SHORT).show()
                        }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isUploading
        ) {
            Text(if (isUploading) "Uploading..." else "Upload Meal")
        }
    }
}