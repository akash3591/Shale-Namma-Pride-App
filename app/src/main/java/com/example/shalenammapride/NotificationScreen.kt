package com.example.shalenammapride

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.database.*

data class NotificationItem(
    val message: String = "",
    val time: Long = 0L
)

@Composable
fun NotificationScreen() {

    val context = LocalContext.current
    val prefs = context.getSharedPreferences("app", 0)
    val phone = prefs.getString("phone", "") ?: ""

    val db = FirebaseDatabase.getInstance()
    val notifyRef = db.getReference("notifications").child(phone)

    var notifications by remember { mutableStateOf(listOf<NotificationItem>()) }

    // 🔥 REALTIME LISTENER
    DisposableEffect(Unit) {

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                val temp = mutableListOf<NotificationItem>()

                for (child in snapshot.children) {

                    val msg = child.getValue(String::class.java) ?: continue
                    val time = child.key?.toLongOrNull() ?: System.currentTimeMillis()

                    temp.add(
                        NotificationItem(
                            message = msg,
                            time = time
                        )
                    )
                }

                // 🔽 latest first
                notifications = temp.sortedByDescending { it.time }
            }

            override fun onCancelled(error: DatabaseError) {}
        }

        notifyRef.addValueEventListener(listener)

        onDispose {
            notifyRef.removeEventListener(listener)
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {

        Text(
            "🔔 Notifications",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(16.dp))

        if (notifications.isEmpty()) {

            Text("No notifications yet")

        } else {

            LazyColumn {

                items(notifications) { item ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {

                        Column(Modifier.padding(16.dp)) {

                            Text(item.message)

                            Spacer(Modifier.height(6.dp))

                            Text(
                                text = formatTime(item.time),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

// 🕒 TIME FORMAT
fun formatTime(time: Long): String {

    return try {
        val sdf = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a")
        sdf.format(java.util.Date(time))
    } catch (e: Exception) {
        ""
    }
}