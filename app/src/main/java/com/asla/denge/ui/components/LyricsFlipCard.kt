package com.asla.denge.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asla.denge.domain.model.LyricsResult
import com.asla.denge.domain.model.LyricsUiState
import com.asla.denge.domain.model.Track
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.abs

/**
 * Interactive 3D-flippable artwork/lyrics card.
 * Swiping horizontally flips between the album artwork (front) and focused lyrics (back).
 */
@Composable
fun LyricsFlipCard(
    track: Track,
    isFlipped: Boolean,
    onFlipToggle: () -> Unit,
    onArtworkTap: () -> Unit,
    lyricsState: LyricsUiState,
    currentPositionMsFlow: StateFlow<Long>,
    showRomanization: Boolean,
    autoSyncLyrics: Boolean,
    showSwipeHint: Boolean = false,
    onToggleRomanization: () -> Unit,
    onToggleAutoSync: () -> Unit,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { 48.dp.toPx() }
    var dragAccumulated by remember { mutableFloatStateOf(0f) }
    var didFlipInGesture by remember { mutableStateOf(false) }

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "artworkLyricsFlip",
    )

    val cardShape = RoundedCornerShape(26.dp)

    Box(
        modifier = modifier
            .pointerInput(isFlipped) {
                detectHorizontalDragGestures(
                    onDragStart = {
                        dragAccumulated = 0f
                        didFlipInGesture = false
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        if (!didFlipInGesture) {
                            dragAccumulated += dragAmount
                            if (abs(dragAccumulated) >= swipeThresholdPx) {
                                didFlipInGesture = true
                                onFlipToggle()
                            }
                        }
                    },
                )
            }
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density.density
            },
    ) {
        if (rotation <= 90f) {
            // Front: Album Artwork
            Box(modifier = Modifier.fillMaxSize()) {
                TrackArtwork(
                    title = track.title,
                    thumbnailUrl = track.thumbnailUrl,
                    videoId = track.videoId,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(cardShape)
                        .clickable { onArtworkTap() },
                    shape = cardShape,
                    iconSize = 96.dp,
                    showBorder = true,
                )

                if (showSwipeHint) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Black.copy(alpha = 0.56f),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp),
                    ) {
                        Text(
                            text = "⇄ Swipe for lyrics",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        } else {
            // Back: Focused Lyrics Sleeve
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .clip(cardShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape),
            ) {
                LyricsCardBackContent(
                    track = track,
                    lyricsState = lyricsState,
                    currentPositionMsFlow = currentPositionMsFlow,
                    showRomanization = showRomanization,
                    autoSyncLyrics = autoSyncLyrics,
                    onToggleRomanization = onToggleRomanization,
                    onToggleAutoSync = onToggleAutoSync,
                    onSeekTo = onSeekTo,
                    onFlipBack = onFlipToggle,
                )
            }
        }
    }
}

@Composable
private fun LyricsCardBackContent(
    track: Track,
    lyricsState: LyricsUiState,
    currentPositionMsFlow: StateFlow<Long>,
    showRomanization: Boolean,
    autoSyncLyrics: Boolean,
    onToggleRomanization: () -> Unit,
    onToggleAutoSync: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onFlipBack: () -> Unit,
) {
    val loadedResult = (lyricsState as? LyricsUiState.Loaded)?.result

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        // Compact header with Romaji / Sync pills + flip back button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "LYRICS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp,
                )
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (loadedResult?.hasNonLatin == true) {
                    LyricsTogglePill(
                        label = "Romaji",
                        active = showRomanization,
                        onClick = onToggleRomanization,
                    )
                }
                if (loadedResult?.isSynced == true) {
                    LyricsTogglePill(
                        label = "Sync",
                        active = autoSyncLyrics,
                        onClick = onToggleAutoSync,
                    )
                }
                IconButton(
                    onClick = onFlipBack,
                    modifier = Modifier.size(28.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Back to Artwork",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Main lyrics body
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            when (lyricsState) {
                LyricsUiState.Idle,
                LyricsUiState.Loading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 2.5.dp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Finding lyrics...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                LyricsUiState.NotFound -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(32.dp),
                        )
                        Text(
                            text = "Sorry, we couldn't find the lyrics for this track.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                is LyricsUiState.Loaded -> {
                    LyricsLinesList(
                        result = lyricsState.result,
                        currentPositionMsFlow = currentPositionMsFlow,
                        showRomanization = showRomanization,
                        autoSyncLyrics = autoSyncLyrics,
                        onSeekTo = onSeekTo,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Subtle footer hint
        Text(
            text = when {
                loadedResult != null && loadedResult.isSynced && autoSyncLyrics ->
                    "Tap line to seek • Swipe to flip back • ${loadedResult.source}"
                loadedResult != null ->
                    "Swipe to flip back • ${loadedResult.source}"
                else ->
                    "Swipe to flip back"
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun LyricsTogglePill(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (active) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
        },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            color = if (active) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun LyricsLinesList(
    result: LyricsResult,
    currentPositionMsFlow: StateFlow<Long>,
    showRomanization: Boolean,
    autoSyncLyrics: Boolean,
    onSeekTo: (Long) -> Unit,
) {
    val listState = rememberLazyListState()
    val useSync = result.isSynced && autoSyncLyrics

    val activeIndex = if (useSync) {
        val currentPositionMs by currentPositionMsFlow.collectAsState()
        val targetMs = currentPositionMs + 250L
        var found = -1
        for (i in result.lines.indices) {
            val t = result.lines[i].timeMs ?: continue
            if (t <= targetMs) found = i else break
        }
        found
    } else {
        -1
    }

    LaunchedEffect(activeIndex, useSync) {
        if (useSync && activeIndex >= 0) {
            listState.animateScrollToItem(index = activeIndex, scrollOffset = 0)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.12f to Color.Black,
                        0.88f to Color.Black,
                        1f to Color.Transparent,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            },
    ) {
        val topCenterPad = (maxHeight * 0.34f).coerceAtLeast(32.dp)
        val bottomCenterPad = (maxHeight * 0.42f).coerceAtLeast(40.dp)

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = topCenterPad, bottom = bottomCenterPad),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            itemsIndexed(result.lines) { index, line ->
                val isActive = !useSync || index == activeIndex
                val textAlpha = when {
                    !useSync -> 0.92f
                    index == activeIndex -> 1f
                    abs(index - activeIndex) == 1 -> 0.45f
                    else -> 0.28f
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .then(
                            if (line.timeMs != null) {
                                Modifier.clickable { onSeekTo(line.timeMs) }
                            } else {
                                Modifier
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = line.text,
                        style = if (isActive && useSync) {
                            MaterialTheme.typography.titleLarge.copy(
                                fontSize = 21.sp,
                                lineHeight = 28.sp,
                            )
                        } else {
                            MaterialTheme.typography.titleMedium.copy(
                                fontSize = 17.sp,
                                lineHeight = 23.sp,
                            )
                        },
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = textAlpha),
                        textAlign = TextAlign.Center,
                    )

                    if (showRomanization && !line.romanized.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = line.romanized,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = if (isActive && useSync) 15.sp else 13.5.sp,
                                lineHeight = if (isActive && useSync) 21.sp else 18.sp,
                            ),
                            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isActive) {
                                MaterialTheme.colorScheme.primary.copy(alpha = textAlpha)
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = textAlpha)
                            },
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}
