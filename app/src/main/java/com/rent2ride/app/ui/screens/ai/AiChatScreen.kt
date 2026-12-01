package com.rent2ride.app.ui.screens.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.rent2ride.app.domain.repository.AiRepository
import com.rent2ride.app.ui.theme.RoyalBlue
import com.rent2ride.app.ui.theme.SuccessGreen
import com.rent2ride.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatMessage(val content: String, val isUser: Boolean, val isLoading: Boolean = false)

@HiltViewModel
class AiChatViewModel @Inject constructor(
    private val aiRepository: AiRepository
) : ViewModel() {

    var messages by mutableStateOf(listOf<ChatMessage>())
        private set
    var inputText by mutableStateOf("")
        private set
    var isLoading by mutableStateOf(false)
        private set

    fun updateInput(text: String) { inputText = text }

    fun clearChat() {
        if (!isLoading) messages = emptyList()
    }

    fun sendMessage(text: String = inputText.trim()) {
        if (text.isBlank() || isLoading) return

        val priorHistory = messages.filter { !it.isLoading }.map { msg ->
            (if (msg.isUser) "user" else "assistant") to msg.content
        }

        messages = messages + ChatMessage(text, isUser = true) + ChatMessage("", isUser = false, isLoading = true)
        inputText = ""
        isLoading = true

        viewModelScope.launch {
            val result = aiRepository.chat(text, priorHistory)
            messages = messages.filter { !it.isLoading }
            when (result) {
                is Resource.Success -> {
                    messages = messages + ChatMessage(formatMarkdownForMobile(result.data ?: "No response"), isUser = false)
                }
                is Resource.Error -> {
                    messages = messages + ChatMessage("Sorry, I couldn't process that. ${result.message ?: ""}", isUser = false)
                }
                is Resource.Loading -> {}
            }
            isLoading = false
        }
    }

    private fun formatMarkdownForMobile(raw: String): String {
        return raw.lines()
            .filterNot { line -> line.trim().matches(Regex("^\\|?[-:\\s|]+\\|?$")) }
            .joinToString("\n") { line ->
                val clean = line.replace("**", "").replace("### ", "").replace("## ", "")
                if (clean.trim().startsWith("|") && clean.trim().endsWith("|")) {
                    clean.trim('|').split("|").joinToString(" · ") { it.trim() }
                } else {
                    clean
                }
            }
            .trim()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiChatScreen(navController: NavController, viewModel: AiChatViewModel = hiltViewModel()) {
    val listState = rememberLazyListState()

    LaunchedEffect(viewModel.messages.size) {
        if (viewModel.messages.isNotEmpty()) {
            listState.animateScrollToItem(viewModel.messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.SmartToy, null, modifier = Modifier.size(28.dp), tint = RoyalBlue)
                        Column {
                            Text("Rent2Ride Help Bot", fontWeight = FontWeight.Bold)
                            Text("Online · Groq AI Assistant", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back")
                    }
                },
                actions = {
                    if (viewModel.messages.isNotEmpty()) {
                        IconButton(onClick = { viewModel.clearChat() }) {
                            Icon(Icons.Outlined.DeleteOutline, "Clear chat")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (viewModel.messages.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Outlined.SmartToy, null, modifier = Modifier.size(64.dp), tint = RoyalBlue.copy(alpha = 0.7f))
                            Spacer(Modifier.height(16.dp))
                            Text("Hi! I'm the Rent2Ride Help Assistant.", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text("Ask me about available bikes & cars, pricing, KYC, or booking.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                items(viewModel.messages) { msg -> ChatBubble(msg) }
            }

            if (viewModel.messages.isEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val suggestions = listOf(
                        "What bikes are available & their prices?",
                        "What cars & SUVs do you have?",
                        "How does Digital KYC & booking work?",
                        "What payment methods are accepted?"
                    )
                    items(suggestions) { suggestion ->
                        SuggestionChip(
                            onClick = { viewModel.sendMessage(suggestion) },
                            label = { Text(suggestion, style = MaterialTheme.typography.bodySmall) }
                        )
                    }
                }
            }

            Surface(tonalElevation = 4.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = viewModel.inputText,
                        onValueChange = { viewModel.updateInput(it) },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Ask Rent2Ride AI...") },
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 4
                    )
                    FilledIconButton(
                        onClick = { viewModel.sendMessage() },
                        enabled = viewModel.inputText.isNotBlank() && !viewModel.isLoading
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, "Send")
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!message.isUser) {
            Icon(Icons.Outlined.SmartToy, null, modifier = Modifier.size(30.dp).padding(top = 4.dp), tint = RoyalBlue)
            Spacer(Modifier.width(8.dp))
        }
        Box(
            modifier = Modifier
                .widthIn(max = 310.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 16.dp, topEnd = 16.dp,
                        bottomStart = if (message.isUser) 16.dp else 4.dp,
                        bottomEnd = if (message.isUser) 4.dp else 16.dp
                    )
                )
                .background(if (message.isUser) RoyalBlue else MaterialTheme.colorScheme.secondaryContainer)
                .padding(12.dp)
        ) {
            if (message.isLoading) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Text("Thinking...", style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (message.isUser) Color.White else MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}
