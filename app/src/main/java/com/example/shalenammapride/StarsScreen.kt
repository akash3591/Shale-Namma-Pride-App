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

@Composable
fun StarsScreen() {

    val context = LocalContext.current
    val phone = context
        .getSharedPreferences("app", 0)
        .getString("phone", "") ?: ""

    val starsRef = FirebaseDatabase.getInstance()
        .getReference("stars")
        .child(phone)

    var stars by remember { mutableStateOf(listOf<String>()) }

    // ✅ REALTIME LISTENER (better than get())
    DisposableEffect(Unit) {

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                val temp = mutableListOf<String>()

                for (child in snapshot.children) {
                    val value = child.value?.toString()
                    if (!value.isNullOrEmpty()) {
                        temp.add(value)
                    }
                }

                stars = temp
            }

            override fun onCancelled(error: DatabaseError) {}
        }

        starsRef.addValueEventListener(listener)

        onDispose {
            starsRef.removeEventListener(listener)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "⭐ My Achievements",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (stars.isEmpty()) {
            Text("No achievements yet")
        } else {

            LazyColumn {
                items(stars) { star ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Text(
                            text = star,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}