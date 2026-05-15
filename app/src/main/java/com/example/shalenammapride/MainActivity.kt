package com.example.shalenammapride

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.*
import com.example.shalenammapride.ui.LoginActivity
import com.example.shalenammapride.ui.theme.ThemeManager
import com.google.firebase.FirebaseApp
import com.google.firebase.database.*

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FirebaseApp.initializeApp(this)

        val prefs = getSharedPreferences("app", MODE_PRIVATE)
        val phone = prefs.getString("phone", null)

        // ✅ VISIT COUNT ONLY ON APP OPEN
        if (phone != null) {

            val sessionKey = "visit_session_$phone"
            val alreadyCounted = prefs.getBoolean(sessionKey, false)

            if (!alreadyCounted) {

                prefs.edit().putBoolean(sessionKey, true).apply()

                val db = FirebaseDatabase.getInstance()
                val usersRef = db.getReference("users").child(phone)
                val analyticsRef = db.getReference("analytics").child(phone)

                usersRef.runTransaction(object : Transaction.Handler {
                    override fun doTransaction(currentData: MutableData): Transaction.Result {

                        val map = currentData.value as? MutableMap<String, Any> ?: mutableMapOf()

                        val currentVisits = (map["visits"] as? Long ?: 0L) + 1
                        map["visits"] = currentVisits

                        currentData.value = map

                        val time = System.currentTimeMillis().toString()
                        analyticsRef.child(time).setValue(currentVisits.toFloat())

                        return Transaction.success(currentData)
                    }

                    override fun onComplete(error: DatabaseError?, committed: Boolean, snapshot: DataSnapshot?) {}
                })
            }
        }

        setContent {
            LaunchedEffect(Unit) {
                ThemeManager.load(this@MainActivity)
            }

            val isDark = ThemeManager.isDarkMode.value

            MaterialTheme(
                colorScheme = if (isDark) darkColorScheme() else lightColorScheme()
            ) {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("home") { popUpTo("home"); launchSingleTop = true } },
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("profile") { launchSingleTop = true } },
                    icon = { Icon(Icons.Default.Person, null) },
                    label = { Text("Profile") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("settings") { launchSingleTop = true } },
                    icon = { Icon(Icons.Default.Settings, null) },
                    label = { Text("Settings") }
                )
            }
        }
    ) { padding ->

        NavHost(navController, "home", Modifier.padding(padding)) {

            composable("home") { HomeScreen(navController) }
            composable("profile") { ProfileScreen() }
            composable("settings") { SettingsScreen() }
            composable("admin") { AdminScreen(navController) }
            composable("meal") { MealScreen() }
            composable("view_meal") { ViewMealScreen() }
            composable("notifications") { NotificationScreen() }
            composable("gallery") { GalleryScreen() }
            composable("user_detail/{phone}") {
                val phone = it.arguments?.getString("phone") ?: ""
                UserDetailScreen(phone)
            }
        }
    }
}

