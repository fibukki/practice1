package com.example.practice1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.room.*
import android.content.Context
import androidx.lifecycle.viewModelScope
import androidx.room.Room


@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val bio: String = "Android Learner",
    val followers: Int = 0
)

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = 1")
    suspend fun getUser(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("DELETE FROM users")
    suspend fun deleteAllUsers()
}

@Database(entities = [UserEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class MockApiService {
    suspend fun getUsers(): List<UserEntity> {
        delay(1000)
        return listOf(
            UserEntity(
                id = 1,
                name = "John Doe",
                username = "johndoe",
                email = "john@example.com",
                bio = "Android Developer",
                followers = 3
            ),
            UserEntity(
                id = 2,
                name = "Jane Smith",
                username = "janesmith",
                email = "jane@example.com",
                bio = "Kotlin Enthusiast",
                followers = 8
            )
        )
    }
}

data class Follower(val id: Int, val name: String, var isFollowing: Boolean = false)

class ProfileViewModel(private val userDao: UserDao) : ViewModel() {
    var name by mutableStateOf("John Doe")
    var bio by mutableStateOf("Android Learner")
    var followers by mutableIntStateOf(3)
    var isLoading by mutableStateOf(false)

    var followerList by mutableStateOf(
        listOf(Follower(1, "Alice"), Follower(2, "Bob"), Follower(3, "Charlie"))
    )

    private val mockApiService = MockApiService()

    init {
        loadUserFromDatabase()
    }

    private fun loadUserFromDatabase() {
        viewModelScope.launch {
            val user = userDao.getUser()
            user?.let {
                name = it.name
                bio = it.bio
                followers = it.followers
            }
        }
    }

    fun refreshUserData() {
        viewModelScope.launch {
            isLoading = true
            try {
                val users = mockApiService.getUsers()
                if (users.isNotEmpty()) {
                    val newUser = users.first()
                    name = newUser.name
                    bio = newUser.bio
                    followers = newUser.followers

                    userDao.insertUser(
                        UserEntity(
                            id = 1,
                            name = newUser.name,
                            username = newUser.username,
                            email = newUser.email,
                            bio = newUser.bio,
                            followers = newUser.followers
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    fun updateUser(newName: String, newBio: String) {
        name = newName
        bio = newBio
        viewModelScope.launch {
            userDao.insertUser(
                UserEntity(
                    id = 1,
                    name = newName,
                    username = "user",
                    email = "user@example.com",
                    bio = newBio,
                    followers = followers
                )
            )
        }
    }
}

class MainActivity : ComponentActivity() {
    private val database by lazy { AppDatabase.getInstance(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                val sharedViewModel: ProfileViewModel = viewModel(
                    factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return ProfileViewModel(database.userDao()) as T
                        }
                    }
                )
                NavHost(navController, startDestination = "home") {
                    composable("home") { HomeScreen(navController, sharedViewModel) }
                    composable("profile") { ProfileScreen(navController, sharedViewModel) }
                    composable("edit") { EditProfileScreen(navController, sharedViewModel) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController, viewModel: ProfileViewModel) {
    Scaffold(topBar = { TopAppBar(title = { Text("Home") }) }) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Welcome, ${viewModel.name}", fontSize = 22.sp)
            Spacer(Modifier.height(12.dp))
            Button(onClick = { navController.navigate("profile") }) {
                Text("Go to Profile")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavHostController, viewModel: ProfileViewModel) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var selectedFollower by rememberSaveable { mutableStateOf<Follower?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                actions = {
                    IconButton(
                        onClick = { viewModel.refreshUserData() },
                        enabled = !viewModel.isLoading
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = { navController.navigate("edit") }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
        ) {
            if (viewModel.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .wrapContentSize(Alignment.Center)
                ) {
                    CircularProgressIndicator()
                }
            } else {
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
                            contentDescription = null,
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .border(2.dp, Color.Black, CircleShape)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(viewModel.name, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text(viewModel.bio, fontSize = 16.sp, color = Color.Gray)
                        Text("Followers: ${viewModel.followers}", modifier = Modifier.padding(top = 8.dp))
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
                    items(viewModel.followerList, key = { it.id }) { follower ->
                        var dismissed by rememberSaveable { mutableStateOf(false) }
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
                                                viewModel.followerList = viewModel.followerList - follower
                                                scope.launch {
                                                    val result = snackbarHostState.showSnackbar(
                                                        "${removed.name} removed",
                                                        "Undo"
                                                    )
                                                    if (result == SnackbarResult.ActionPerformed)
                                                        viewModel.followerList = viewModel.followerList + removed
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
                                    Text(follower.name, modifier = Modifier.padding(start = 12.dp), fontSize = 16.sp)
                                }

                                val buttonColor by animateColorAsState(
                                    if (follower.isFollowing) Color(0xFF7DBBC3) else Color(0xFFF4B9B2)
                                )

                                Button(
                                    onClick = {
                                        if (follower.isFollowing) selectedFollower = follower
                                        else {
                                            viewModel.followerList = viewModel.followerList.map {
                                                if (it.id == follower.id) it.copy(isFollowing = true) else it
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
    }

    selectedFollower?.let { follower ->
        AlertDialog(
            onDismissRequest = { selectedFollower = null },
            title = { Text("Unfollow ${follower.name}?") },
            text = { Text("Do you want to unfollow ${follower.name}?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.followerList = viewModel.followerList.map {
                        if (it.id == follower.id) it.copy(isFollowing = false) else it
                    }
                    selectedFollower = null
                }) { Text("Yes") }
            },
            dismissButton = { TextButton(onClick = { selectedFollower = null }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(navController: NavHostController, viewModel: ProfileViewModel) {
    var name by rememberSaveable { mutableStateOf(viewModel.name) }
    var bio by rememberSaveable { mutableStateOf(viewModel.bio) }

    Scaffold(topBar = { TopAppBar(title = { Text("Edit Profile") }) }) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") }
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Bio") }
            )
            Spacer(Modifier.height(20.dp))
            Button(onClick = {
                viewModel.updateUser(name, bio)
                navController.popBackStack()
            }) {
                Text("Save")
            }
        }
    }
}