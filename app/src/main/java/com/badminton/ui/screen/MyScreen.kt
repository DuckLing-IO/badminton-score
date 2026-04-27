package com.badminton.ui.screen

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.badminton.BadmintonApp
import com.badminton.PlayerManageActivity
import com.badminton.ui.theme.PrimaryGreen
import com.badminton.ui.viewmodel.MyViewModel
import com.badminton.util.PlayerAvatar
import java.io.File

@Composable
fun MyScreen() {
    val context = LocalContext.current
    val repository = BadmintonApp.getApp(context).repository
    val viewModel: MyViewModel = viewModel(factory = MyViewModel.Factory(repository))
    val me = viewModel.me

    var name by remember { mutableStateOf("") }
    var gender by remember { mutableIntStateOf(1) }
    var avatarUri by remember { mutableStateOf<String?>(null) }
    var showAvatarPicker by remember { mutableStateOf(false) }
    var hasChanges by remember { mutableStateOf(false) }

    LaunchedEffect(me) {
        me?.let {
            name = it.name
            gender = it.gender
            avatarUri = it.avatarUri
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val copiedPath = copyAvatarToApp(context, it)
            avatarUri = copiedPath
            hasChanges = true
            showAvatarPicker = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // 头像区域
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .clickable { showAvatarPicker = true }
                ) {
                    PlayerAvatar(
                        player = me?.copy(avatarUri = avatarUri, gender = gender),
                        size = 100.dp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "点击更换头像",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 昵称
        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                hasChanges = true
            },
            label = { Text("昵称") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 性别
        Text(text = "性别", fontWeight = FontWeight.Medium, fontSize = 16.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = gender == 1,
                onClick = {
                    gender = 1
                    hasChanges = true
                }
            )
            Text("男", modifier = Modifier.clickable { gender = 1; hasChanges = true })
            Spacer(modifier = Modifier.width(16.dp))
            RadioButton(
                selected = gender == 0,
                onClick = {
                    gender = 0
                    hasChanges = true
                }
            )
            Text("女", modifier = Modifier.clickable { gender = 0; hasChanges = true })
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 保存按钮
        Button(
            onClick = {
                viewModel.updateMe(name, gender, avatarUri)
                hasChanges = false
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = hasChanges && name.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
        ) {
            Text("保存修改", fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 球友管理入口
        OutlinedButton(
            onClick = {
                context.startActivity(Intent(context, PlayerManageActivity::class.java))
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("球友管理", fontSize = 16.sp)
        }
    }

    // 头像选择弹窗
    if (showAvatarPicker) {
        AlertDialog(
            onDismissRequest = { showAvatarPicker = false },
            title = { Text("选择头像") },
            text = {
                Column {
                    Text("内置头像", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        BuiltInAvatarOption(
                            uri = "builtin://male_1",
                            gender = 1,
                            isSelected = avatarUri == "builtin://male_1",
                            onClick = { avatarUri = "builtin://male_1"; gender = 1; hasChanges = true; showAvatarPicker = false }
                        )
                        BuiltInAvatarOption(
                            uri = "builtin://male_2",
                            gender = 1,
                            isSelected = avatarUri == "builtin://male_2",
                            onClick = { avatarUri = "builtin://male_2"; gender = 1; hasChanges = true; showAvatarPicker = false }
                        )
                        BuiltInAvatarOption(
                            uri = "builtin://female_1",
                            gender = 0,
                            isSelected = avatarUri == "builtin://female_1",
                            onClick = { avatarUri = "builtin://female_1"; gender = 0; hasChanges = true; showAvatarPicker = false }
                        )
                        BuiltInAvatarOption(
                            uri = "builtin://female_2",
                            gender = 0,
                            isSelected = avatarUri == "builtin://female_2",
                            onClick = { avatarUri = "builtin://female_2"; gender = 0; hasChanges = true; showAvatarPicker = false }
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { imagePicker.launch("image/*") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                    ) {
                        Text("从相册选择")
                    }
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
private fun BuiltInAvatarOption(
    uri: String,
    gender: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(if (isSelected) PrimaryGreen.copy(alpha = 0.2f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        PlayerAvatar(
            player = com.badminton.data.entity.Player(
                id = 0,
                name = "",
                gender = gender,
                avatarUri = uri
            ),
            size = 48.dp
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
