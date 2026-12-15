package com.vet.histology.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.vet.histology.R
import com.vet.histology.VetApplication
import com.vet.histology.ui.navigation.Screen
import com.vet.histology.utils.clickWithFeedback
import kotlinx.coroutines.launch

data class OnboardingPageData(
    val title: Int,
    val description: Int,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val iconColors: List<Color>
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    navController: NavController
) {
    val prefs = VetApplication.prefs
    val isFirstLaunch by prefs.user.isFirstLaunchFlow().collectAsState(initial = true)

    LaunchedEffect(isFirstLaunch) {
        if (!isFirstLaunch) {
            navController.navigate(Screen.Main.route) {
                popUpTo(Screen.Onboarding.route) { inclusive = true }
            }
        }
    }

    val pages = listOf(
        OnboardingPageData(
            title = R.string.onboarding_title_1_new,
            description = R.string.onboarding_desc_1_new,
            icon = Icons.Outlined.AutoStories,
            iconColors = listOf(Color(0xFF4A90D9), Color(0xFF357ABD))
        ),
        OnboardingPageData(
            title = R.string.onboarding_title_2_new,
            description = R.string.onboarding_desc_2_new,
            icon = Icons.Outlined.Collections,
            iconColors = listOf(Color(0xFF27AE60), Color(0xFF1E8449))
        ),
        OnboardingPageData(
            title = R.string.onboarding_title_3_new,
            description = R.string.onboarding_desc_3_new,
            icon = Icons.Outlined.Quiz,
            iconColors = listOf(Color(0xFFE67E22), Color(0xFFCA6F1E))
        ),
        OnboardingPageData(
            title = R.string.onboarding_title_4_new,
            description = R.string.onboarding_desc_4_new,
            icon = Icons.Outlined.Verified,
            iconColors = listOf(Color(0xFF8E44AD), Color(0xFF6C3483))
        )
    )

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { pages.size }
    )
    val coroutineScope = rememberCoroutineScope()

    val infiniteTransition = rememberInfiniteTransition()
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        )
    )

    if (isFirstLaunch) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = {
                            navController.navigate(Screen.NameInput.route) {
                                popUpTo(Screen.Onboarding.route) { inclusive = true }
                            }
                        },
                        modifier = Modifier.clickWithFeedback { }
                    ) {
                        Text(
                            text = stringResource(R.string.onboarding_skip),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f)
                ) { pageIndex ->
                    val page = pages[pageIndex]

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 32.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(140.dp)
                                .clip(RoundedCornerShape(70.dp))
                                .background(
                                    brush = Brush.linearGradient(page.iconColors)
                                )
                                .scale(pulseScale),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = page.icon,
                                contentDescription = null,
                                modifier = Modifier.size(80.dp),
                                tint = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(40.dp))

                        Text(
                            text = stringResource(page.title),
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = stringResource(page.description),
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 26.sp
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        pages.forEachIndexed { index, _ ->
                            val isSelected = pagerState.currentPage == index

                            val width = animateDpAsState(
                                targetValue = if (isSelected) 32.dp else 8.dp,
                                animationSpec = tween(300)
                            )

                            val color = animateColorAsState(
                                targetValue = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                },
                                animationSpec = tween(300)
                            )

                            Box(
                                modifier = Modifier
                                    .width(width.value)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(color.value)
                            )
                        }
                    }

                    val isLast = pagerState.currentPage == pages.size - 1

                    Button(
                        onClick = {
                            if (isLast) {
                                navController.navigate(Screen.NameInput.route) {
                                    popUpTo(Screen.Onboarding.route) { inclusive = true }
                                }
                            } else {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .height(56.dp)
                            .width(if (isLast) 140.dp else 120.dp)
                            .clickWithFeedback { }
                    ) {
                        Text(
                            text = if (isLast) {
                                stringResource(R.string.onboarding_start)
                            } else {
                                stringResource(R.string.onboarding_next)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.width(4.dp))

                        if (isLast) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}