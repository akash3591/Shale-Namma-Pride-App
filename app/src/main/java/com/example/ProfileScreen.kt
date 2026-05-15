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
fun ProfileScreen() {

    val context = LocalContext.current
    val prefs = context.getSharedPreferences("app", 0)

    val phone = prefs.getString("phone", "") ?: ""
    val isParent = prefs.getBoolean("isParent", false)

    val db = FirebaseDatabase.getInstance()
    val userRef = db.getReference("users").child(phone)

    var name by remember { mutableStateOf("") }
    var studentClass by remember { mutableStateOf("") }
    var section by remember { mutableStateOf("") }
    var parentPhone by remember { mutableStateOf("") }

    var isEditing by remember { mutableStateOf(false) }

    // 🔥 LOAD DATA
    LaunchedEffect(Unit) {
        userRef.get().addOnSuccessListener {
            name = it.child("name").value?.toString() ?: ""
            studentClass = it.child("class").value?.toString() ?: ""
            section = it.child("section").value?.toString() ?: ""
            parentPhone = it.child("parentPhone").value?.toString() ?: ""
        }
    }

    Column(Modifier.padding(16.dp)) {

        Text("👤 Profile", style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { if (!isParent && isEditing) name = it },
            label = { Text("Student Name") },
            modifier = Modifier.fillMaxWidth(),
            enabled = isEditing && !isParent
        )

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = studentClass,
            onValueChange = { if (!isParent && isEditing) studentClass = it },
            label = { Text("Class") },
            modifier = Modifier.fillMaxWidth(),
            enabled = isEditing && !isParent
        )

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = section,
            onValueChange = { if (!isParent && isEditing) section = it },
            label = { Text("Section") },
            modifier = Modifier.fillMaxWidth(),
            enabled = isEditing && !isParent
        )

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = parentPhone,
            onValueChange = { if (!isParent && isEditing) parentPhone = it },
            label = { Text("Parent Contact") },
            modifier = Modifier.fillMaxWidth(),
            enabled = isEditing && !isParent
        )

        Spacer(Modifier.height(20.dp))

        // ❌ Parents cannot edit → hide button
        if (!isParent) {

            Button(
                onClick = {

                    if (isEditing) {
                        val data = mapOf(
                            "name" to name,
                            "class" to studentClass,
                            "section" to section,
                            "parentPhone" to parentPhone
                        )

                        userRef.updateChildren(data)

                        Toast.makeText(context, "Saved", Toast.LENGTH_SHORT).show()
                    }

                    isEditing = !isEditing
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isEditing) "Save" else "Edit")
            }
        }
    }
}