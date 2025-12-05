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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.practice1.data.Post
import com.example.practice1.data.Story

@Composable
fun Modifier.shimmer(): Modifier {
    val transition = rememberInfiniteTransition(label = "shimmerTransition")
    val x by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
        label = "shimmerOffset"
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

        HorizontalDivider(color = Color.LightGray, thickness = 0.5.dp)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(
                items = viewModel.posts,
                key = { post -> post.id }
            ) { post ->
                var start by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { start = true }
                
                val offsetX by animateDpAsState(
                    targetValue = if (start) 0.dp else 80.dp,
                    animationSpec = tween(500),
                    label = "postSlideIn"
                )
                
                Box(Modifier.offset(x = offsetX)) {
                    PostCard(post, viewModel)
                }
            }
        }
        
        EngagementStatsBar(viewModel = viewModel)
    }
}

@Composable
private fun EngagementStatsBar(viewModel: ProfileViewModel) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(label = "Total Likes", value = viewModel.totalLikes.toString())
            StatItem(label = "Comments", value = viewModel.totalComments.toString())
            StatItem(
                label = "Engagement",
                value = String.format("%.1f", viewModel.engagementRate)
            )
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(label, fontSize = 12.sp, color = Color.Gray)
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
        item(key = "add_story_button") {
            AddStoryButton(onAddStoryClick = onAddStoryClick)
        }

        if (stories.isEmpty()) {
            items(
                count = 5,
                key = { "shimmer_$it" }
            ) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(CircleShape)
                        .shimmer()
                )
            }
        }

        items(
            items = stories,
            key = { story -> "story_${story.id}" }
        ) { story ->
            StoryItem(story)
        }
    }
}

@Composable
private fun AddStoryButton(onAddStoryClick: () -> Unit) {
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
                ),
                label = "addStoryPulse"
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
                Icon(Icons.Default.Add, contentDescription = "Add Story", tint = Color.White)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text("Your Story", fontSize = 12.sp)
    }
}

@Composable
fun StoryItem(story: Story) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(70.dp)
    ) {
        val gradient = remember {
            Brush.linearGradient(
                colors = listOf(Color(0xFFF58529), Color(0xFFDD2A7B), Color(0xFF8134AF))
            )
        }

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

    val bounce = remember {
        spring<Float>(dampingRatio = 0.25f, stiffness = 120f)
    }

    val likeScale by animateFloatAsState(
        targetValue = if (post.isLiked) 1.4f else 1f,
        animationSpec = bounce,
        label = "likeScale"
    )

    Card(elevation = CardDefaults.cardElevation(4.dp)) {
        Column(Modifier.padding(16.dp)) {
            PostHeader(username = post.username)

            Spacer(Modifier.height(8.dp))
            Text(post.content)
            Spacer(Modifier.height(8.dp))

            LikeRow(
                isLiked = post.isLiked,
                likes = post.likes,
                likeScale = likeScale,
                onLikeClick = { viewModel.toggleLike(post.id) }
            )

            HorizontalDivider(Modifier.padding(vertical = 8.dp))

            if (post.comments.isNotEmpty()) {
                CommentsSection(comments = post.comments)
            }

            CommentInput(
                commentText = commentText,
                onCommentChange = { commentText = it },
                onSendClick = {
                    viewModel.addComment(post.id, commentText)
                    commentText = ""
                }
            )
        }
    }
}

@Composable
private fun PostHeader(username: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.LightGray)
        )
        Spacer(Modifier.width(8.dp))
        Text(username, fontWeight = FontWeight.Bold)
    }
}


@Composable
private fun LikeRow(
    isLiked: Boolean,
    likes: Int,
    likeScale: Float,
    onLikeClick: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onLikeClick) {
            Icon(
                imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = if (isLiked) "Unlike" else "Like",
                tint = if (isLiked) Color.Red else Color.Black,
                modifier = Modifier.graphicsLayer(scaleX = likeScale, scaleY = likeScale)
            )
        }
        Text("$likes Likes")
    }
}

@Composable
private fun CommentsSection(comments: List<String>) {
    Column {
        comments.forEachIndexed { index, comment ->
            key(index) {
                Text("• $comment", fontSize = 14.sp, color = Color.DarkGray)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommentInput(
    commentText: String,
    onCommentChange: (String) -> Unit,
    onSendClick: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        TextField(
            value = commentText,
            onValueChange = onCommentChange,
            placeholder = { Text("Comment...") },
            modifier = Modifier.weight(1f),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent
            )
        )
        IconButton(onClick = onSendClick) {
            Icon(Icons.Filled.Send, contentDescription = "Send Comment")
        }
    }
}


@Composable
fun OptimizedPostImage(
    imageUrl: String,
    modifier: Modifier = Modifier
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
            .size(coil.size.Size.ORIGINAL)
            .build()
    }
    
    AsyncImage(
        model = imageRequest,
        contentDescription = "Post Image",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
    )
}
