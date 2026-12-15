package com.vet.histology.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vet.histology.data.model.ElementRegistry

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ElementChip(
    id: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {}
) {
    val element = ElementRegistry.byId[id]
    Surface(
        modifier = modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 2.dp
    ) {
        Column(Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            ElementImage(id, element?.name ?: id, Modifier.size(48.dp))
            Text(element?.name ?: id, fontSize = 10.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
            LevelBadge(element?.level ?: 0)
        }
    }
}

@Composable
fun LevelBadge(level: Int) {
    Surface(shape = RoundedCornerShape(6.dp), color = levelColor(level)) {
        Text("L$level", color = Color.White, fontSize = 9.sp,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
    }
}

fun levelColor(level: Int): Color = when (level) {
    1 -> Color(0xFF4FA3E3); 2 -> Color(0xFF4CAF50); 3 -> Color(0xFF9C27B0)
    4 -> Color(0xFFFF9800); else -> Color.Gray
}