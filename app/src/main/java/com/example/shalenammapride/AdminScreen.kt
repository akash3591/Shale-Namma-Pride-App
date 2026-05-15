package com.example.shalenammapride

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.google.firebase.database.*

data class User(
    val phone: String = "",
    val name: String = "",
    val visits: Int = 0,
    val studentClass: String = "",
    val section: String = "",
    val parentPhone: String = "",
    val blocked: Boolean = false
)

@Composable
fun AdminScreen(navController: NavController) {

    val context = LocalContext.current
    val db = FirebaseDatabase.getInstance()

    val usersRef = db.getReference("users")
    val blockedRef = db.getReference("blockedUsers")
    val warningsRef = db.getReference("warnings")
    val notifyRef = db.getReference("notifications")
    val starsRef = db.getReference("stars") // ✅ moved here

    var usersList by remember { mutableStateOf(listOf<User>()) }

    // 🔥 REALTIME USERS
    DisposableEffect(Unit) {

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                val temp = mutableListOf<User>()

                for (child in snapshot.children) {

                    val phone = child.key ?: ""
                    val name = child.child("name").value?.toString() ?: ""
                    val visits = child.child("visits").getValue(Int::class.java) ?: 0

                    val studentClass = child.child("class").value?.toString() ?: ""
                    val section = child.child("section").value?.toString() ?: ""
                    val parentPhone = child.child("parentPhone").value?.toString() ?: ""

                    temp.add(
                        User(
                            phone = phone,
                            name = name,
                            visits = visits,
                            studentClass = studentClass,
                            section = section,
                            parentPhone = parentPhone
                        )
                    )
                }

                usersList = temp
            }

            override fun onCancelled(error: DatabaseError) {}
        }

        usersRef.addValueEventListener(listener)

        onDispose {
            usersRef.removeEventListener(listener)
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {

        Text("👨‍💼 Admin Panel", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn {

            items(usersList) { user ->

                var message by remember { mutableStateOf("") }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable {
                            navController.navigate("user_detail/${user.phone}")
                        }
                ) {

                    Column(modifier = Modifier.padding(16.dp)) {

                        Text("👤 ${user.name}")
                        Text("📱 ${user.phone}")
                        Text("👁 Visits: ${user.visits}")
                        Text("🏫 Class: ${user.studentClass}")
                        Text("📘 Section: ${user.section}")
                        Text("👨‍👩‍👧 Parent: ${user.parentPhone}")

                        Spacer(modifier = Modifier.height(10.dp))

                        Row {

                            // ❌ DELETE
                            Button(
                                onClick = {
                                    usersRef.child(user.phone).removeValue()
                                    Toast.makeText(context, "User Deleted", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Text("Delete")
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // 🚫 BLOCK
                            Button(
                                onClick = {
                                    blockedRef.child(user.phone).setValue(true)
                                    Toast.makeText(context, "User Blocked", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Text("Block")
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // ⚠️ WARN
                            Button(
                                onClick = {
                                    warningsRef.child(user.phone)
                                        .push()
                                        .setValue("⚠️ Follow app rules")

                                    Toast.makeText(context, "Warning Sent", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Text("Warn")
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // ⭐ ADD STAR BUTTON (CORRECT WAY)
                        Button(
                            onClick = {
                                starsRef.child(user.phone)
                                    .push()
                                    .setValue("🌟 Good Discipline")

                                Toast.makeText(context, "Star Added ⭐", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Give Star ⭐")
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // 📩 SEND MESSAGE
                        OutlinedTextField(
                            value = message,
                            onValueChange = { message = it },
                            label = { Text("Send message") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Button(
                            onClick = {
                                if (message.isNotEmpty()) {

                                    notifyRef.child(user.phone)
                                        .push()
                                        .setValue(message)

                                    Toast.makeText(context, "Message Sent", Toast.LENGTH_SHORT).show()

                                    message = ""
                               }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Send Notification")
                        }
                    }
                }
            }
        }
    }
}