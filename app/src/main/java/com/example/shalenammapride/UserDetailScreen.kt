package com.example.shalenammapride

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.google.firebase.database.*

@Composable
fun UserDetailScreen(phone: String) {

    val db = FirebaseDatabase.getInstance()

    val userRef = db.getReference("users").child(phone)
    val analyticsRef = db.getReference("analytics").child(phone)

    var name by remember { mutableStateOf("User") }
    var visits by remember { mutableStateOf("0") }
    var chartData by remember { mutableStateOf(listOf<Float>()) }

    DisposableEffect(phone) {

        // ✅ USER DATA
        val userListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                name = snapshot.child("name").value?.toString() ?: "User"
                visits = snapshot.child("visits").value?.toString() ?: "0"
            }

            override fun onCancelled(error: DatabaseError) {}
        }

        // ✅ ANALYTICS DATA (FIXED)
        val analyticsListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                val temp = mutableListOf<Pair<Long, Float>>()

                for (child in snapshot.children) {

                    val time = child.key?.toLongOrNull() ?: continue
                    val value = child.getValue(Float::class.java) ?: 0f

                    temp.add(time to value)
                }

                val sorted = temp.sortedBy { it.first }

                val data = sorted.map { it.second }.takeLast(10)

                // ✅ MAIN FIX (fallback if empty)
                chartData = if (data.isEmpty()) {
                    listOf(visits.toFloat())   // show at least 1 point
                } else {
                    data
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        }

        val query = analyticsRef
            .orderByKey()
            .limitToLast(10)

        userRef.addValueEventListener(userListener)
        query.addValueEventListener(analyticsListener)

        onDispose {
            userRef.removeEventListener(userListener)
            query.removeEventListener(analyticsListener)
        }
    }

    // UI
    Column(modifier = Modifier.padding(16.dp)) {

        Text("👤 User Detail", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(20.dp))

        Text("Name: $name")
        Text("Phone: $phone")
        Text("Visits: $visits")

        Spacer(modifier = Modifier.height(20.dp))

        Text("📈 User Growth")

        Spacer(modifier = Modifier.height(10.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {

            if (chartData.size > 1) {

                val max = chartData.maxOrNull() ?: 1f
                val min = chartData.minOrNull() ?: 0f
                val range = (max - min).takeIf { it != 0f } ?: 1f

                val step = size.width / (chartData.size - 1)

                fun scaleY(value: Float): Float {
                    return size.height - ((value - min) / range) * size.height
                }

                for (i in 0 until chartData.size - 1) {
                    drawLine(
                        color = androidx.compose.ui.graphics.Color.Green,
                        start = Offset(i * step, scaleY(chartData[i])),
                        end = Offset((i + 1) * step, scaleY(chartData[i + 1])),
                        strokeWidth = 6f
                    )
                }
            } else {
                // ✅ Optional: draw flat line if only 1 value
                drawLine(
                    color = androidx.compose.ui.graphics.Color.Gray,
                    start = Offset(0f, size.height / 2),
                    end = Offset(size.width, size.height / 2),
                    strokeWidth = 3f
                )
            }
        }
    }
}