@Composable
fun HomeScreen(navController: NavController) {

    val context = LocalContext.current
    val prefs = context.getSharedPreferences("app", 0)

    val phone = prefs.getString("phone", "Guest") ?: "Guest"
    val isParent = prefs.getBoolean("isParent", false)

    var name by remember { mutableStateOf("User") }
    var users by remember { mutableStateOf("0") }
    var visits by remember { mutableStateOf("0") }
    var chartData by remember { mutableStateOf(listOf<Float>()) }
    var isAdmin by remember { mutableStateOf(false) }

    val db = FirebaseDatabase.getInstance()
    val usersRef = db.getReference("users")
    val analyticsRef = db.getReference("analytics").child(phone)

    // ✅ ADMIN CHECK
    LaunchedEffect(phone) {
        val formattedPhone = if (phone.startsWith("+")) phone else "+$phone"

        db.getReference("admin").child(formattedPhone).get()
            .addOnSuccessListener { isAdmin = it.exists() }
    }

    // ✅ REALTIME
    DisposableEffect(phone) {

        val usersListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                users = snapshot.childrenCount.toString()
            }
            override fun onCancelled(error: DatabaseError) {}
        }

        val userListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                name = snapshot.child("name").value?.toString() ?: "User"
                visits = snapshot.child("visits").value?.toString() ?: "0"
            }
            override fun onCancelled(error: DatabaseError) {}
        }

        val analyticsListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                val temp = mutableListOf<Pair<Long, Float>>()

                for (child in snapshot.children) {
                    val time = child.key?.toLongOrNull() ?: continue
                    val value = child.getValue(Float::class.java)
                    if (value != null) temp.add(time to value)
                }

                val sorted = temp.sortedBy { it.first }.map { it.second }

                val cleaned = mutableListOf<Float>()
                var maxSoFar = 0f

                for (value in sorted) {
                    if (value > maxSoFar) maxSoFar = value
                    cleaned.add(maxSoFar)
                }

                chartData = cleaned.takeLast(10)
            }

            override fun onCancelled(error: DatabaseError) {}
        }

        val query = analyticsRef.orderByKey().limitToLast(10)

        usersRef.addValueEventListener(usersListener)
        usersRef.child(phone).addValueEventListener(userListener)
        query.addValueEventListener(analyticsListener)

        onDispose {
            usersRef.removeEventListener(usersListener)
            usersRef.child(phone).removeEventListener(userListener)
            query.removeEventListener(analyticsListener)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {

        // HEADER
        Text("👋 Welcome $name", style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(20.dp))

        Row(Modifier.fillMaxWidth(), Arrangement.SpaceEvenly) {
            StatCard("Users", users)
            StatCard("My Visits", visits)
        }

        Spacer(Modifier.height(20.dp))

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("📈 My Growth")
                Spacer(Modifier.height(10.dp))
                ChartSection(chartData)
            }
        }

        Spacer(Modifier.height(20.dp))

        // 🤖 AI
        Text("🤖 AI Suggestion", style = MaterialTheme.typography.titleMedium)

        Text(
            if ((visits.toIntOrNull() ?: 0) > 10)
                "Great engagement! Keep it up!"
            else
                "Try to use app daily for better tracking"
        )

        Spacer(Modifier.height(20.dp))

        // 🔐 ADMIN ONLY (NOT FOR PARENT)
        if (!isParent && isAdmin) {

            Button(
                onClick = { navController.navigate("admin") },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Admin Panel") }

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = { navController.navigate("meal") },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Upload Meal") }

            Spacer(Modifier.height(10.dp))
        }

        // 👥 FOR ALL USERS
        Button({ navController.navigate("view_meal") }, Modifier.fillMaxWidth()) {
            Text("View Meal")
        }

        Spacer(Modifier.height(10.dp))

        Button({ navController.navigate("notifications") }, Modifier.fillMaxWidth()) {
            Text("Notifications")
        }

        Spacer(Modifier.height(10.dp))

        Button({ navController.navigate("gallery") }, Modifier.fillMaxWidth()) {
            Text("Facilities")
        }

        Spacer(Modifier.height(20.dp))

        // 🚪 LOGOUT
        Button(
            onClick = {
                prefs.edit().clear().apply()

                context.startActivity(
                    Intent(context, LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Logout")
        }
    }
}

@Composable
fun StatCard(title: String, value: String) {
    Card(
        Modifier.width(150.dp).height(100.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.padding(16.dp), Arrangement.SpaceBetween) {
            Text(value)
            Text(title)
        }
    }
}

@Composable
fun ChartSection(data: List<Float>) {
    Canvas(Modifier.fillMaxWidth().height(200.dp)) {

        if (data.size > 1) {

            val max = data.maxOrNull() ?: 1f
            val min = data.minOrNull() ?: 0f
            val range = (max - min).takeIf { it != 0f } ?: 1f
            val step = size.width / (data.size - 1)

            fun y(v: Float) = size.height - ((v - min) / range) * size.height

            for (i in 0 until data.size - 1) {
                drawLine(
                    color = androidx.compose.ui.graphics.Color.Magenta,
                    start = Offset(i * step, y(data[i])),
                    end = Offset((i + 1) * step, y(data[i + 1])),
                    strokeWidth = 6f
                )
            }
        }
    }
}