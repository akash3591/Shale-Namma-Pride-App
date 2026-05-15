package com.example.shalenammapride

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.database.FirebaseDatabase

@Composable
fun FeedbackScreen() {

    val context = LocalContext.current
    val phone = context
        .getSharedPreferences("app", 0)
        .getString("phone", "") ?: ""

    val feedbackRef = FirebaseDatabase.getInstance().getReference("feedback")

    var text by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "💬 Parent Feedback",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Enter feedback") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {

                if (text.isBlank()) {
                    Toast.makeText(context, "Enter feedback", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                feedbackRef.child(phone)
                    .push()
                    .setValue(text)
                    .addOnSuccessListener {
                        Toast.makeText(context, "Feedback sent ✅", Toast.LENGTH_SHORT).show()
                        text = ""
                    }
                    .addOnFailureListener {
                        Toast.makeText(context, "Failed ❌", Toast.LENGTH_SHORT).show()
                    }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Submit")
        }
    }
}