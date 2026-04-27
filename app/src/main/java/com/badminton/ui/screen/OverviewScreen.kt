package com.badminton.ui.screen

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.badminton.BadmintonApp
import com.badminton.MatchDetailActivity
import com.badminton.data.entity.MatchWithDetails
import com.badminton.ui.theme.LossColor
import com.badminton.ui.theme.PrimaryGreen
import com.badminton.ui.theme.WinColor
import com.badminton.ui.viewmodel.OverviewViewModel
import com.badminton.util.PlayerAvatar
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun OverviewScreen() {
    val context = LocalContext.current
    val repository = BadmintonApp.getApp(context).repository
    val viewModel: OverviewViewModel = viewModel(factory = OverviewViewModel.Factory(repository))
    val allPlayers by viewModel.allPlayers.collectAsState(initial = emptyList())

    var showDeleteConfirm by remember { mutableStateOf(false) }

    val tabs = listOf("日", "周", "月", "年")

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 顶部标签栏
            TabRow(selectedTabIndex = viewModel.selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = viewModel.selectedTab == index,
                        onClick = { viewModel.selectTab(index) },
                        text = { Text(title, fontSize = 16.sp) }
                    )
                }
            }

            // 滚动内容
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                // 统计卡片
                item { StatsCards(stats = viewModel.stats) }

                // 胜率曲线图
                item {
                    Text(
                        text = "胜率变化",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
                    )
                    if (viewModel.chartData.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("该时段暂无数据", color = Color.Gray)
                        }
                    } else {
                        WinRateChart(data = viewModel.chartData)
                    }
                }

                // 球友筛选
                item {
                    PlayerFilter(
                        players = allPlayers,
                        selectedId = viewModel.selectedPlayerId,
                        onSelect = { viewModel.selectPlayer(it) }
                    )
                }

                // 列表头部
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "历史比赛记录",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        if (viewModel.selectedMatchIds.isNotEmpty()) {
                            TextButton(onClick = { viewModel.clearSelection() }) {
                                Text("取消选择", fontSize = 14.sp)
                            }
                        }
                    }
                }

                // 比赛列表
                items(viewModel.currentMatches, key = { it.match.id }) { match ->
                    MatchListItem(
                        match = match,
                        isSelected = viewModel.selectedMatchIds.contains(match.match.id),
                        onToggle = { viewModel.toggleMatchSelection(match.match.id) },
                        onClick = {
                            val intent = Intent(context, MatchDetailActivity::class.java).apply {
                                putExtra("matchId", match.match.id)
                            }
                            context.startActivity(intent)
                        }
                    )
                }

                // 底部留白，防止浮动按钮遮挡
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }

        // 批量删除浮动按钮
        if (viewModel.selectedMatchIds.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Button(
                    onClick = { showDeleteConfirm = true },
                    colors = ButtonDefaults.buttonColors(containerColor = LossColor),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("删除 ${viewModel.selectedMatchIds.size} 场", fontSize = 16.sp)
                }
            }
        }
    }

    // 删除确认弹窗
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("确认删除") },
            text = { Text("确定删除选中的 ${viewModel.selectedMatchIds.size} 场比赛记录吗？此操作不可恢复。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteSelected()
                        showDeleteConfirm = false
                    }
                ) {
                    Text("删除", color = LossColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun StatsCards(stats: OverviewViewModel.MatchStats) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(label = "总场次", value = stats.total.toString())
            StatItem(label = "胜场", value = stats.wins.toString(), color = WinColor)
            StatItem(label = "负场", value = stats.losses.toString(), color = LossColor)
            StatItem(
                label = "胜率",
                value = if (stats.total > 0) "${String.format("%.1f", stats.rate)}%" else "--",
                color = PrimaryGreen
            )
        }
    }
}

@Composable
private fun StatItem(label: String, value: String, color: Color = Color.Black) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = color
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.Gray
        )
    }
}

@Composable
private fun WinRateChart(data: List<OverviewViewModel.WinRatePoint>) {
    AndroidView(
        factory = { ctx ->
            LineChart(ctx).apply {
                layoutParams = android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    500
                )
                description.isEnabled = false
                legend.isEnabled = false
                setTouchEnabled(true)
                setDrawGridBackground(false)
                xAxis.position = XAxis.XAxisPosition.BOTTOM
                xAxis.granularity = 1f
                xAxis.setDrawGridLines(false)
                axisRight.isEnabled = false
                axisLeft.axisMaximum = 100f
                axisLeft.axisMinimum = 0f
                axisLeft.setDrawGridLines(true)
            }
        },
        update = { chart ->
            val entries = data.mapIndexed { index, point ->
                Entry(index.toFloat(), point.winRate)
            }
            val dataSet = LineDataSet(entries, "胜率").apply {
                color = android.graphics.Color.parseColor("#4CAF50")
                setCircleColor(android.graphics.Color.parseColor("#4CAF50"))
                setDrawCircles(true)
                setDrawValues(false)
                lineWidth = 2.5f
                circleRadius = 4f
            }
            chart.xAxis.valueFormatter = object : ValueFormatter() {
                override fun getAxisLabel(value: Float, axis: com.github.mikephil.charting.components.AxisBase?): String {
                    return data.getOrNull(value.toInt())?.label ?: ""
                }
            }
            chart.data = LineData(dataSet)
            chart.invalidate()
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .padding(horizontal = 8.dp)
    )
}

@Composable
private fun PlayerFilter(
    players: List<com.badminton.data.entity.Player>,
    selectedId: Long?,
    onSelect: (Long?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedName = players.find { it.id == selectedId }?.name ?: "全部球友"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("筛选球友：$selectedName")
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("全部球友") },
                onClick = { onSelect(null); expanded = false }
            )
            players.forEach { player ->
                DropdownMenuItem(
                    text = { Text(player.name) },
                    onClick = { onSelect(player.id); expanded = false },
                    leadingIcon = { PlayerAvatar(player = player, size = 24.dp) }
                )
            }
        }
    }
}

@Composable
private fun MatchListItem(
    match: MatchWithDetails,
    isSelected: Boolean,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onToggle() }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onClick)
            ) {
                Text(
                    text = formatDateShort(match.match.matchDate),
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "我",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    if (match.match.matchType == 1 && match.teammate != null) {
                        Text(
                            text = "+${match.teammate.name}",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }
                    Text(
                        text = "  ${match.match.mySetWins}:${match.match.opponentSetWins}  ",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = PrimaryGreen
                    )
                    Text(
                        text = match.opponent1?.name ?: "对手",
                        fontSize = 15.sp
                    )
                    if (match.match.matchType == 1 && match.opponent2 != null) {
                        Text(
                            text = "+${match.opponent2.name}",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
            Text(
                text = if (match.match.isWin) "胜" else "负",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = if (match.match.isWin) WinColor else LossColor,
                modifier = Modifier.padding(end = 8.dp)
            )
        }
    }
}

private fun formatDateShort(timestamp: Long): String {
    val date = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDateTime()
    return DateTimeFormatter.ofPattern("MM-dd HH:mm").format(date)
}
