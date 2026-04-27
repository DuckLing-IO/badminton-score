package com.badminton

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.badminton.data.entity.MatchWithSets
import com.badminton.data.entity.Player
import com.badminton.ui.theme.BadmintonTheme
import com.badminton.ui.theme.LossColor
import com.badminton.ui.theme.PrimaryGreen
import com.badminton.ui.theme.WinColor
import com.badminton.ui.viewmodel.MatchDetailViewModel
import com.badminton.util.PlayerAvatar
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class MatchDetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val matchId = intent.getLongExtra("matchId", -1L)
        setContent {
            BadmintonTheme {
                MatchDetailScreen(matchId = matchId)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailScreen(matchId: Long) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val repository = BadmintonApp.getApp(context).repository
    val viewModel: MatchDetailViewModel = viewModel(
        factory = MatchDetailViewModel.Factory(repository, matchId)
    )
    val data = viewModel.matchWithSets

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("比赛详情") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryGreen,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (data == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryGreen)
                }
            } else {
                MatchDetailContent(data)
            }
        }
    }
}

@Composable
private fun MatchDetailContent(data: MatchWithSets) {
    val match = data.match
    val sets = data.sets

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // 比赛信息头部
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = formatDate(match.matchDate),
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "我",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    if (match.matchType == 1) {
                        Text(
                            text = " + 队友",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "VS",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = PrimaryGreen
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "对手",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${match.mySetWins} : ${match.opponentSetWins}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = if (match.isWin) WinColor else LossColor
                )
                Text(
                    text = if (match.isWin) "胜" else "负",
                    fontSize = 16.sp,
                    color = if (match.isWin) WinColor else LossColor,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "小局明细",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(sets) { set ->
                SetItemCard(set)
            }
        }
    }
}

@Composable
private fun SetItemCard(set: com.badminton.data.entity.SetRecord) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "第${set.setNumber}局",
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp
            )
            Text(
                text = "${set.myScore} : ${set.opponentScore}",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
            Text(
                text = if (set.isWin) "胜" else "负",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = if (set.isWin) WinColor else LossColor
            )
        }
    }
}

private fun formatDate(timestamp: Long): String {
    val date = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDateTime()
    return DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH:mm").format(date)
}
