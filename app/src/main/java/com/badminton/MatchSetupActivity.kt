@file:OptIn(ExperimentalMaterial3Api::class)

package com.badminton

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.badminton.data.entity.Player
import com.badminton.ui.theme.BadmintonTheme
import com.badminton.ui.theme.PrimaryGreen
import com.badminton.util.PlayerAvatar

class MatchSetupActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val mode = intent.getIntExtra("mode", 0) // 0=实时, 1=赛后
        setContent {
            BadmintonTheme {
                MatchSetupScreen(mode = mode)
            }
        }
    }
}

@Composable
fun MatchSetupScreen(mode: Int) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val repository = BadmintonApp.getApp(context).repository
    val players by repository.getAllPlayers().collectAsState(initial = emptyList())

    var matchType by remember { mutableIntStateOf(0) } // 0=单打, 1=双打
    var teammateId by remember { mutableStateOf<Long?>(null) }
    var opponent1Id by remember { mutableStateOf<Long?>(null) }
    var opponent2Id by remember { mutableStateOf<Long?>(null) }
    var totalSets by remember { mutableIntStateOf(3) }
    var targetScore by remember { mutableIntStateOf(21) }

    val isLive = mode == 0
    val canStart = opponent1Id != null && (matchType == 0 || (teammateId != null && opponent2Id != null))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isLive) "实时比赛设置" else "赛后录入设置") },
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
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 步骤一：单打/双打
            SetupCard(title = "步骤一：选择模式") {
                Row(modifier = Modifier.selectableGroup()) {
                    listOf("单打" to 0, "双打" to 1).forEach { (label, value) ->
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .selectable(
                                    selected = matchType == value,
                                    onClick = {
                                        matchType = value
                                        teammateId = null
                                        opponent1Id = null
                                        opponent2Id = null
                                    },
                                    role = Role.RadioButton
                                )
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = matchType == value, onClick = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(label, fontSize = 16.sp)
                        }
                    }
                }
            }

            // 步骤二：人员选择
            SetupCard(title = "步骤二：选择人员") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (matchType == 1) {
                        PlayerSelector(
                            label = "选择队友",
                            players = players,
                            selectedId = teammateId,
                            onSelect = { teammateId = it }
                        )
                    }
                    PlayerSelector(
                        label = "选择对手",
                        players = players,
                        selectedId = opponent1Id,
                        onSelect = { opponent1Id = it }
                    )
                    if (matchType == 1) {
                        PlayerSelector(
                            label = "选择对手2",
                            players = players,
                            selectedId = opponent2Id,
                            onSelect = { opponent2Id = it }
                        )
                    }
                }
            }

            // 步骤三：总局数
            SetupCard(title = "步骤三：设置总局数") {
                Column {
                    Text("$totalSets 局", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = PrimaryGreen)
                    Slider(
                        value = totalSets.toFloat(),
                        onValueChange = { totalSets = it.toInt() },
                        valueRange = 1f..9f,
                        steps = 7,
                        colors = SliderDefaults.colors(
                            thumbColor = PrimaryGreen,
                            activeTrackColor = PrimaryGreen
                        )
                    )
                }
            }

            // 步骤四：目标分值（仅实时）
            if (isLive) {
                SetupCard(title = "步骤四：每局目标分值") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(11, 15, 21).forEach { score ->
                            FilterChip(
                                selected = targetScore == score,
                                onClick = { targetScore = score },
                                label = { Text("${score}分") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryGreen,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val intent = if (isLive) {
                        Intent(context, LiveScoreActivity::class.java)
                    } else {
                        Intent(context, PostMatchEntryActivity::class.java)
                    }
                    intent.putExtra("matchType", matchType)
                    intent.putExtra("totalSets", totalSets)
                    intent.putExtra("teammateId", teammateId ?: -1L)
                    intent.putExtra("opponent1Id", opponent1Id ?: -1L)
                    intent.putExtra("opponent2Id", opponent2Id ?: -1L)
                    if (isLive) {
                        intent.putExtra("targetScore", targetScore)
                    }
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = canStart,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text(
                    text = if (isLive) "开始比赛" else "进入录入",
                    fontSize = 18.sp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun PlayerSelector(
    label: String,
    players: List<Player>,
    selectedId: Long?,
    onSelect: (Long) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedPlayer = players.find { it.id == selectedId }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedPlayer?.name ?: "请选择",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            players.forEach { player ->
                DropdownMenuItem(
                    text = { Text(player.name) },
                    onClick = {
                        onSelect(player.id)
                        expanded = false
                    },
                    leadingIcon = {
                        PlayerAvatar(player = player, size = 24.dp)
                    }
                )
            }
        }
    }
}

@Composable
private fun SetupCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryGreen)
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}
