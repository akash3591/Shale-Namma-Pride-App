package com.example.shalenammapride.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.shalenammapride.MainActivity
import com.google.firebase.database.*

class LoginActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            LoginScreen()
        }
    }

    @Composable
    fun LoginScreen() {

        val context = this@LoginActivity

        var phone by remember { mutableStateOf(TextFieldValue("")) }
        var name by remember { mutableStateOf(TextFieldValue("")) }
        var isParent by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {

            Text("Login", style = MaterialTheme.typography.headlineMedium)

            Spacer(modifier = Modifier.height(20.dp))

            TextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Your Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(15.dp))

            TextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number (+91...)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(15.dp))

            // ✅ Parent Toggle UI
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Login as Parent")
                Switch(
                    checked = isParent,
                    onCheckedChange = { isParent = it }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {

                    val phoneText = phone.text.trim()
                    val nameText = name.text.trim()

                    if (phoneText.isEmpty() || nameText.isEmpty()) {
                        Toast.makeText(context, "Enter all details", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    val database = FirebaseDatabase.getInstance(
                        "https://shalenammapride-6ec53-default-rtdb.firebaseio.com/"
                    )

                    val userRef = database.getReference("users").child(phoneText)

                    userRef.get().addOnSuccessListener { snapshot ->

                        val isBlocked =
                            snapshot.child("blocked").getValue(Boolean::class.java) ?: false

                        if (isBlocked) {
                            Toast.makeText(context, "You are blocked", Toast.LENGTH_SHORT).show()
                            return@addOnSuccessListener
                        }

                        val isNewUser = !snapshot.exists()

                        // ✅ SAFE UPDATE
                        userRef.child("phone").setValue(phoneText)
                        userRef.child("name").setValue(nameText)

                        // 🔥 COUNT NEW USER ONLY
                        if (isNewUser) {

                            val statsRef = database.getReference("stats")

                            statsRef.child("users")
                                .runTransaction(object : Transaction.Handler {

                                    override fun doTransaction(currentData: MutableData): Transaction.Result {
                                        val value = currentData.getValue(Int::class.java) ?: 0
                                        currentData.value = value + 1
                                        return Transaction.success(currentData)
                                    }

                                    override fun onComplete(
                                        error: DatabaseError?,
                                        committed: Boolean,
                                        snapshot: DataSnapshot?
                                    ) {}
                                })
                        }

                        // 🔥 SAVE LOCAL (INCLUDING ROLE)
                        val prefs = getSharedPreferences("app", MODE_PRIVATE)
                        prefs.edit().putString("phone", phoneText).apply()
                        prefs.edit().putString("name", nameText).apply()
                        prefs.edit().putBoolean("isParent", isParent).apply()
                        prefs.edit().putBoolean("loggedIn", true).apply()

                        Toast.makeText(context, "Login Success", Toast.LENGTH_SHORT).show()

                        startActivity(Intent(context, MainActivity::class.java))
                        finish()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Login")
            }
        }
    }
}