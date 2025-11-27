
package com.example.practice1.ui
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.practice1.data.Post
import com.example.practice1.data.Story

@Composable
fun Modifier.shimmer(): Modifier {
    val transition = rememberInfiniteTransition()
    val x by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing))
    )
    return background(
        brush = Brush.linearGradient(
            colors = listOf(
                Color.LightGray.copy(alpha = 0.3f),
                Color.White.copy(alpha = 0.6f),
                Color.LightGray.copy(alpha = 0.3f)
            ),
            start = androidx.compose.ui.geometry.Offset(x, 0f),
            end = androidx.compose.ui.geometry.Offset(x + 300f, 300f)
        )
    )
}

@Composable
fun FeedScreen(viewModel: ProfileViewModel) {
    Column(modifier = Modifier.fillMaxSize()) {
        StoriesSection(
            stories = viewModel.stories,
            onAddStoryClick = { viewModel.addMyStory() }
        )

        Divider(color = Color.LightGray, thickness = 0.5.dp)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(viewModel.posts) { post ->
                var start by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { start = true }
                val offsetX by animateDpAsState(
                    targetValue = if (start) 0.dp else 80.dp,
                    animationSpec = tween(500)
                )
                Box(Modifier.offset(x = offsetX)) {
                    PostCard(post, viewModel)
                }
            }
        }
    }
}

@Composable
fun StoriesSection(stories: List<Story>, onAddStoryClick: () -> Unit) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(70.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(70.dp)
                        .clickable { onAddStoryClick() }
                ) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .background(Color.LightGray)
                    )

                    val pulse by animateFloatAsState(
                        targetValue = 1.3f,
                        animationSpec = infiniteRepeatable(
                            tween(900, easing = LinearEasing),
                            RepeatMode.Reverse
                        )
                    )

                    Box(
                        modifier = Modifier
                            .size((24 * pulse).dp)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(Color.Blue)
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text("Your Story", fontSize = 12.sp)
            }
        }

        if (stories.isEmpty()) {
            items(5) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(CircleShape)
                        .shimmer()
                )
            }
        }

        items(stories) { story -> StoryItem(story) }
    }
}

@Composable
fun StoryItem(story: Story) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(70.dp)) {
        val gradient = Brush.linearGradient(
            colors = listOf(Color(0xFFF58529), Color(0xFFDD2A7B), Color(0xFF8134AF))
        )

        Box(
            modifier = Modifier
                .size(74.dp)
                .border(2.dp, gradient, CircleShape)
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(story.color)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(story.username, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostCard(post: Post, viewModel: ProfileViewModel) {
    var commentText by remember { mutableStateOf("") }

    val bounce = spring<Float>(dampingRatio = 0.25f, stiffness = 120f)

    val likeScale by animateFloatAsState(
        targetValue = if (post.isLiked) 1.4f else 1f,
        animationSpec = bounce
    )

    Card(elevation = CardDefaults.cardElevation(4.dp)) {
        Column(Modifier.padding(16.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray)
                )
                Spacer(Modifier.width(8.dp))
                Text(post.username, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(8.dp))
            Text(post.content)
            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.toggleLike(post.id) }) {
                    Icon(
                        if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = if (post.isLiked) Color.Red else Color.Black,
                        modifier = Modifier.graphicsLayer(scaleX = likeScale, scaleY = likeScale)
                    )
                }
                Text("${post.likes} Likes")
            }

            Divider(Modifier.padding(vertical = 8.dp))

            if (post.comments.isNotEmpty()) {
                Column { post.comments.forEach { Text("• $it", fontSize = 14.sp, color = Color.DarkGray) } }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                TextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    placeholder = { Text("Comment...") },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    )
                )
                IconButton(onClick = {
                    viewModel.addComment(post.id, commentText)
                    commentText = ""
                }) { Icon(Icons.Filled.Send, contentDescription = null) }
            }
        }
    }
}
