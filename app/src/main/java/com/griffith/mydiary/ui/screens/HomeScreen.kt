package com.griffith.mydiary.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.Edit
import androidx.compose.ui.text.style.TextAlign
import com.griffith.mydiary.data.DiaryEntry
import com.griffith.mydiary.data.Mood
import com.griffith.mydiary.ui.components.icon
import com.griffith.mydiary.sensors.ShakeToCreate
import com.griffith.mydiary.sensors.rememberTodayStepCount
import com.griffith.mydiary.sensors.loadStepGoal
import com.griffith.mydiary.ui.theme.CalmGray
import com.griffith.mydiary.ui.theme.SadRed
import com.griffith.mydiary.ui.components.MoodChip
import com.griffith.mydiary.ui.components.MetaInfo
import com.griffith.mydiary.ui.theme.HappyGreen
import com.griffith.mydiary.data.style
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
/**
 * The home screen that lists all diary entries.
 * It provides the settings button, the add FAB and shake-to-create.
 */
@Composable
fun HomeScreen(
    entries: List<DiaryEntry>,
    showTime: Boolean,
    onOpenSettings: () -> Unit,
    onAdd: () -> Unit,
    onOpenDetail: (Long) -> Unit
) {
    ShakeToCreate { onAdd() }

//  Currently selected mood; null represents "All" (unfiltered)
    var selectedMood by remember { mutableStateOf<Mood?>(null) }

// Filter entries based on the selected mood; retain all entries when selectedMood is null
    val filteredEntries =
        if (selectedMood == null) entries
        else entries.filter { it.mood == selectedMood }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "My Diary",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAdd,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add a new entry")
            }
        }
    ) { paddingValues ->
        if (entries.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                StepGoalCard(
                    modifier = Modifier.padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                    )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Write a new diary entry",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(20.dp)
                    )


                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Your diary is empty",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "Tap + or shake your phone to write your first entry.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 90.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item{
                        StepGoalCard()
                }
                item {
                    MoodOverviewCard(entries = entries)
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedMood == null,
                            onClick = { selectedMood = null },
                            label = { Text("All") }
                        )
                        Mood.entries.forEach { option ->
                            FilterChip(
                                selected = selectedMood == option,
                                onClick = { selectedMood = option },
                                leadingIcon = {
                                    Icon(
                                        imageVector = option.icon(),
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                label = { Text(option.label) }
                            )
                        }
                    }
                }
                items(filteredEntries, key = { it.id }) { entry ->
                    DiaryCard(
                        entry = entry,
                        showTime = showTime,
                        onClick = { onOpenDetail(entry.id) }
                    )
                }
                if (filteredEntries.isEmpty()) {
                    item {
                        Text(
                            text = "No entries with this mood yet.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 32.dp)
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Vibration,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Shake to add a new entry",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * A card that displays one diary entry
 * with its mood, content, time and location.
 */
@Composable
private fun DiaryCard(
    entry: DiaryEntry,
    showTime: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(size = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = entry.mood.style().background
        )
    )
    {
        Column(
            modifier = Modifier.padding(
                horizontal = 14.dp,
                vertical = 12.dp
            )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = entry.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                MoodChip(mood = entry.mood)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = entry.content,
                style = TextStyle(
                    fontSize = 12.5.sp,
                    lineHeight = 19.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showTime) {
                    MetaInfo(
                        icon = Icons.Filled.Schedule,
                        text = formatTime(entry.createdAt),
                        iconSize = 12.dp,
                        fontSize = 11.5.sp
                    )
                    Spacer(Modifier.width(12.dp))
                }
                MetaInfo(
                    icon = Icons.Filled.LocationOn,
                    text = entry.location,
                    iconSize = 12.dp,
                    fontSize = 11.5.sp
                )
            }

        }
    }
}
/**
 * A card that shows today's live steps and goal,
 * with a progress bar to see how much you've completed.
 */
@Composable
private fun StepGoalCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val steps = rememberTodayStepCount()
    val goal = loadStepGoal(context)
    val progress = (steps.toFloat() / goal).coerceIn(0f, 1f)
    val goalReached = steps >= goal
    val barColor = if (goalReached) HappyGreen else MaterialTheme.colorScheme.primary
    val feedbackColor = if (goalReached) HappyGreen else MaterialTheme.colorScheme.primary

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(size = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(all = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Today's steps",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "$steps / $goal",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = barColor,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (goalReached) "Goal reached!" else "${(progress * 100).toInt()}% of daily goal",
                fontSize = 12.sp,
                color = feedbackColor,
            )
        }

    }
}

@Composable
private fun MoodOverviewCard(
    entries: List<DiaryEntry>,
    modifier: Modifier = Modifier
) {
    val happy = entries.count { it.mood == Mood.HAPPY }
    val peace = entries.count { it.mood == Mood.PEACE }
    val sad = entries.count { it.mood == Mood.SAD }
    val total = entries.size

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(size = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(all = 16.dp)) {
            Text(
                text = "Mood overview",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(10.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(CircleShape)
            ) {
                if (total == 0) return@Canvas
                // 每一段：颜色 + 该心情条数
                val segments = listOf(
                    HappyGreen to happy,
                    CalmGray to peace,
                    SadRed to sad
                )
                var startX = 0f
                segments.forEach { (color, count) ->
                    if (count == 0) return@forEach
                    // 段宽 = 画布总宽 × 该心情占比
                    val segWidth = size.width * count / total
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(startX, 0f),
                        size = Size(segWidth, size.height),
                        cornerRadius = CornerRadius(6.dp.toPx())
                    )
                    startX += segWidth
                }
            }

        }
    }
}

/**
 * Formats a timestamp into a readable date string.
 */
private fun formatTime(millis: Long): String =
    SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(millis))
