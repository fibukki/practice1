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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import kotlinx.coroutines.delay
import com.example.practice1.R
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.geometry.Offset
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import kotlinx.coroutines.launch


@Composable
fun RecompositionCounter(
    label: String,
    modifier: Modifier = Modifier,
    showOverlay: Boolean = true
) {
    val recompositionCount = remember { mutableIntStateOf(0) }
    
    SideEffect {
        recompositionCount.intValue++
    }
    
    if (showOverlay) {
        Box(modifier = modifier) {
            Surface(
                color = Color.Black.copy(alpha = 0.7f),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.padding(2.dp)
            ) {
                Text(
                    text = "$label: ${recompositionCount.intValue}",
                    color = when {
                        recompositionCount.intValue > 10 -> Color.Red
                        recompositionCount.intValue > 5 -> Color.Yellow
                        else -> Color.Green
                    },
                    fontSize = 10.sp,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }
    }
}


@Composable
fun Modifier.recompositionHighlight(): Modifier {
    val recomposeCount = remember { mutableIntStateOf(0) }
    var showHighlight by remember { mutableStateOf(false) }
    
    SideEffect {
        recomposeCount.intValue++
        showHighlight = true
    }
    
    LaunchedEffect(recomposeCount.intValue) {
        delay(100)
        showHighlight = false
    }
    
    return this.drawWithContent {
        drawContent()
        if (showHighlight) {
            drawRect(
                color = Color.Red.copy(alpha = 0.3f),
                size = size
            )
        }
    }
}


@Composable
private fun StableAvatar(
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    val avatarScale by remember(isLoading) {
        derivedStateOf {
            if (isLoading) 1f else 1f
        }
    }
    
    val animatedScale by animateFloatAsState(
        targetValue = if (isLoading) 1.2f else 1f,
        animationSpec = if (isLoading) {
            infiniteRepeatable(
                animation = tween(600),
                repeatMode = RepeatMode.Reverse
            )
        } else {
            tween(400)
        },
        label = "avatarScale"
    )
    
    Box(modifier = modifier) {
        Image(
            painter = painterResource(R.drawable.profile_icon),
            contentDescription = "Profile Avatar",
            modifier = Modifier
                .size(110.dp)
                .graphicsLayer(scaleX = animatedScale, scaleY = animatedScale)
                .clip(CircleShape)
                .border(3.dp, Color.Black, CircleShape)
        )
        
        RecompositionCounter(
            label = "Avatar",
            modifier = Modifier.align(Alignment.TopEnd),
            showOverlay = false
        )
    }
}


@Composable
fun OptimizedNetworkAvatar(
    imageUrl: String?,
    modifier: Modifier = Modifier,
    placeholderResId: Int = R.drawable.profile_icon
) {
    val context = LocalContext.current
    
    val imageRequest = remember(imageUrl) {
        ImageRequest.Builder(context)
            .data(imageUrl)
            .crossfade(true)
            .crossfade(300)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .networkCachePolicy(CachePolicy.ENABLED)
            .placeholder(placeholderResId)
            .error(placeholderResId)
            .build()
    }
    
    AsyncImage(
        model = imageRequest,
        contentDescription = "Avatar",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clip(CircleShape)
            .border(2.dp, Color.Gray, CircleShape)
    )
}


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
    
    val shimmerActive by remember {
        derivedStateOf { viewModel.isLoading }
    }
    
    var shimmerDelayed by remember { mutableStateOf(true) }

    LaunchedEffect(viewModel.isLoading) {
        if (!viewModel.isLoading) {
            delay(600)
            shimmerDelayed = false
        } else {
            shimmerDelayed = true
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
        Box(modifier = Modifier.fillMaxSize()) {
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

                        StableAvatar(
                            isLoading = viewModel.isLoading,
                            modifier = Modifier
                        )

                        Spacer(Modifier.height(16.dp))

                        Text(viewModel.name, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text(viewModel.bio, fontSize = 16.sp, color = Color.Gray)

                        Spacer(Modifier.height(20.dp))

                        OnlineIndicator()

                        StatsSection(viewModel = viewModel)

                        Spacer(Modifier.height(10.dp))

                        if (shimmerDelayed) {
                            ShimmerFollowersPlaceholder()
                        } else {
                            LazyColumn {
                                items(
                                    items = viewModel.followerList,
                                    key = { follower -> follower.id }
                                ) { follower ->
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
            
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                RecompositionCounter(
                    label = "ProfileScreen",
                    showOverlay = false
                )
            }
        }
    }
}

@Composable
private fun StatsSection(viewModel: ProfileViewModel) {
    var statsVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { statsVisible = true }

    AnimatedVisibility(
        visible = statsVisible,
        enter = fadeIn(animationSpec = tween(700))
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "Followers: ${viewModel.followerStats.totalFollowers}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text(
                    "Following: ${viewModel.followerStats.followingCount}",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Text(
                    "Not Following: ${viewModel.followerStats.notFollowingCount}",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }
    }
}


@Composable
private fun OnlineIndicator() {
    val pulse by animateFloatAsState(
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .size((10 * pulse).dp)
            .clip(CircleShape)
            .background(Color.Green)
            .border(2.dp, Color.White, CircleShape)
    )
}

@Composable
fun ShimmerFollowersPlaceholder() {
    val shimmerColors = listOf(
        Color.LightGray.copy(alpha = 0.6f),
        Color.LightGray.copy(alpha = 0.2f),
        Color.LightGray.copy(alpha = 0.6f)
    )

    val transition = rememberInfiniteTransition(label = "shimmerTransition")
    val translate by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing)
        ),
        label = "shimmer"
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translate, translate),
        end = Offset(translate + 200, translate + 200)
    )

    Column {
        repeat(5) { index ->
            key(index) {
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
fun FollowerItem(
    follower: com.example.practice1.data.Follower,
    onToggleFollow: () -> Unit
) {
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    val bounceAnim: suspend () -> Unit = remember {
        {
            scale.animateTo(0.85f, animationSpec = spring(dampingRatio = 0.2f, stiffness = 300f))
            scale.animateTo(1f, animationSpec = spring(dampingRatio = 0.3f, stiffness = 200f))
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (follower.avatarUrl != null) {
                OptimizedNetworkAvatar(
                    imageUrl = follower.avatarUrl,
                    modifier = Modifier.size(50.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray)
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(follower.name, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }

        Button(
            onClick = {
                onToggleFollow()
                scope.launch { bounceAnim() }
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
        Column(
            Modifier
                .padding(inner)
                .padding(16.dp)
        ) {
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
