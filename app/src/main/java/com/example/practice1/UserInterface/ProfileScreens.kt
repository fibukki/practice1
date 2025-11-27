package com.example.practice1.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import kotlinx.coroutines.delay
import com.example.practice1.R
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.launch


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

    var shimmerActive by remember { mutableStateOf(true) }

    LaunchedEffect(viewModel.isLoading) {
        if (!viewModel.isLoading) {
            delay(600)
            shimmerActive = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                actions = {
                    IconButton(onClick = { viewModel.refreshUserData() }) {
                        Icon(Icons.Default.Refresh, "Refresh")
                    }
                    IconButton(onClick = { navController.navigate("edit") }) {
                        Icon(Icons.Default.Edit, "Edit Profile")
                    }
                }
            )
        }
    ) { inner ->
        Column(
            Modifier
                .padding(inner)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Card(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                elevation = CardDefaults.cardElevation(8.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    val avatarScale = if (viewModel.isLoading) {
                        val infiniteTransition = rememberInfiniteTransition(label = "avatarScaleTransition")
                        infiniteTransition.animateFloat(
                            initialValue = 1f,
                            targetValue = 1.2f,
                            animationSpec = infiniteRepeatable(
                                tween(600),
                                RepeatMode.Reverse
                            ),
                            label = "avatarScale"
                        ).value
                    } else {
                        val scale by animateFloatAsState(
                            targetValue = 1f,
                            animationSpec = tween(400),
                            label = "avatarScale"
                        )
                        scale
                    }

                    Image(
                        painter = painterResource(R.drawable.profile_icon),
                        contentDescription = null,
                        modifier = Modifier
                            .size(110.dp)
                            .graphicsLayer(scaleX = avatarScale, scaleY = avatarScale)
                            .clip(CircleShape)
                            .border(3.dp, Color.Black, CircleShape)
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(viewModel.name, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(viewModel.bio, fontSize = 16.sp, color = Color.Gray)

                    Spacer(Modifier.height(20.dp))

                    val pulse by animateFloatAsState(
                        targetValue = 1.4f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(900, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ), label = "pulse"
                    )

                    Box(
                        modifier = Modifier
                            .size((10 * pulse).dp)
                            .clip(CircleShape)
                            .background(Color.Green)
                            .border(2.dp, Color.White, CircleShape)
                    )

                    var statsVisible by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) { statsVisible = true }

                    AnimatedVisibility(
                        visible = statsVisible,
                        enter = fadeIn(animationSpec = tween(700))
                    ) {
                        Text(
                            "Followers: ${viewModel.followerList.size}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    if (shimmerActive) {
                        ShimmerFollowersPlaceholder()
                    } else {

                        LazyColumn {
                            items(viewModel.followerList) { follower ->
                                SlideInItem {
                                    FollowerItem(
                                        follower = follower,
                                        onToggleFollow = { viewModel.toggleFollow(follower.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShimmerFollowersPlaceholder() {
    val shimmerColors = listOf(
        Color.LightGray.copy(alpha = 0.6f),
        Color.LightGray.copy(alpha = 0.2f),
        Color.LightGray.copy(alpha = 0.6f)
    )

    val transition = rememberInfiniteTransition()
    val translate by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing)
        ), label = "shimmer"
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translate, translate),
        end = Offset(translate + 200, translate + 200)
    )

    Column {
        repeat(5) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .padding(8.dp)
                    .background(brush, RoundedCornerShape(12.dp))
            )
        }
    }
}

@Composable
fun SlideInItem(content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(200)
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally(initialOffsetX = { -200 }) + fadeIn(),
        exit = fadeOut()
    ) {
        content()
    }
}


@Composable
fun FollowerItem(follower: com.example.practice1.data.Follower, onToggleFollow: () -> Unit) {
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    suspend fun bounceAnim() {
        scale.animateTo(0.85f, animationSpec = spring(dampingRatio = 0.2f, stiffness = 300f))
        scale.animateTo(1f, animationSpec = spring(dampingRatio = 0.3f, stiffness = 200f))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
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
            onClick = {
                onToggleFollow()
                scope.launch {
                    bounceAnim()
                }
            },
            modifier = Modifier.scale(scale.value),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (follower.isFollowing) Color.LightGray else Color.Blue,
                contentColor = if (follower.isFollowing) Color.Black else Color.White
            ),
            shape = RoundedCornerShape(8.dp)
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
        Column(Modifier
            .padding(inner)
            .padding(16.dp)) {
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