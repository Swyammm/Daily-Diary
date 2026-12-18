package com.example.securediary.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun HomeCalendarHeader(
    selectedDateMillis: Long,
    datesWithNotes: Set<String>,
    onDateSelect: (Long) -> Unit,
    onExpandMonthCalendar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val calendar = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
    val monthYearStr = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(calendar.time)

    // Calculate the 7 days of the current week (Sunday to Saturday)
    val weekCalendar = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
    val dayOfWeek = weekCalendar.get(Calendar.DAY_OF_WEEK)
    weekCalendar.add(Calendar.DAY_OF_MONTH, -(dayOfWeek - Calendar.SUNDAY))

    val weekDays = mutableListOf<Calendar>()
    for (i in 0 until 7) {
        weekDays.add(weekCalendar.clone() as Calendar)
        weekCalendar.add(Calendar.DAY_OF_MONTH, 1)
    }

    val dayLetters = listOf("S", "M", "T", "W", "T", "F", "S")
    val dateFormatKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 6.dp)
    ) {
        // Month Year Header with Arrow (e.g. April 2026 >) - Decreased by 3px to 18sp
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clickable { onExpandMonthCalendar() }
                .padding(vertical = 3.dp)
        ) {
            Text(
                text = monthYearStr,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            )
            Spacer(modifier = Modifier.size(5.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Expand Calendar",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Week Calendar Header Grid - Increased Day Letters & Date Numbers for visual balance!
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            weekDays.forEachIndexed { index, dayCal ->
                val dayNum = dayCal.get(Calendar.DAY_OF_MONTH)
                val dayKey = dateFormatKey.format(dayCal.time)
                val isSelected = isSameDay(dayCal, Calendar.getInstance().apply { timeInMillis = selectedDateMillis })
                val hasNote = datesWithNotes.contains(dayKey)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onDateSelect(dayCal.timeInMillis) }
                ) {
                    // Day of Week Letter (S, M, T, W, T, F, S) - Increased to 14sp Bold
                    Text(
                        text = dayLetters[index],
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Date Number - Increased Circle Size to 36dp and Font to 15sp
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                color = when {
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    hasNote -> MaterialTheme.colorScheme.primaryContainer
                                    else -> Color.Transparent
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = dayNum.toString(),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = if (isSelected || hasNote) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 15.sp,
                                color = when {
                                    isSelected -> MaterialTheme.colorScheme.onPrimary
                                    hasNote -> MaterialTheme.colorScheme.onPrimaryContainer
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                            )
                        )
                    }
                }
            }
        }
    }
}

private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}
