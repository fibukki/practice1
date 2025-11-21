package com.example.practice1.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.practice1.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController, viewModel: ProfileViewModel) {
    Scaffold(topBar = { TopAppBar(title = { Text("Home") }) }) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Welcome, ${viewModel.name}", fontSize = 22.sp)
            Spacer(Modifier.height(12.dp))
            Button(onClick = { navController.navigate("feeds") }) {
                Text("Go to Feeds")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavHostController, viewModel: ProfileViewModel) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                actions = {
                    IconButton(onClick = { viewModel.refreshUserData() }) {
                        Icon(Icons.Default.Refresh, "Refresh")
                    }
                    IconButton(onClick = { navController.navigate("edit") }) {
                        Icon(Icons.Default.Edit, "Edit")
                    }
                }
            )
        }
    ) { inner ->
        Column(Modifier.padding(inner).fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Card(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                elevation = CardDefaults.cardElevation(8.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.profile_icon),
                        contentDescription = null,
                        modifier = Modifier.size(100.dp).clip(CircleShape).border(2.dp, Color.Black, CircleShape)
                    )
                    Text(viewModel.name, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(viewModel.bio, fontSize = 16.sp, color = Color.Gray)
                    Spacer(Modifier.height(20.dp))

                    Text(
                        "Followers (${viewModel.followerList.size})",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(Modifier.height(8.dp))

                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 20.dp)
                    ) {
                        items(viewModel.followerList) { follower ->
                            FollowerItem(
                                follower = follower,
                                onToggleFollow = { viewModel.toggleFollow(follower.id) }
                            )
                        }
                    }                }
            }

            Text("Followers", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            LazyColumn {
                items(viewModel.followerList) { follower ->
                    Text(
                        text = follower.name,
                        modifier = Modifier.padding(16.dp).fillMaxWidth()
                    )
                }
            }
        }
    }
}
@Composable
fun FollowerItem(follower: com.example.practice1.data.Follower, onToggleFollow: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray)
            )
            Spacer(Modifier.width(12.dp))
            Text(follower.name, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }

        Button(
            onClick = onToggleFollow,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (follower.isFollowing) Color.LightGray else Color.Blue,
                contentColor = if (follower.isFollowing) Color.Black else Color.White
            ),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.height(36.dp)
        ) {
            Text(if (follower.isFollowing) "Following" else "Follow")
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(navController: NavHostController, viewModel: ProfileViewModel) {
    var name by remember { mutableStateOf(viewModel.name) }
    var bio by remember { mutableStateOf(viewModel.bio) }

    Scaffold(topBar = { TopAppBar(title = { Text("Edit Profile") }) }) { inner ->
        Column(Modifier.padding(inner).padding(16.dp)) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") })
            Spacer(Modifier.height(20.dp))
            Button(onClick = {
                viewModel.updateUser(name, bio)
                navController.popBackStack()
            }) { Text("Save") }
        }
    }
}