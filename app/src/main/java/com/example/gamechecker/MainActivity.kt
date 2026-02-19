package com.example.gamechecker

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.gamechecker.ui.theme.GameCheckerTheme
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.Locale

@Serializable
data class BoardGame(val id: String, val name: String, val description: String, val imageUrl: String)

data class Message(val text: String, val isUser: Boolean)

@Serializable
data class ChatRequest(val question: String, val game: String, val language: String)

@Serializable
data class ChatResponse(val answer: String)

val sampleGames = listOf(
    BoardGame("1", "Catan", "A game of trading and building.", "https://cf.geekdo-images.com/W3Bs9DqHJH9XR4vqqv97KA__itemrep/img/8u9vDp9L-XJ7YpXn9Y1_p_L9Y_g=/fit-in/246x300/filters:strip_icc()/pic24193.jpg"),
    BoardGame("2", "Gloomhaven", "A tactical combat game in a persistent world.", "https://cf.geekdo-images.com/sZYp_3BTj6Dx5Trv_9Hz9g__itemrep/img/7Y6r5-4hV0X6Y_L9yV0-f5Xn-9Y=/fit-in/246x300/filters:strip_icc()/pic2437871.jpg"),
    BoardGame("3", "Pandemic", "Work together to stop global outbreaks.", "https://cf.geekdo-images.com/S-9V0X6Y_L9yV0-f5Xn-9Y__itemrep/img/7Y6r5-4hV0X6Y_L9yV0-f5Xn-9Y=/fit-in/246x300/filters:strip_icc()/pic1534148.jpg"),
    BoardGame("4", "Ticket to Ride", "Build your railroad across the country.", "https://cf.geekdo-images.com/8u9vDp9L-XJ7YpXn9Y1_p_L9Y_g__itemrep/img/7Y6r5-4hV0X6Y_L9yV0-f5Xn-9Y=/fit-in/246x300/filters:strip_icc()/pic38668.jpg"),
    BoardGame("5", "Terraforming Mars", "Compete to make Mars habitable.", "https://cf.geekdo-images.com/8u9vDp9L-XJ7YpXn9Y1_p_L9Y_g__itemrep/img/7Y6r5-4hV0X6Y_L9yV0-f5Xn-9Y=/fit-in/246x300/filters:strip_icc()/pic3536616.jpg"),
    BoardGame("6", "Carcassonne", "A tile-laying game of landscapes.", "https://cf.geekdo-images.com/8u9vDp9L-XJ7YpXn9Y1_p_L9Y_g__itemrep/img/7Y6r5-4hV0X6Y_L9yV0-f5Xn-9Y=/fit-in/246x300/filters:strip_icc()/pic654456.jpg"),
    BoardGame("7", "7 Wonders", "Lead an ancient civilization to greatness.", "https://cf.geekdo-images.com/8u9vDp9L-XJ7YpXn9Y1_p_L9Y_g__itemrep/img/7Y6r5-4hV0X6Y_L9yV0-f5Xn-9Y=/fit-in/246x300/filters:strip_icc()/pic865139.jpg"),
    BoardGame("8", "Ark Nova", "Plan and design a modern, scientifically managed zoo.", "https://cf.geekdo-images.com/8u9vDp9L-XJ7YpXn9Y1_p_L9Y_g__itemrep/img/7Y6r5-4hV0X6Y_L9yV0-f5Xn-9Y=/fit-in/246x300/filters:strip_icc()/pic6293412.jpg")
)

val languageMap = mapOf(
    "en" to "English",
    "de" to "German",
    "es" to "Spanish",
    "fr" to "French"
)

val client = HttpClient(CIO) {
    install(ContentNegotiation) {
        json(Json {
            ignoreUnknownKeys = true
            prettyPrint = true
        })
    }
    install(HttpTimeout) {
        requestTimeoutMillis = 60000L
        connectTimeoutMillis = 30000L
        socketTimeoutMillis = 60000L
    }
    install(Logging) {
        logger = object : Logger {
            override fun log(message: String) {
                Log.d("HttpClient", message)
            }
        }
        level = LogLevel.ALL
    }
}

enum class Screen {
    List, Chat, Settings
}

