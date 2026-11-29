package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.CampusUiState
import com.example.model.CommunityPost
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.White

@Composable
fun CommunityHubScreen(
    state: CampusUiState,
    onSelectChannel: (String) -> Unit,
    onToggleChannelMode: (String) -> Unit,
    onLikePost: (String) -> Unit,
    onRsvpPost: (String) -> Unit,
    onAddComment: (String, String) -> Unit,
    onCreatePost: (String, String, String, String) -> Unit,
) {
    val staff = state.currentRole.isStaff
    val activeChannel = state.channels.find { it.id == state.activeChannelId } ?: state.channels.first()
    val posts = state.posts.filter { it.channelId == activeChannel.id }
    val canPost = staff || !activeChannel.announcementOnly
    var showNewPost by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.channels.forEach { ch ->
                    val count = state.posts.count { it.channelId == ch.id }
                    FilterChip(
                        selected = ch.id == activeChannel.id,
                        onClick = { onSelectChannel(ch.id) },
                        label = { Text("#${ch.name} ($count)") },
                    )
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("#${activeChannel.name}", style = MaterialTheme.typography.titleMedium)
                        Surface(shape = CircleShape, color = if (activeChannel.announcementOnly) RoseContainer else EmeraldContainer) {
                            Text(
                                if (activeChannel.announcementOnly) "Announcement-Only" else "Open Discussion",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (activeChannel.announcementOnly) RoseAccent else EmeraldAccent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Text(activeChannel.description, style = MaterialTheme.typography.bodySmall, color = Slate500)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (staff) {
                            OutlinedButton(onClick = { onToggleChannelMode(activeChannel.id) }, shape = RoundedCornerShape(12.dp)) {
                                Icon(if (activeChannel.announcementOnly) Icons.Filled.LockOpen else Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (activeChannel.announcementOnly) "Unlock" else "Lock")
                            }
                        }
                        if (canPost) {
                            Button(onClick = { showNewPost = true }, shape = RoundedCornerShape(12.dp)) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("New Post")
                            }
                        }
                    }
                }
            }
        }

        items(posts, key = { it.id }) { post ->
            CommunityPostCard(
                post = post,
                canReply = canPost,
                onLike = { onLikePost(post.id) },
                onRsvp = { onRsvpPost(post.id) },
                onAddComment = { txt -> onAddComment(post.id, txt) },
            )
        }
    }

    if (showNewPost) {
        NewPostDialog(
            onDismiss = { showNewPost = false },
            onPublish = { tag, title, body ->
                onCreatePost(activeChannel.id, tag, title, body)
                showNewPost = false
            },
        )
    }
}

@Composable
fun MyPostsScreen(
    state: CampusUiState,
    onLikePost: (String) -> Unit,
    onRsvpPost: (String) -> Unit,
    onAddComment: (String, String) -> Unit,
    onCreatePost: (String, String, String, String) -> Unit,
) {
    val mine = state.posts.filter { it.author == state.currentRole.displayName }
    var showNewPost by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("My Community Posts (${mine.size})", style = MaterialTheme.typography.titleMedium)
                    Text("Posts authored by ${state.currentRole.displayName}.", style = MaterialTheme.typography.bodySmall, color = Slate500)
                }
                Button(onClick = { showNewPost = true }, shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Create")
                }
            }
        }
        if (mine.isEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                    Text("You haven't published any posts under this role yet.", style = MaterialTheme.typography.bodyMedium, color = Slate500, modifier = Modifier.fillMaxWidth().padding(24.dp))
                }
            }
        } else {
            items(mine, key = { it.id }) { post ->
                CommunityPostCard(
                    post = post,
                    canReply = true,
                    onLike = { onLikePost(post.id) },
                    onRsvp = { onRsvpPost(post.id) },
                    onAddComment = { txt -> onAddComment(post.id, txt) },
                )
            }
        }
    }

    if (showNewPost) {
        val defaultChannel = state.channels.getOrNull(1)?.id ?: state.channels.first().id
        NewPostDialog(
            onDismiss = { showNewPost = false },
            onPublish = { tag, title, body ->
                onCreatePost(defaultChannel, tag, title, body)
                showNewPost = false
            },
        )
    }
}

