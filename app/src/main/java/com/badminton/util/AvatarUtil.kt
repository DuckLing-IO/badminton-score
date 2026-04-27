package com.badminton.util

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.badminton.data.entity.Player
import com.badminton.ui.theme.PrimaryGreen

@Composable
fun PlayerAvatar(
    player: Player?,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val avatarUri = player?.avatarUri
    val gender = player?.gender ?: 1

    when {
        avatarUri == null -> {
            // 默认头像
            val bgColor = if (gender == 1) Color(0xFF2196F3) else Color(0xFFE91E63)
            DefaultAvatar(bgColor, size, modifier)
        }
        avatarUri.startsWith("builtin://") -> {
            val bgColor = when (avatarUri) {
                "builtin://male_1" -> Color(0xFF2196F3)
                "builtin://male_2" -> Color(0xFF009688)
                "builtin://female_1" -> Color(0xFFE91E63)
                "builtin://female_2" -> Color(0xFF9C27B0)
                else -> if (gender == 1) Color(0xFF2196F3) else Color(0xFFE91E63)
            }
            DefaultAvatar(bgColor, size, modifier)
        }
        avatarUri.startsWith("file://") || avatarUri.startsWith("content://") -> {
            AsyncImage(
                model = avatarUri,
                contentDescription = player?.name,
                modifier = modifier
                    .size(size)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
        else -> {
            val bgColor = if (gender == 1) Color(0xFF2196F3) else Color(0xFFE91E63)
            DefaultAvatar(bgColor, size, modifier)
        }
    }
}

@Composable
private fun DefaultAvatar(bgColor: Color, size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(size * 0.6f)
        )
    }
}

@Composable
fun InitialsAvatar(
    name: String,
    size: Dp,
    modifier: Modifier = Modifier,
    bgColor: Color = PrimaryGreen
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name.take(1),
            color = Color.White,
            fontSize = (size.value * 0.4f).sp
        )
    }
}
