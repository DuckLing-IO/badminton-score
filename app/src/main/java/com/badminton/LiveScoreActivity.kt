package com.badminton

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.badminton.data.entity.MatchRecord
import com.badminton.data.entity.SetRecord
import com.badminton.ui.theme.AccentOrange
import com.badminton.ui.theme.BadmintonTheme
import com.badminton.ui.theme.PrimaryGreen
import kotlinx.coroutines.launch

class LiveScoreActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val matchType = intent.getIntExtra("matchType", 0)
        val totalSets = intent.getIntExtra("totalSets", 3)
        val targetScore = intent.getIntExtra("targetScore", 21)
        val teammateId = intent.getLongExtra("teammateId", -1L).takeIf { it != -1L }
        val opponent1Id = intent.getLongExtra("opponent1Id", -1L).takeIf { it != -1L } ?: 0L
        val opponent2Id = intent.getLongExtra("opponent2Id", -1L).takeIf { it != -1L }

        setContent {
            BadmintonTheme {
                LiveScoreScreen(
                    matchType = matchType,
                    totalSets = totalSets,
                    targetScore = targetScore,
                    teammateId = teammateId,
                    opponent1Id = opponent1Id,
                    opponent2Id = opponent2Id
                )
            }
        }
    }
}

data class ScoreState(
    val myScore: Int,
    val opponentScore: Int,
    val mySetWins: Int,
    val opponentSetWins: Int,
    val currentSet: Int,
    val finishedSets: List<SetRecord>
)

