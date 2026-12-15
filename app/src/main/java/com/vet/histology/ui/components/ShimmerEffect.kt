package com.vet.histology.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer

@Composable
fun ShimmerCard(
    modifier: Modifier = Modifier,
    height: Int = 80
) {
    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.View)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .shimmer(shimmer)
    )
}

@Composable
fun ShimmerList(
    modifier: Modifier = Modifier,
    count: Int = 5,
    height: Int = 80
) {
    Column(modifier = modifier) {
        repeat(count) {
            ShimmerCard(height = height)
        }
    }
}

// Специальный скелетон для статистики (прогресс-бары)
@Composable
fun ShimmerStatistics(
    modifier: Modifier = Modifier,
    count: Int = 5
) {
    Column(modifier = modifier) {
        repeat(count) {
            ShimmerCard(height = 100)
        }
    }
}