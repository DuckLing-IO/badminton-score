package com.badminton

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.badminton.data.entity.MatchRecord
import com.badminton.data.entity.SetRecord
import com.badminton.ui.theme.BadmintonTheme
import com.badminton.ui.theme.PrimaryGreen
import kotlinx.coroutines.launch

class PostMatchEntryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val matchType = intent.getIntExtra("matchType", 0)
        val totalSets = intent.getIntExtra("totalSets", 3)
        val teammateId = intent.getLongExtra("teammateId", -1L).takeIf { it != -1L }
        val opponent1Id = intent.getLongExtra("opponent1Id", -1L).takeIf { it != -1L } ?: 0L
        val opponent2Id = intent.getLongExtra("opponent2Id", -1L).takeIf { it != -1L }

        setContent {
            BadmintonTheme {
                PostMatchEntryScreen(
                    matchType = matchType,
                    totalSets = totalSets,
                    teammateId = teammateId,
                    opponent1Id = opponent1Id,
                    opponent2Id = opponent2Id
                )
            }
        }
    }
}

data class EditableSet(
    val setNumber: Int,
    val myScore: String,
    val opponentScore: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostMatchEntryScreen(
    matchType: Int,
    totalSets: Int,
    teammateId: Long?,
    opponent1Id: Long,
    opponent2Id: Long?
) {
    val context = LocalContext.current
    val repository = BadmintonApp.getApp(context).repository
    val scope = rememberCoroutineScope()

    var opponent1Name by remember { mutableStateOf("对手") }
    var opponent2Name by remember { mutableStateOf("对手2") }
    var teammateName by remember { mutableStateOf("队友") }

    LaunchedEffect(Unit) {
        repository.getPlayerById(opponent1Id)?.let { opponent1Name = it.name }
        opponent2Id?.let { repository.getPlayerById(it)?.let { opponent2Name = it.name } }
        teammateId?.let { repository.getPlayerById(it)?.let { teammateName = it.name } }
    }

    val sets = remember {
        mutableStateListOf<EditableSet>().apply {
            repeat(totalSets) {
                add(EditableSet(it + 1, "", ""))
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("赛后录入") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryGreen,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            // 对阵信息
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
                        text = "我${if (matchType == 1) " + $teammateName" else ""}  VS  $opponent1Name${if (matchType == 1) " + $opponent2Name" else ""}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 列表头
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("局数", modifier = Modifier.width(60.dp), fontWeight = FontWeight.Medium)
                Text("我方得分", modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                Text("对方得分", modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
            }

            // 逐局输入列表（使用 Column + forEachIndexed 确保状态正确更新）
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                sets.forEachIndexed { index, set ->
                    SetInputRow(
                        set = set,
                        onMyChange = { sets[index] = set.copy(myScore = it) },
                        onOpChange = { sets[index] = set.copy(opponentScore = it) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 底部按钮
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        sets.add(EditableSet(sets.size + 1, "", ""))
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("添加一局")
                }
                OutlinedButton(
                    onClick = {
                        if (sets.size > 1) sets.removeAt(sets.size - 1)
                    },
                    modifier = Modifier.weight(1f),
                    enabled = sets.size > 1
                ) {
                    Text("删除末局")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val setRecords = sets.mapNotNull { set ->
                        val my = set.myScore.toIntOrNull() ?: return@mapNotNull null
                        val op = set.opponentScore.toIntOrNull() ?: return@mapNotNull null
                        SetRecord(
                            matchId = 0,
                            setNumber = set.setNumber,
                            myScore = my,
                            opponentScore = op,
                            isWin = my > op
                        )
                    }
                    if (setRecords.isEmpty()) return@Button

                    val myWins = setRecords.count { it.isWin }
                    val opWins = setRecords.size - myWins

                    val match = MatchRecord(
                        matchType = matchType,
                        mode = 1,
                        totalSets = totalSets,
                        targetScore = null,
                        teammateId = teammateId,
                        opponent1Id = opponent1Id,
                        opponent2Id = opponent2Id,
                        mySetWins = myWins,
                        opponentSetWins = opWins,
                        isWin = myWins > opWins,
                        matchDate = System.currentTimeMillis()
                    )

                    scope.launch {
                        repository.saveMatchWithSets(match, setRecords)
                        (context as? Activity)?.finish()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text("保存比赛", fontSize = 18.sp, modifier = Modifier.padding(vertical = 4.dp))
            }
        }
    }
}

@Composable
private fun SetInputRow(
    set: EditableSet,
    onMyChange: (String) -> Unit,
    onOpChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "第${set.setNumber}局",
                modifier = Modifier.width(60.dp),
                fontWeight = FontWeight.Medium
            )
            OutlinedTextField(
                value = set.myScore,
                onValueChange = {
                    if (it.isEmpty() || it.toIntOrNull() != null) onMyChange(it)
                },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                label = { Text("我方") }
            )
            Spacer(modifier = Modifier.width(12.dp))
            OutlinedTextField(
                value = set.opponentScore,
                onValueChange = {
                    if (it.isEmpty() || it.toIntOrNull() != null) onOpChange(it)
                },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                label = { Text("对方") }
            )
        }
    }
}