@Composable
fun LiveScoreScreen(
    matchType: Int,
    totalSets: Int,
    targetScore: Int,
    teammateId: Long?,
    opponent1Id: Long,
    opponent2Id: Long?
) {
    val context = LocalContext.current
    val repository = BadmintonApp.getApp(context).repository
    val scope = rememberCoroutineScope()

    var myScore by remember { mutableIntStateOf(0) }
    var opponentScore by remember { mutableIntStateOf(0) }
    var mySetWins by remember { mutableIntStateOf(0) }
    var opponentSetWins by remember { mutableIntStateOf(0) }
    var currentSet by remember { mutableIntStateOf(1) }
    var finishedSets by remember { mutableStateOf<List<SetRecord>>(emptyList()) }
    var isMatchOver by remember { mutableStateOf(false) }
    var showEndDialog by remember { mutableStateOf(false) }
    var showGiveUpDialog by remember { mutableStateOf(false) }

    val undoStack = remember { mutableStateListOf<ScoreState>() }

    var opponent1Name by remember { mutableStateOf("对手") }
    var opponent2Name by remember { mutableStateOf("对手2") }
    var teammateName by remember { mutableStateOf("队友") }

    LaunchedEffect(Unit) {
        repository.getPlayerById(opponent1Id)?.let { opponent1Name = it.name }
        opponent2Id?.let { repository.getPlayerById(it)?.let { opponent2Name = it.name } }
        teammateId?.let { repository.getPlayerById(it)?.let { teammateName = it.name } }
    }

    val capScore = targetScore + 9

    fun isSetFinished(my: Int, op: Int): Pair<Boolean, Boolean> {
        if (my >= capScore) return true to false
        if (op >= capScore) return false to true
        if (my >= targetScore && my - op >= 2) return true to false
        if (op >= targetScore && op - my >= 2) return false to true
        return false to false
    }

    fun checkSetEnd() {
        val (myWin, opWin) = isSetFinished(myScore, opponentScore)
        if (!myWin && !opWin) return

        val setRecord = SetRecord(
            matchId = 0,
            setNumber = currentSet,
            myScore = myScore,
            opponentScore = opponentScore,
            isWin = myWin
        )
        val newFinished = finishedSets + setRecord
        finishedSets = newFinished
        if (myWin) mySetWins++ else opponentSetWins++

        val half = totalSets / 2 + 1
        if (mySetWins >= half || opponentSetWins >= half) {
            isMatchOver = true
            saveMatch(repository, scope, context, matchType, totalSets, targetScore, teammateId, opponent1Id, opponent2Id, mySetWins, opponentSetWins, newFinished)
        } else {
            currentSet++
            myScore = 0
            opponentScore = 0
        }
    }

    fun addMyScore() {
        if (isMatchOver) return
        undoStack.add(ScoreState(myScore, opponentScore, mySetWins, opponentSetWins, currentSet, finishedSets.toList()))
        myScore++
        checkSetEnd()
    }

    fun addOpponentScore() {
        if (isMatchOver) return
        undoStack.add(ScoreState(myScore, opponentScore, mySetWins, opponentSetWins, currentSet, finishedSets.toList()))
        opponentScore++
        checkSetEnd()
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        val last = undoStack.removeAt(undoStack.size - 1)
        myScore = last.myScore
        opponentScore = last.opponentScore
        mySetWins = last.mySetWins
        opponentSetWins = last.opponentSetWins
        currentSet = last.currentSet
        finishedSets = last.finishedSets.toMutableList()
        isMatchOver = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 左右记分区域
        Row(modifier = Modifier.fillMaxSize().padding(top = 64.dp)) {
            // 左侧：我方
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(Color(0xFFE8F5E9))
                    .clickable { addMyScore() },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("我方", fontSize = 28.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                    if (matchType == 1) {
                        Text(teammateName, fontSize = 18.sp, color = Color.DarkGray)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "$myScore",
                        fontSize = 140.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                    if (isMatchOver) {
                        Text(
                            text = if (mySetWins > opponentSetWins) "胜" else "负",
                            fontSize = 32.sp,
                            color = if (mySetWins > opponentSetWins) PrimaryGreen else Color.Red,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 右侧：对方
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(Color(0xFFFFF3E0))
                    .clickable { addOpponentScore() },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("对方", fontSize = 28.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                    Text(opponent1Name, fontSize = 18.sp, color = Color.DarkGray)
                    if (matchType == 1) {
                        Text(opponent2Name, fontSize = 18.sp, color = Color.DarkGray)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "$opponentScore",
                        fontSize = 140.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentOrange
                    )
                    if (isMatchOver) {
                        Text(
                            text = if (opponentSetWins > mySetWins) "胜" else "负",
                            fontSize = 32.sp,
                            color = if (opponentSetWins > mySetWins) Color.Red else PrimaryGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 顶部信息栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(Color.White)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                onClick = { undo() },
                enabled = undoStack.isNotEmpty() && !isMatchOver
            ) {
                Text("撤回", fontSize = 16.sp, color = if (undoStack.isNotEmpty()) PrimaryGreen else Color.Gray)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("第 ${currentSet} 局", fontSize = 14.sp, color = Color.Gray)
                Text(
                    "$mySetWins : $opponentSetWins",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            TextButton(onClick = { showEndDialog = true }) {
                Text("结束比赛", fontSize = 16.sp, color = Color.Red)
            }
        }

        // 返回拦截提示
        if (showGiveUpDialog) {
            AlertDialog(
                onDismissRequest = { showGiveUpDialog = false },
                title = { Text("确认放弃？") },
                text = { Text("当前比赛尚未保存，确定要放弃吗？") },
                confirmButton = {
                    TextButton(onClick = { (context as? Activity)?.finish() }) {
                        Text("放弃", color = Color.Red)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showGiveUpDialog = false }) { Text("继续比赛") }
                }
            )
        }
    }

    // 手动结束确认
    if (showEndDialog) {
        AlertDialog(
            onDismissRequest = { showEndDialog = false },
            title = { Text("结束比赛") },
            text = { Text("确定要结束当前比赛吗？当前未打完的局将不会被记录。") },
            confirmButton = {
                TextButton(onClick = {
                    showEndDialog = false
                    isMatchOver = true
                    saveMatch(repository, scope, context, matchType, totalSets, targetScore, teammateId, opponent1Id, opponent2Id, mySetWins, opponentSetWins, finishedSets)
                }) {
                    Text("确定结束", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndDialog = false }) { Text("取消") }
            }
        )
    }

    // 比赛结束弹窗
    if (isMatchOver) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("比赛结束") },
            text = {
                Text(
                    "最终比分 $mySetWins : $opponentSetWins，${if (mySetWins > opponentSetWins) "你赢了！" else "你输了。"}"
                )
            },
            confirmButton = {
                TextButton(onClick = { (context as? Activity)?.finish() }) {
                    Text("确定")
                }
            }
        )
    }
}

private fun saveMatch(
    repository: com.badminton.data.repository.BadmintonRepository,
    scope: kotlinx.coroutines.CoroutineScope,
    context: android.content.Context,
    matchType: Int,
    totalSets: Int,
    targetScore: Int,
    teammateId: Long?,
    opponent1Id: Long,
    opponent2Id: Long?,
    mySetWins: Int,
    opponentSetWins: Int,
    finishedSets: List<SetRecord>
) {
    scope.launch {
        val match = MatchRecord(
            matchType = matchType,
            mode = 0,
            totalSets = totalSets,
            targetScore = targetScore,
            teammateId = teammateId,
            opponent1Id = opponent1Id,
            opponent2Id = opponent2Id,
            mySetWins = mySetWins,
            opponentSetWins = opponentSetWins,
            isWin = mySetWins > opponentSetWins,
            matchDate = System.currentTimeMillis()
        )
        repository.saveMatchWithSets(match, finishedSets)
    }
}
