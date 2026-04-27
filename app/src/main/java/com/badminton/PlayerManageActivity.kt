package com.badminton

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.badminton.data.entity.Player
import com.badminton.ui.theme.BadmintonTheme
import com.badminton.ui.theme.PrimaryGreen
import com.badminton.ui.viewmodel.PlayerManageViewModel
import com.badminton.util.PlayerAvatar
import java.io.File

class PlayerManageActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BadmintonTheme {
                PlayerManageScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerManageScreen() {
    val context = LocalContext.current
    val repository = BadmintonApp.getApp(context).repository
    val viewModel: PlayerManageViewModel = viewModel(factory = PlayerManageViewModel.Factory(repository))
    val players by viewModel.players.collectAsState(initial = emptyList())

    var showDialog by remember { mutableStateOf(false) }
    var editingPlayer by remember { mutableStateOf<Player?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("球友管理") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryGreen,
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingPlayer = null
                    showDialog = true
                },
                containerColor = PrimaryGreen
            ) {
                Icon(Icons.Default.Add, contentDescription = "新增", tint = Color.White)
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (players.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("暂无球友，点击右下角添加", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(players, key = { it.id }) { player ->
                        PlayerCard(
                            player = player,
                            onEdit = {
                                editingPlayer = player
                                showDialog = true
                            },
                            onDelete = {
                                viewModel.deletePlayer(
                                    player,
                                    onSuccess = {},
                                    onError = { errorMessage = it }
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        PlayerEditDialog(
            player = editingPlayer,
            onDismiss = { showDialog = false },
            onConfirm = { name, gender, avatarUri ->
                if (editingPlayer == null) {
                    viewModel.addPlayer(name, gender, avatarUri)
                } else {
                    viewModel.updatePlayer(editingPlayer!!.copy(name = name, gender = gender, avatarUri = avatarUri))
                }
                showDialog = false
            }
        )
    }

    if (errorMessage != null) {
        AlertDialog(
            onDismissRequest = { errorMessage = null },
            title = { Text("提示") },
            text = { Text(errorMessage!!) },
            confirmButton = {
                TextButton(onClick = { errorMessage = null }) { Text("确定") }
            }
        )
    }
}

@Composable
private fun PlayerCard(
    player: Player,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlayerAvatar(player = player, size = 48.dp)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(player.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    if (player.gender == 1) "男" else "女",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "编辑", tint = PrimaryGreen)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "删除", tint = Color.Red)
            }
        }
    }
}

@Composable
private fun PlayerEditDialog(
    player: Player?,
    onDismiss: () -> Unit,
    onConfirm: (String, Int, String?) -> Unit
) {
    var name by remember { mutableStateOf(player?.name ?: "") }
    var gender by remember { mutableIntStateOf(player?.gender ?: 1) }
    var avatarUri by remember { mutableStateOf(player?.avatarUri) }
    var showAvatarPicker by remember { mutableStateOf(false) }

    LaunchedEffect(player) {
        name = player?.name ?: ""
        gender = player?.gender ?: 1
        avatarUri = player?.avatarUri
    }

    val context = LocalContext.current
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val copied = copyAvatarToApp(context, it)
            avatarUri = copied
            showAvatarPicker = false
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (player == null) "新增球友" else "编辑球友") },
        text = {
            Column {
                // 头像
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .clickable { showAvatarPicker = true }
                    ) {
                        PlayerAvatar(
                            player = Player(id = 0, name = name, gender = gender, avatarUri = avatarUri),
                            size = 64.dp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("姓名") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = gender == 1, onClick = { gender = 1 })
                    Text("男", modifier = Modifier.clickable { gender = 1 })
                    Spacer(modifier = Modifier.width(16.dp))
                    RadioButton(selected = gender == 0, onClick = { gender = 0 })
                    Text("女", modifier = Modifier.clickable { gender = 0 })
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name, gender, avatarUri) },
                enabled = name.isNotBlank()
            ) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )

    if (showAvatarPicker) {
        AlertDialog(
            onDismissRequest = { showAvatarPicker = false },
            title = { Text("选择头像") },
            text = {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf(
                            "builtin://male_1" to 1,
                            "builtin://male_2" to 1,
                            "builtin://female_1" to 0,
                            "builtin://female_2" to 0
                        ).forEach { (uri, g) ->
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        avatarUri = uri
                                        gender = g
                                        showAvatarPicker = false
                                    }
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                PlayerAvatar(
                                    player = Player(id = 0, name = "", gender = g, avatarUri = uri),
                                    size = 40.dp
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { imagePicker.launch("image/*") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                    ) { Text("从相册选择") }
                }
            },
            confirmButton = {}
        )
    }
}

private fun copyAvatarToApp(context: android.content.Context, uri: Uri): String {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val avatarDir = File(context.filesDir, "avatars")
        avatarDir.mkdirs()
        val file = File(avatarDir, "avatar_${System.currentTimeMillis()}.jpg")
        file.outputStream().use { output ->
            inputStream?.copyTo(output)
        }
        file.absolutePath
    } catch (e: Exception) {
        uri.toString()
    }
}