@Composable
private fun CommunityPostCard(
    post: CommunityPost,
    canReply: Boolean,
    onLike: () -> Unit,
    onRsvp: () -> Unit,
    onAddComment: (String) -> Unit,
) {
    var commentText by remember { mutableStateOf("") }

    Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(IndigoPrimary), contentAlignment = Alignment.Center) {
                        Text(post.avatar, style = MaterialTheme.typography.labelMedium, color = White)
                    }
                    Column {
                        Text("${post.author} · ${post.role}", style = MaterialTheme.typography.labelLarge)
                        Text(post.timestamp, style = MaterialTheme.typography.labelSmall, color = Slate500)
                    }
                }
                Surface(shape = CircleShape, color = IndigoContainer) {
                    Text(post.tag, style = MaterialTheme.typography.labelSmall, color = IndigoPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }
            Text(post.title, style = MaterialTheme.typography.titleMedium)
            Text(post.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    onClick = onLike,
                    shape = RoundedCornerShape(10.dp),
                    color = if (post.likedByMe) RoseContainer else Slate50,
                    modifier = Modifier.heightIn(min = 40.dp),
                ) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(if (post.likedByMe) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, contentDescription = "Like", tint = if (post.likedByMe) RoseAccent else Slate500, modifier = Modifier.size(16.dp))
                        Text("${post.likes}", style = MaterialTheme.typography.labelMedium, color = if (post.likedByMe) RoseAccent else Slate500)
                    }
                }
                if (post.isEvent) {
                    Surface(
                        onClick = onRsvp,
                        shape = RoundedCornerShape(10.dp),
                        color = if (post.rsvpedByMe) EmeraldAccent else EmeraldContainer,
                        modifier = Modifier.heightIn(min = 40.dp),
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Filled.EventAvailable, contentDescription = "RSVP", tint = if (post.rsvpedByMe) White else EmeraldAccent, modifier = Modifier.size(16.dp))
                            Text(if (post.rsvpedByMe) "Going (${post.rsvpCount})" else "RSVP (${post.rsvpCount})", style = MaterialTheme.typography.labelMedium, color = if (post.rsvpedByMe) White else EmeraldAccent)
                        }
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Text("${post.comments.size} Comments", style = MaterialTheme.typography.labelSmall, color = Slate500)
            }

            if (post.comments.isNotEmpty() || canReply) {
                Surface(shape = RoundedCornerShape(14.dp), color = Slate50) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        post.comments.forEach { c ->
                            Text("${c.author}: ${c.text}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (canReply) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = commentText,
                                    onValueChange = { commentText = it },
                                    placeholder = { Text("Write a comment...") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(
                                    onClick = {
                                        if (commentText.isNotBlank()) {
                                            onAddComment(commentText)
                                            commentText = ""
                                        }
                                    },
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Reply", tint = IndigoPrimary)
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
private fun NewPostDialog(onDismiss: () -> Unit, onPublish: (String, String, String) -> Unit) {
    var tag by remember { mutableStateOf("Discussion") }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Create Community Post", style = MaterialTheme.typography.titleMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Discussion", "Circular", "Exam Alert", "Event").forEach { t ->
                        FilterChip(selected = tag == t, onClick = { tag = t }, label = { Text(t) })
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Headline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Message") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = {
                            if (title.isNotBlank() && body.isNotBlank()) onPublish(tag, title, body)
                        },
                    ) { Text("Publish") }
                }
            }
        }
    }
}

@Composable
fun DirectMessagesScreen(
    state: CampusUiState,
    onSelectThread: (String) -> Unit,
    onSendMessage: (String, String) -> Unit,
) {
    val active = state.directMessages.find { it.id == state.activeDmId } ?: state.directMessages.first()
    var messageInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Thread selector
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            state.directMessages.forEach { dm ->
                FilterChip(
                    selected = dm.id == active.id,
                    onClick = { onSelectThread(dm.id) },
                    label = { Text(dm.participantName) },
                )
            }
        }

        Surface(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(IndigoPrimary), contentAlignment = Alignment.Center) {
                        Text(active.avatar, style = MaterialTheme.typography.labelMedium, color = White)
                    }
                    Column {
                        Text(active.participantName, style = MaterialTheme.typography.titleSmall)
                        Text(active.participantRole, style = MaterialTheme.typography.bodySmall, color = Slate500)
                    }
                }
                HorizontalDivider()

                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth().background(Slate50),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(active.messages) { msg ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = if (msg.senderIsMe) Arrangement.End else Arrangement.Start) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (msg.senderIsMe) IndigoPrimary else White,
                                border = if (msg.senderIsMe) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                    Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = if (msg.senderIsMe) White else MaterialTheme.colorScheme.onSurface)
                                    Text(msg.time, style = MaterialTheme.typography.labelSmall, color = if (msg.senderIsMe) White.copy(alpha = 0.75f) else Slate500, modifier = Modifier.padding(top = 4.dp))
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()
                Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = messageInput,
                        onValueChange = { messageInput = it },
                        placeholder = { Text("Type a message...") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = {
                            if (messageInput.isNotBlank()) {
                                onSendMessage(active.id, messageInput)
                                messageInput = ""
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                    ) { Text("Send") }
                }
            }
        }
    }
}
