package com.example.shalenammapride

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import coil.compose.rememberAsyncImagePainter

@Composable
fun GalleryScreen() {

    val images = listOf(
        "https://th.bing.com/th/id/R.e6431a0e7024adb66ff5c7ea64e79850?rik=KmRDMD7XpQUe1w&riu=http%3a%2f%2fwww.cityprideschool.com%2fGallery%2fActivity%2fComputer+Lab%2fclab6.jpg&ehk=N2X5H%2fNXbjAU4ZClfZrHWcLvI7u2VTI3epOvJ5ec3ns%3d&risl=&pid=ImgRaw&r=0",
        "https://images.yourstory.com/cs/5/80396100-2d6d-11e9-aa97-9329348d4c3e/21551115443458.jpg",
        "https://static.toiimg.com/thumb/msid-89175063,imgsize-694856,width-400,resizemode-4/89175063.jpg",
        "https://tse1.mm.bing.net/th/id/OIP.aIRq6bjb9Fj5emD8o_pSCwHaE8?r=0&rs=1&pid=ImgDetMain&o=7&rm=3"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "🏫 Facilities",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn {
            items(images) { url ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {

                    Image(
                        painter = rememberAsyncImagePainter(url),
                        contentDescription = "Facility Image",
                        contentScale = ContentScale.Crop, // 🔥 FIX IMAGE STRETCH
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    )
                }
            }
        }
    }
}