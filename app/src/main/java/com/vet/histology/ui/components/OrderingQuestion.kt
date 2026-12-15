package com.vet.histology.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun OrderingQuestion(
    options: List<String>,
    orderIndices: List<Int>,
    onOrderChange: (List<Int>) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Column(modifier = modifier) {
        orderIndices.forEachIndexed { position, itemIndex ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${position + 1}. ${options[itemIndex]}",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                if (enabled) {
                    IconButton(
                        onClick = {
                            if (position > 0) {
                                val newList = orderIndices.toMutableList()
                                // Меняем местами с предыдущим
                                val temp = newList[position]
                                newList[position] = newList[position - 1]
                                newList[position - 1] = temp
                                onOrderChange(newList)
                            }
                        },
                        enabled = enabled && position > 0
                    ) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = "Вверх")
                    }
                    IconButton(
                        onClick = {
                            if (position < orderIndices.size - 1) {
                                val newList = orderIndices.toMutableList()
                                val temp = newList[position]
                                newList[position] = newList[position + 1]
                                newList[position + 1] = temp
                                onOrderChange(newList)
                            }
                        },
                        enabled = enabled && position < orderIndices.size - 1
                    ) {
                        Icon(Icons.Default.ArrowDownward, contentDescription = "Вниз")
                    }
                }
            }
        }
    }
}