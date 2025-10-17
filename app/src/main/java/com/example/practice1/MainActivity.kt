package com.example.practice1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ProfileScreen()
            }
        }
    }
}

data class Follower(
    val id: Int,
    val name: String,
    var isFollowing: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun ProfileScreen() {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var isFollowing by rememberSaveable { mutableStateOf(false) }
    var followers by rememberSaveable { mutableIntStateOf(3) }
    var showMainDialog by rememberSaveable { mutableStateOf(false) }

    var followerList by remember {
        mutableStateOf(
            listOf(
                Follower(1, "Alice"),
                Follower(2, "Bob"),
                Follower(3, "Charlie")
            )
        )
    }

    var selectedFollower by remember { mutableStateOf<Follower?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Profile") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(3) { index ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(Color.LightGray)
                                .border(1.dp, Color.Black, CircleShape)
                        )
                        Text("Story ${index + 1}", fontSize = 12.sp)
                    }
                }
            }

            Card(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                elevation = CardDefaults.cardElevation(8.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.profile_icon),
                        contentDescription = "Profile Picture",
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .border(2.dp, Color.Black, CircleShape)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("John Doe", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("Android Learner", fontSize = 16.sp, color = Color.Gray)
                    Text("Followers: $followers", modifier = Modifier.padding(top = 8.dp))
                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (!isFollowing) {
                                isFollowing = true
                                followers++
                                scope.launch {
                                    snackbarHostState.showSnackbar("You are now following John!")
                                }
                            } else showMainDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFollowing) Color(0xFF7DBBC3) else Color(0xFFF4B9B2)
                        )
                    ) {
                        Text(if (isFollowing) "Following" else "Follow")
                    }
                }
            }

            Text(
                "Followers",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(followerList, key = { it.id }) { follower ->
                    var dismissed by remember { mutableStateOf(false) }

                    if (!dismissed) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .pointerInput(Unit) {
                                    detectHorizontalDragGestures { _, dragAmount ->
                                        if (dragAmount < -40) {
                                            dismissed = true
                                            val removed = follower
                                            followerList = followerList - follower
                                            scope.launch {
                                                val result = snackbarHostState.showSnackbar(
                                                    message = "${removed.name} removed",
                                                    actionLabel = "Undo"
                                                )
                                                if (result == SnackbarResult.ActionPerformed) {
                                                    followerList = followerList + removed
                                                }
                                            }
                                        }
                                    }
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .background(Color.LightGray)
                                        .border(1.dp, Color.Black, CircleShape)
                                )
                                Text(
                                    follower.name,
                                    modifier = Modifier.padding(start = 12.dp),
                                    fontSize = 16.sp
                                )
                            }

                            val buttonColor =
                                if (follower.isFollowing) Color(0xFF7DBBC3) else Color(0xFFF4B9B2)

                            Button(
                                onClick = {
                                    if (follower.isFollowing) {
                                        selectedFollower = follower
                                    } else {
                                        followerList = followerList.map {
                                            if (it.id == follower.id)
                                                it.copy(isFollowing = true) else it
                                        }
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Now following ${follower.name}")
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text(if (follower.isFollowing) "Following" else "Follow")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMainDialog) {
        AlertDialog(
            onDismissRequest = { showMainDialog = false },
            title = { Text("Unfollow?") },
            text = { Text("Are you sure you want to unfollow John Doe?") },
            confirmButton = {
                TextButton(onClick = {
                    isFollowing = false
                    followers--
                    showMainDialog = false
                }) { Text("Yes") }
            },
            dismissButton = {
                TextButton(onClick = { showMainDialog = false }) { Text("Cancel") }
            }
        )
    }

    selectedFollower?.let { follower ->
        AlertDialog(
            onDismissRequest = { selectedFollower = null },
            title = { Text("Unfollow ${follower.name}?") },
            text = { Text("Do you want to unfollow ${follower.name}?") },
            confirmButton = {
                TextButton(onClick = {
                    followerList = followerList.map {
                        if (it.id == follower.id)
                            it.copy(isFollowing = false) else it
                    }
                    selectedFollower = null
                }) { Text("Yes") }
            },
            dismissButton = {
                TextButton(onClick = { selectedFollower = null }) { Text("Cancel") }
            }
        )
    }
}
