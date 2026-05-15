package com.example.shalenammapride

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ViewMealScreen() {

    val context = LocalContext.current

    val db = FirebaseDatabase.getInstance()
    val mealRef = db.getReference("meals") // ✅ FIXED (removed phone)

    var menu by remember { mutableStateOf("") }
    var imageBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }

    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    // ✅ REALTIME LISTENER (FIXED)
    LaunchedEffect(Unit) {

        mealRef.child(today).addValueEventListener(object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                if (snapshot.exists()) {

                    menu = snapshot.child("menu").value?.toString() ?: ""

                    val base64 = snapshot.child("imageBase64").value?.toString()

                    if (!base64.isNullOrEmpty()) {
                        try {
                            val bytes = Base64.decode(base64, Base64.DEFAULT)
                            imageBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        } catch (e: Exception) {
                            imageBitmap = null
                        }
                    }

                } else {
                    menu = "No meal uploaded today"
                    imageBitmap = null
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    // UI
    Column(Modifier.padding(16.dp)) {

        Text("🍽 Today's Meal", style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(20.dp))

        Text(menu)

        Spacer(Modifier.height(20.dp))

        if (imageBitmap != null) {

            Image(
                bitmap = imageBitmap!!.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            )

        } else {
            Text("No image available")
        }
    }
}