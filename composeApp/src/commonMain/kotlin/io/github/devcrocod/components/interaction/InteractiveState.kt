package io.github.devcrocod.components.interaction

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.unit.dp
import io.github.devcrocod.theme.KotlinViolet
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Composable
fun rememberInteractiveSource(): MutableInteractionSource = remember { MutableInteractionSource() }

/**
 * Whether the control should look engaged: under the pointer, pressed, or holding keyboard focus.
 * Focus left behind by a mouse click does not count, or the hover look would stick after the pointer is gone.
 */
@Composable
fun InteractionSource.collectIsActiveAsState(): State<Boolean> {
    val hovered = collectIsHoveredAsState()
    val pressed = collectIsPressedAsState()
    val focused = collectIsFocusedAsState()
    val inputModeManager = LocalInputModeManager.current
    return remember(hovered, pressed, focused, inputModeManager) {
        derivedStateOf {
            hovered.value || pressed.value || (focused.value && inputModeManager.inputMode == InputMode.Keyboard)
        }
    }
}

/**
 * Makes the element a click target the way the whole site does it: a hand cursor and no ripple,
 * since every component draws its own states from [interactionSource].
 */
fun Modifier.interactive(interactionSource: MutableInteractionSource, onClick: () -> Unit): Modifier =
    clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
        .pointerHoverIcon(PointerIcon.Hand)

/**
 * Outlines the element while it holds keyboard focus: a ring in Kotlin violet, set off from the edge.
 * Focus that came from a mouse click draws nothing, like `:focus-visible` in CSS.
 *
 * The ring lies outside the element's bounds, so this has to come before any `clip` in the chain.
 */
fun Modifier.focusRing(interactionSource: InteractionSource, shape: Shape = RectangleShape): Modifier =
    this then FocusRingElement(interactionSource, shape)

private val FocusRingWidth = 2.dp
private val FocusRingOffset = 2.dp

private data class FocusRingElement(
    private val interactionSource: InteractionSource,
    private val shape: Shape,
) : ModifierNodeElement<FocusRingNode>() {
    override fun create() = FocusRingNode(interactionSource, shape)

    override fun update(node: FocusRingNode) = node.update(interactionSource, shape)

    override fun InspectorInfo.inspectableProperties() {
        name = "focusRing"
        properties["shape"] = shape
    }
}

private class FocusRingNode(
    private var interactionSource: InteractionSource,
    private var shape: Shape,
) : Modifier.Node(), DrawModifierNode, CompositionLocalConsumerModifierNode {
    private var focused = false
    private var observation: Job? = null

    override fun onAttach() = observeFocus()

    fun update(interactionSource: InteractionSource, shape: Shape) {
        if (this.interactionSource != interactionSource) {
            this.interactionSource = interactionSource
            observation?.cancel()
            focused = false
            observeFocus()
        }
        this.shape = shape
        invalidateDraw()
    }

    private fun observeFocus() {
        observation = coroutineScope.launch {
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is FocusInteraction.Focus -> focused = true
                    is FocusInteraction.Unfocus -> focused = false
                    else -> return@collect
                }
                invalidateDraw()
            }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        // Read here, the input mode is observed: the ring comes and goes when the visitor switches devices.
        val byKeyboard = currentValueOf(LocalInputModeManager).inputMode == InputMode.Keyboard
        if (!focused || !byKeyboard) return

        val width = FocusRingWidth.toPx()
        val distance = FocusRingOffset.toPx() + width / 2f // from the edge to the middle of the stroke
        val ring: Rect = size.toRect().inflate(distance)
        val elementRadius = when (val outline = shape.createOutline(size, layoutDirection, this)) {
            is Outline.Rounded -> outline.roundRect.topLeftCornerRadius.x
            else -> 0f
        }
        drawRoundRect(
            color = KotlinViolet,
            topLeft = ring.topLeft,
            size = ring.size,
            cornerRadius = CornerRadius(elementRadius + distance),
            style = Stroke(width),
        )
    }
}