class MainActivity : ComponentActivity() {
    private lateinit var settingsManager: SettingsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        settingsManager = SettingsManager(this)
        enableEdgeToEdge()
        setContent {
            GameCheckerTheme {
                var currentScreen by remember { mutableStateOf(Screen.List) }
                var selectedGame by remember { mutableStateOf<BoardGame?>(null) }
                var testLanguage by remember { mutableStateOf(Locale.getDefault().language) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            fadeIn().togetherWith(fadeOut())
                        },
                        label = "ScreenTransition"
                    ) { screen ->
                        when (screen) {
                            Screen.List -> GameListScreen(
                                modifier = Modifier.padding(innerPadding),
                                onGameSelected = { 
                                    selectedGame = it
                                    currentScreen = Screen.Chat
                                },
                                onOpenSettings = { currentScreen = Screen.Settings }
                            )
                            Screen.Chat -> selectedGame?.let { game ->
                                ChatScreen(
                                    game = game,
                                    currentLanguage = testLanguage,
                                    onLanguageChange = { testLanguage = it },
                                    settingsManager = settingsManager,
                                    modifier = Modifier.padding(innerPadding),
                                    onBack = { currentScreen = Screen.List }
                                )
                            }
                            Screen.Settings -> SettingsScreen(
                                settingsManager = settingsManager,
                                modifier = Modifier.padding(innerPadding),
                                onBack = { currentScreen = Screen.List }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameListScreen(
    modifier: Modifier = Modifier,
    onGameSelected: (BoardGame) -> Unit,
    onOpenSettings: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredGames = remember(searchQuery) {
        sampleGames.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.app_name)) },
            actions = {
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings")
                }
            }
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            placeholder = { Text(stringResource(R.string.search_board_games)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true
        )

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(filteredGames, key = { it.id }) { game ->
                ListItem(
                    headlineContent = { Text(game.name) },
                    supportingContent = { Text(game.description) },
                    leadingContent = {
                        AsyncImage(
                            model = game.imageUrl,
                            contentDescription = game.name,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    },
                    modifier = Modifier
                        .animateItem(
                            fadeInSpec = null,
                            fadeOutSpec = null,
                            placementSpec = spring()
                        )
                        .clickable { onGameSelected(game) }
                )
                HorizontalDivider()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settingsManager: SettingsManager,
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    val currentIp by settingsManager.backendIp.collectAsState(initial = SettingsManager.DEFAULT_IP)
    var ipInput by remember(currentIp) { mutableStateOf(currentIp) }
    val scope = rememberCoroutineScope()

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Settings") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        )

        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Backend Configuration",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            OutlinedTextField(
                value = ipInput,
                onValueChange = { ipInput = it },
                label = { Text("Backend IP Address") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.size(16.dp))
            
            androidx.compose.material3.Button(
                onClick = {
                    scope.launch {
                        settingsManager.saveBackendIp(ipInput)
                        onBack()
                    }
                },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Save")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    game: BoardGame,
    currentLanguage: String,
    onLanguageChange: (String) -> Unit,
    settingsManager: SettingsManager,
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    val messages = remember { mutableStateListOf<Message>() }
    val scope = rememberCoroutineScope()
    var isSending by remember { mutableStateOf(false) }
    var showLanguageMenu by remember { mutableStateOf(false) }
    
    val welcomeText = stringResource(R.string.chat_welcome_message, game.name)
    
    LaunchedEffect(Unit) {
        if (messages.isEmpty()) {
            messages.add(Message(welcomeText, false))
        }
    }

    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { 
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = game.imageUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.size(8.dp))
                    Column {
                        Text(game.name)
                        Text(
                            text = "Language: ${languageMap[currentLanguage] ?: currentLanguage.uppercase()}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                }
            },
            actions = {
                Box {
                    IconButton(onClick = { showLanguageMenu = true }) {
                        Icon(Icons.Default.Language, contentDescription = "Change Language")
                    }
                    DropdownMenu(
                        expanded = showLanguageMenu,
                        onDismissRequest = { showLanguageMenu = false }
                    ) {
                        languageMap.forEach { (code, name) ->
                            DropdownMenuItem(
                                text = { Text("$name ($code)") },
                                onClick = {
                                    onLanguageChange(code)
                                    showLanguageMenu = false
                                }
                            )
                        }
                    }
                }
            }
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { message ->
                AnimatedVisibility(
                    visible = true,
                    enter = slideInVertically { it } + fadeIn(),
                ) {
                    ChatBubble(message)
                }
            }
            if (isSending) {
                item {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(24.dp)
                            .padding(top = 8.dp),
                        strokeWidth = 2.dp
                    )
                }
            }
            item { Spacer(modifier = Modifier.size(8.dp)) }
        }

        HorizontalDivider()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text(stringResource(R.string.ask_a_question)) },
                maxLines = 3,
                enabled = !isSending
            )
            IconButton(
                onClick = {
                    if (inputText.isNotBlank()) {
                        val userQuestion = inputText
                        messages.add(Message(userQuestion, true))
                        inputText = ""
                        isSending = true
                        
                        scope.launch {
                            try {
                                val backendIp = settingsManager.backendIp.first()
                                val response: ChatResponse = client.post("http://$backendIp/api/ask") {
                                    contentType(ContentType.Application.Json)
                                    header(HttpHeaders.Connection, "close")
                                    setBody(ChatRequest(userQuestion, game.name, currentLanguage))
                                }.body()
                                messages.add(Message(response.answer, false))
                            } catch (e: Exception) {
                                Log.e("ChatScreen", "Network Error", e)
                                messages.add(Message("Error: ${e.localizedMessage ?: "Unknown error"}", false))
                            } finally {
                                isSending = false
                            }
                        }
                    }
                },
                enabled = inputText.isNotBlank() && !isSending
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = stringResource(R.string.send))
            }
        }
    }
}

@Composable
fun ChatBubble(message: Message) {
    val alignment = if (message.isUser) Alignment.CenterEnd else Alignment.CenterStart
    val color = if (message.isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer
    val textColor = if (message.isUser) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = alignment) {
        Text(
            text = message.text,
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(color)
                .padding(12.dp),
            color = textColor,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
