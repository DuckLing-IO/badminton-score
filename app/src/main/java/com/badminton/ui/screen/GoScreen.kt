package com.badminton.ui.screen

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.badminton.MatchSetupActivity
import com.badminton.ui.theme.PrimaryGreen
import com.badminton.ui.theme.SecondaryTeal

@Composable
fun GoScreen() {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // 实时一分一记
        BigModeButton(
            icon = Icons.Default.PlayArrow,
            title = "实时一分一记",
            subtitle = "比赛现场，点按记分",
            buttonColor = PrimaryGreen,
            onClick = {
                val intent = Intent(context, MatchSetupActivity::class.java).apply {
                    putExtra("mode", 0)
                }
                context.startActivity(intent)
            }
        )

        Spacer(modifier = Modifier.height(40.dp))

        // 赛后单场录入
        BigModeButton(
            icon = Icons.Default.Edit,
            title = "赛后单场录入",
            subtitle = "比赛结束，补录比分",
            buttonColor = SecondaryTeal,
            onClick = {
                val intent = Intent(context, MatchSetupActivity::class.java).apply {
                    putExtra("mode", 1)
                }
                context.startActivity(intent)
            }
        )
    }
}

@Composable
private fun BigModeButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    buttonColor: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(containerColor = buttonColor)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(40.dp),
                tint = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = subtitle,
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}
