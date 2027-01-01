package org.forma.app

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

/**
 * Finite, user-controlled 3D carousel. Tapping any visible card activates that
 * item, preserving existing template-card behaviour. A horizontal swipe moves
 * the centred selection by exactly one item.
 * No timer, autoplay, wraparound or asynchronous work is used.
 */
internal fun moveFormaCarouselSelection(currentIndex: Int, delta: Int, itemCount: Int): Int? {
    if (itemCount <= 0) return null
    val safeCurrentIndex = currentIndex.coerceIn(0, itemCount - 1)
    val safeDelta = delta.coerceIn(-1, 1)
    return (safeCurrentIndex + safeDelta).coerceIn(0, itemCount - 1)
}

/**
 * Resolves the selected item by stable identity rather than by its previous
 * position. A null result means the item was removed and the caller should
 * safely select the first remaining item.
 */
internal fun resolveFormaCarouselSelectionIndex(
    selectedItemKey: String,
    itemKeys: List<String>
): Int? {
    val index = itemKeys.indexOf(selectedItemKey)
    return index.takeIf { it >= 0 }
}

internal data class FormaCarouselNavigationTargets(
    val previousIndex: Int?,
    val nextIndex: Int?
)

/** Returns bounded accessibility navigation targets for the current finite selection. */
internal fun formaCarouselNavigationTargets(currentIndex: Int, itemCount: Int): FormaCarouselNavigationTargets {
    if (itemCount <= 0) return FormaCarouselNavigationTargets(previousIndex = null, nextIndex = null)
    val safeIndex = currentIndex.coerceIn(0, itemCount - 1)
    return FormaCarouselNavigationTargets(
        previousIndex = (safeIndex - 1).takeIf { it >= 0 },
        nextIndex = (safeIndex + 1).takeIf { it < itemCount }
    )
}

@Composable
internal fun <T : Any> FormaFinite3DCarousel(
    items: List<T>,
    itemKey: (T) -> String,
    modifier: Modifier = Modifier,
    motionEnabled: Boolean,
    onItemActivated: (T) -> Unit,
    content: @Composable (item: T, modifier: Modifier, selected: Boolean, onClick: () -> Unit) -> Unit
) {
    if (items.isEmpty()) return

    val itemKeys = remember(items, itemKey) { items.map(itemKey) }
    var selectedItemKey by rememberSaveable { mutableStateOf(itemKeys.first()) }
    val selectedIndex = resolveFormaCarouselSelectionIndex(selectedItemKey, itemKeys) ?: 0

    LaunchedEffect(itemKeys, selectedItemKey) {
        if (selectedItemKey !in itemKeys) {
            selectedItemKey = itemKeys.first()
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .pointerInput(itemKeys, selectedIndex, motionEnabled) {
                var dragDistance = 0f
                detectHorizontalDragGestures(
                    onHorizontalDrag = { change, amount ->
                        dragDistance += amount
                        change.consume()
                    },
                    onDragEnd = {
                        val threshold = 48.dp.toPx()
                        val delta = when {
                            dragDistance <= -threshold -> 1
                            dragDistance >= threshold -> -1
                            else -> 0
                        }
                        moveFormaCarouselSelection(selectedIndex, delta, itemKeys.size)?.let {
                            selectedItemKey = itemKeys[it]
                        }
                        dragDistance = 0f
                    },
                    onDragCancel = { dragDistance = 0f }
                )
            }
            .semantics {
                collectionInfo = CollectionInfo(rowCount = 1, columnCount = itemKeys.size)
                stateDescription = "Item ${selectedIndex + 1} of ${itemKeys.size}"
                val targets = formaCarouselNavigationTargets(selectedIndex, itemKeys.size)
                customActions = buildList {
                    targets.previousIndex?.let { targetIndex ->
                        add(CustomAccessibilityAction("Previous item") {
                            selectedItemKey = itemKeys[targetIndex]
                            true
                        })
                    }
                    targets.nextIndex?.let { targetIndex ->
                        add(CustomAccessibilityAction("Next item") {
                            selectedItemKey = itemKeys[targetIndex]
                            true
                        })
                    }
                }
            }
            .clipToBounds(),
        contentAlignment = Alignment.Center
    ) {
        val sideOffset = maxWidth * 0.54f
        val sideOffsetPx = with(LocalDensity.current) { sideOffset.toPx() }
        val visibleIndices = listOf(selectedIndex - 1, selectedIndex, selectedIndex + 1)
            .filter { it in items.indices }
            .sortedByDescending { kotlin.math.abs(it - selectedIndex) }

        visibleIndices.forEach { index ->
            val distance = index - selectedIndex
            val selected = distance == 0
            val item = items[index]
            key(itemKeys[index]) {
                val direction = distance.toFloat()
                val targetTranslation = sideOffsetPx * direction
                val targetRotation = if (motionEnabled) -direction * 28f else 0f
                val targetScale = if (motionEnabled && !selected) 0.82f else 1f
                val targetAlpha = if (motionEnabled && !selected) 0.78f else 1f
                val translation by animateFloatAsState(
                    targetValue = targetTranslation,
                    animationSpec = tween(if (motionEnabled) FormaMotionPolicy.STANDARD_DURATION_MS else 0),
                    label = "forma-carousel-translation"
                )
                val rotation by animateFloatAsState(
                    targetValue = targetRotation,
                    animationSpec = tween(if (motionEnabled) FormaMotionPolicy.STANDARD_DURATION_MS else 0),
                    label = "forma-carousel-rotation"
                )
                val scale by animateFloatAsState(
                    targetValue = targetScale,
                    animationSpec = tween(if (motionEnabled) FormaMotionPolicy.STANDARD_DURATION_MS else 0),
                    label = "forma-carousel-scale"
                )
                val alpha by animateFloatAsState(
                    targetValue = targetAlpha,
                    animationSpec = tween(if (motionEnabled) FormaMotionPolicy.STANDARD_DURATION_MS else 0),
                    label = "forma-carousel-alpha"
                )
                Box(
                    modifier = Modifier
                        .width(maxWidth * 0.72f)
                        .height(258.dp)
                        .semantics {
                            this.selected = selected
                            collectionItemInfo = CollectionItemInfo(
                                rowIndex = 0,
                                rowSpan = 1,
                                columnIndex = index,
                                columnSpan = 1
                            )
                        }
                        .graphicsLayer {
                            translationX = translation
                            rotationY = rotation
                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                            cameraDistance = 12f * density
                        },
                    contentAlignment = Alignment.Center
                ) {
                    content(
                        item,
                        Modifier,
                        selected
                    ) {
                        selectedItemKey = itemKeys[index]
                        onItemActivated(item)
                    }
                }
            }
        }
    }
}
