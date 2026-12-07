package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.ui.components.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    outfitsDetailed: List<OutfitDetailed>,
    clothingItems: List<ClothingItem>,
    schedules: List<OutfitSchedule>,
    wearHistory: List<WearHistory>,
    todayIso: String,
    onScheduleOutfit: (String, Long, String, String, String, Boolean, String, Long) -> Unit,
    onDeleteSchedule: (OutfitSchedule) -> Unit,
    onMarkOutfitWorn: (Outfit, String, String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var isMonthlyView by remember { mutableStateOf(true) }
    var selectedDateIso by remember { mutableStateOf(todayIso) }
    var currentYearMonth by remember {
        val cal = Calendar.getInstance()
        mutableStateOf(cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)) // 0-indexed month
    }

    var showScheduleDialog by remember { mutableStateOf(false) }
    var scheduleBeingEdited by remember { mutableStateOf<OutfitSchedule?>(null) }
    var historyMonthFilter by remember { mutableStateOf<String?>(null) }

    val outfitById = remember(outfitsDetailed) { outfitsDetailed.associateBy { it.outfit.id } }

    val schedulesForSelectedDate = remember(schedules, selectedDateIso) {
        schedules.filter { schedule ->
            if (schedule.dateIso == selectedDateIso) {
                true
            } else if (schedule.recurrenceRule == "Weekly" && schedule.dateIso < selectedDateIso) {
                isSameDayOfWeek(schedule.dateIso, selectedDateIso)
            } else if (schedule.recurrenceRule == "Monthly" && schedule.dateIso < selectedDateIso) {
                schedule.dateIso.takeLast(2) == selectedDateIso.takeLast(2)
            } else {
                false
            }
        }
    }

    val historyForSelectedDate = remember(wearHistory, selectedDateIso) {
        wearHistory.filter { it.dateIso == selectedDateIso }
    }

    val distinctHistoryMonths = remember(wearHistory) {
        wearHistory.map { it.dateIso.take(7) }.distinct().sortedDescending()
    }

    val filteredHistory = remember(wearHistory, historyMonthFilter) {
        if (historyMonthFilter == null) wearHistory else wearHistory.filter { it.dateIso.startsWith(historyMonthFilter!!) }
    }

    val frequentlyWornItems = remember(clothingItems) {
        clothingItems.filter { !it.isArchived && it.wearCount > 0 }
            .sortedByDescending { it.wearCount }
            .take(5)
    }

    val unwornRecentlyItems = remember(clothingItems) {
        clothingItems.filter { !it.isArchived }
            .sortedWith(compareBy<ClothingItem> { it.wearCount }.thenBy { it.lastWornDate ?: "" })
            .take(5)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("calendar_screen_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PLANNER & ROTATION",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Outfit Calendar & History",
                        style = MaterialTheme.typography.displaySmall
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = isMonthlyView,
                        onClick = { isMonthlyView = true },
                        label = { Text("Month") }
                    )
                    FilterChip(
                        selected = !isMonthlyView,
                        onClick = { isMonthlyView = false },
                        label = { Text("Week") }
                    )
                }
            }
        }

        // Calendar Card (Monthly or Weekly)
        item {
            OutlinedCard(
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val (year, monthZero) = currentYearMonth
                    val monthName = remember(year, monthZero) {
                        val cal = Calendar.getInstance().apply {
                            set(Calendar.YEAR, year)
                            set(Calendar.MONTH, monthZero)
                            set(Calendar.DAY_OF_MONTH, 1)
                        }
                        SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                currentYearMonth = if (monthZero == 0) (year - 1) to 11 else year to (monthZero - 1)
                            }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous Month")
                        }
                        Text(
                            text = monthName,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        IconButton(
                            onClick = {
                                currentYearMonth = if (monthZero == 11) (year + 1) to 0 else year to (monthZero + 1)
                            }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next Month")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Weekday headers
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { dayLabel ->
                            Text(
                                text = dayLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val datesInGrid = remember(year, monthZero, isMonthlyView, selectedDateIso) {
                        buildCalendarDays(year, monthZero, isMonthlyView, selectedDateIso)
                    }

                    val rows = datesInGrid.chunked(7)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        rows.forEach { weekRow ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                weekRow.forEach { dayCell ->
                                    if (dayCell == null) {
                                        Spacer(modifier = Modifier.weight(1f).height(48.dp))
                                    } else {
                                        val isSelected = dayCell.dateIso == selectedDateIso
                                        val isToday = dayCell.dateIso == todayIso
                                        val scheduledOnDay = schedules.firstOrNull { it.dateIso == dayCell.dateIso }
                                        val wornOnDay = wearHistory.any { it.dateIso == dayCell.dateIso }
                                        val thumbOutfit = scheduledOnDay?.let { outfitById[it.outfitId] }
                                        val leadPiece = thumbOutfit?.items?.firstOrNull()?.second
                                        val leadPhotoFile = leadPiece?.let {
                                            val p = it.thumbnailPath.ifEmpty { it.mainPhotoPath }
                                            if (p.isNotBlank()) java.io.File(p) else null
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(58.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    when {
                                                        isSelected -> MaterialTheme.colorScheme.primary
                                                        isToday -> MaterialTheme.colorScheme.primaryContainer
                                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                                    }
                                                )
                                                .clickable { selectedDateIso = dayCell.dateIso }
                                                .padding(3.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = dayCell.dayNumber.toString(),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                                )
                                                if (thumbOutfit != null) {
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    if (leadPhotoFile != null && leadPhotoFile.exists()) {
                                                        LocalFileImage(
                                                            file = leadPhotoFile,
                                                            contentDescription = thumbOutfit.outfit.title,
                                                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                                            modifier = Modifier
                                                                .size(22.dp)
                                                                .clip(RoundedCornerShape(5.dp))
                                                                .border(
                                                                    1.dp,
                                                                    if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.outline,
                                                                    RoundedCornerShape(5.dp)
                                                                )
                                                        )
                                                    } else if (leadPiece != null) {
                                                        val swatchColor = com.example.data.model.WardrobeCatalog
                                                            .colorOptionForName(leadPiece.color).color
                                                        Box(
                                                            modifier = Modifier
                                                                .size(20.dp)
                                                                .clip(RoundedCornerShape(5.dp))
                                                                .background(swatchColor)
                                                                .border(
                                                                    1.dp,
                                                                    if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.outline,
                                                                    RoundedCornerShape(5.dp)
                                                                )
                                                        )
                                                    }
                                                } else if (wornOnDay) {
                                                    Spacer(modifier = Modifier.height(3.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .size(7.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.secondary
                                                            )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Selected Date Plans & Schedule Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SELECTED DATE • $selectedDateIso",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Planned Outfits & Wear Log",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
                Button(
                    onClick = {
                        scheduleBeingEdited = null
                        showScheduleDialog = true
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("schedule_outfit_for_date_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Schedule Look")
                }
            }
        }

        if (schedulesForSelectedDate.isEmpty() && historyForSelectedDate.isEmpty()) {
            item {
                EditorialEmptyStateCard(
                    icon = WearlyIcons.EventAvailable,
                    title = "No Outfit Planned for $selectedDateIso",
                    subtitle = "Schedule a saved outfit for this date, set a morning notification reminder, or record what you wore.",
                    primaryButtonText = "Schedule Outfit",
                    onPrimaryClick = {
                        scheduleBeingEdited = null
                        showScheduleDialog = true
                    },
                    testTag = "calendar_date_empty_state"
                )
            }
        } else {
            items(schedulesForSelectedDate, key = { "sched_${it.id}" }) { sched ->
                val detailed = outfitById[sched.outfitId]
                if (detailed != null) {
                    OutlinedCard(
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutfitCollagePreview(
                                    items = detailed.items.map { it.second },
                                    modifier = Modifier.size(78.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = buildString {
                                            append("SCHEDULED")
                                            if (sched.occasionLabel.isNotBlank()) append(" • ${sched.occasionLabel.uppercase()}")
                                            if (sched.recurrenceRule != "None") append(" • ${sched.recurrenceRule.uppercase()}")
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = detailed.outfit.title,
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    if (sched.notes.isNotBlank()) {
                                        Text(
                                            text = sched.notes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (sched.reminderEnabled) {
                                        Text(
                                            text = "Reminder set for ${sched.reminderTime}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        onMarkOutfitWorn(detailed.outfit, selectedDateIso, sched.notes)
                                    },
                                    modifier = Modifier.weight(1.3f)
                                ) {
                                    Text("Mark Worn")
                                }
                                OutlinedButton(
                                    onClick = {
                                        scheduleBeingEdited = sched
                                        showScheduleDialog = true
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Edit")
                                }
                                OutlinedButton(
                                    onClick = { onDeleteSchedule(sched) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Remove")
                                }
                            }
                        }
                    }
                }
            }

            items(historyForSelectedDate, key = { "hist_day_${it.id}" }) { record ->
                OutlinedCard(
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Worn",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "LOGGED AS WORN • ${record.dateIso}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = record.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            if (record.notes.isNotBlank()) {
                                Text(
                                    text = record.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 8: Outfit & Item Usage History Overview
        item {
            EditorialSectionHeader(
                overline = "ROTATION INSIGHTS",
                title = "Frequently Worn & Unworn Pieces"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedCard(
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "MOST WORN",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        if (frequentlyWornItems.isEmpty()) {
                            Text(
                                text = "Mark outfits or items worn to track top pieces.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            frequentlyWornItems.forEach { item ->
                                Text(
                                    text = "• ${item.name} (${item.wearCount}x)",
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                OutlinedCard(
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "NOT WORN RECENTLY",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        if (unwornRecentlyItems.isEmpty()) {
                            Text(
                                text = "Add clothing items to monitor unworn pieces.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            unwornRecentlyItems.forEach { item ->
                                Text(
                                    text = "• ${item.name} (${item.wearCount}x)",
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Complete Outfit History by Month
        item {
            EditorialSectionHeader(
                overline = "CHRONOLOGICAL LOG",
                title = "Outfit History by Month (${filteredHistory.size})"
            )
            if (distinctHistoryMonths.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = historyMonthFilter == null,
                        onClick = { historyMonthFilter = null },
                        label = { Text("All Months") }
                    )
                    distinctHistoryMonths.forEach { m ->
                        FilterChip(
                            selected = historyMonthFilter == m,
                            onClick = { historyMonthFilter = if (historyMonthFilter == m) null else m },
                            label = { Text(m) }
                        )
                    }
                }
            }
        }

        if (filteredHistory.isEmpty()) {
            item {
                OutlinedCard(
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = "No wear records logged yet. Mark any outfit or clothing piece as worn to build your monthly wear history.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(filteredHistory.take(20), key = { "hist_all_${it.id}" }) { record ->
                OutlinedCard(
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${record.dateIso} • ${record.occasion.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = record.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            if (record.notes.isNotBlank()) {
                                Text(
                                    text = record.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Schedule Outfit Dialog
    if (showScheduleDialog) {
        ScheduleOutfitDialog(
            targetDateIso = scheduleBeingEdited?.dateIso ?: selectedDateIso,
            outfitsDetailed = outfitsDetailed,
            initialSchedule = scheduleBeingEdited,
            onDismiss = { showScheduleDialog = false },
            onSave = { dateIso, outfitId, occLabel, notes, recurrence, reminderOn, reminderTime ->
                onScheduleOutfit(
                    dateIso,
                    outfitId,
                    occLabel,
                    notes,
                    recurrence,
                    reminderOn,
                    reminderTime,
                    scheduleBeingEdited?.id ?: 0L
                )
                showScheduleDialog = false
            },
            onShowMessage = onShowMessage
        )
    }
}

private data class CalendarDayCell(
    val dayNumber: Int,
    val dateIso: String
)

private fun buildCalendarDays(
    year: Int,
    monthZero: Int,
    isMonthly: Boolean,
    selectedDateIso: String
): List<CalendarDayCell?> {
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, monthZero)
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1 // 0 = Sunday
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

    val allCells = mutableListOf<CalendarDayCell?>()
    repeat(firstDayOfWeek) { allCells.add(null) }
    for (day in 1..daysInMonth) {
        val iso = String.format(Locale.US, "%04d-%02d-%02d", year, monthZero + 1, day)
        allCells.add(CalendarDayCell(day, iso))
    }
    while (allCells.size % 7 != 0) {
        allCells.add(null)
    }

    if (isMonthly) return allCells

    // Weekly slice containing selectedDateIso (or first week of month)
    val weeks = allCells.chunked(7)
    return weeks.firstOrNull { week -> week.any { it?.dateIso == selectedDateIso } }
        ?: weeks.firstOrNull()
        ?: emptyList()
}

private fun isSameDayOfWeek(dateA: String, dateB: String): Boolean {
    return runCatching {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val calA = Calendar.getInstance().apply { time = sdf.parse(dateA)!! }
        val calB = Calendar.getInstance().apply { time = sdf.parse(dateB)!! }
        calA.get(Calendar.DAY_OF_WEEK) == calB.get(Calendar.DAY_OF_WEEK)
    }.getOrDefault(false)
}

@Composable
private fun ScheduleOutfitDialog(
    targetDateIso: String,
    outfitsDetailed: List<OutfitDetailed>,
    initialSchedule: OutfitSchedule?,
    onDismiss: () -> Unit,
    onSave: (String, Long, String, String, String, Boolean, String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var dateIso by remember { mutableStateOf(targetDateIso) }
    var selectedOutfitId by remember {
        mutableStateOf(initialSchedule?.outfitId ?: outfitsDetailed.firstOrNull()?.outfit?.id ?: 0L)
    }
    var occasionLabel by remember { mutableStateOf(initialSchedule?.occasionLabel ?: "") }
    var notes by remember { mutableStateOf(initialSchedule?.notes ?: "") }
    var recurrenceRule by remember { mutableStateOf(initialSchedule?.recurrenceRule ?: "None") }
    var reminderEnabled by remember { mutableStateOf(initialSchedule?.reminderEnabled ?: true) }
    var reminderTime by remember { mutableStateOf(initialSchedule?.reminderTime ?: "08:00") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialSchedule == null) "Schedule Outfit Plan" else "Edit Scheduled Plan",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = dateIso,
                    onValueChange = { dateIso = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Select Saved Outfit", style = MaterialTheme.typography.labelLarge)
                if (outfitsDetailed.isEmpty()) {
                    Text(
                        text = "No saved outfits yet. Create an outfit in the Outfits tab first.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        outfitsDetailed.forEach { detailed ->
                            val isSelected = selectedOutfitId == detailed.outfit.id
                            OutlinedCard(
                                shape = MaterialTheme.shapes.small,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .width(124.dp)
                                    .clickable { selectedOutfitId = detailed.outfit.id }
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    OutfitCollagePreview(
                                        items = detailed.items.map { it.second },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(74.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = detailed.outfit.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = occasionLabel,
                    onValueChange = { occasionLabel = it },
                    label = { Text("Special Occasion / Event Label") },
                    placeholder = { Text("e.g., Client Presentation, Dinner Party") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Recurring Schedule", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("None", "Weekly", "Monthly").forEach { rule ->
                        FilterChip(
                            selected = recurrenceRule == rule,
                            onClick = { recurrenceRule = rule },
                            label = { Text(rule) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Outfit Notification Reminder", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
                }

                if (reminderEnabled) {
                    OutlinedTextField(
                        value = reminderTime,
                        onValueChange = { reminderTime = it },
                        label = { Text("Reminder Time (HH:mm)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Personal Notes") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedDate = dateIso.trim()
                    if (!Regex("""^\d{4}-\d{2}-\d{2}$""").matches(trimmedDate)) {
                        onShowMessage("Please use YYYY-MM-DD date format (e.g., 2026-12-05).")
                        return@Button
                    }
                    if (selectedOutfitId == 0L) {
                        onShowMessage("Please create and select an outfit first.")
                        return@Button
                    }
                    onSave(
                        trimmedDate,
                        selectedOutfitId,
                        occasionLabel.trim(),
                        notes.trim(),
                        recurrenceRule,
                        reminderEnabled,
                        reminderTime.trim()
                    )
                },
                modifier = Modifier.testTag("confirm_schedule_outfit_btn")
            ) {
                Text("Save Plan")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
