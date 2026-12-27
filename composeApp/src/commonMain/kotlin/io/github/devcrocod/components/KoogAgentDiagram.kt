package io.github.devcrocod.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.devcrocod.theme.plexMonoFamily
import io.github.devcrocod.theme.tokens
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign
import kotlin.math.sin

private enum class NodeShape { Rect, Hex }

/**
 * Nodes of the agent loop. [x] and [y] place the node centre as fractions of the canvas;
 * [wrappedLabel] is the two-line form used when the single-line label does not fit a column.
 */
private enum class Node(
    val label: String,
    val x: Float,
    val y: Float,
    val shape: NodeShape = NodeShape.Rect,
    val wrappedLabel: String = label,
) {
    Input("Input", 0.50f, 0.10f),
    RequestLlm("Request LLM", 0.50f, 0.28f),
    OnToolCall("onToolCall", 0.27f, 0.50f, NodeShape.Hex),
    OnAssistantMessage("onAssistantMessage", 0.73f, 0.50f, NodeShape.Hex, "onAssistant\nMessage"),
    ExecuteToolCall("Execute tool call", 0.27f, 0.72f, wrappedLabel = "Execute\ntool call"),
    Output("Output", 0.73f, 0.72f),
    SendToolResult("Request LLM", 0.27f, 0.92f),
}

/** How an edge is routed: a straight arrow, or a curve that loops back up around the left or right side. */
private enum class EdgeRoute { Straight, LoopLeft, LoopRight }

private class Edge(val from: Node, val to: Node, val label: String, val route: EdgeRoute = EdgeRoute.Straight)

private val EDGES = listOf(
    Edge(Node.Input, Node.RequestLlm, "String"),
    Edge(Node.RequestLlm, Node.OnToolCall, "Message.Response"),
    Edge(Node.RequestLlm, Node.OnAssistantMessage, "Message.Response"),
    Edge(Node.OnAssistantMessage, Node.Output, "String"),
    Edge(Node.OnToolCall, Node.ExecuteToolCall, "Message.Tool.Call"),
    Edge(Node.ExecuteToolCall, Node.SendToolResult, "ReceivedToolResult"),
    Edge(Node.SendToolResult, Node.OnToolCall, "Message.Response", EdgeRoute.LoopLeft),
    Edge(Node.SendToolResult, Node.OnAssistantMessage, "Message.Response", EdgeRoute.LoopRight),
)

private class DiagramColors(
    val nodeFill: Color,
    val nodeStroke: Color,
    val edge: Color,
    val loopEdge: Color,
    val labelFill: Color,
)

/** A text label positioned by its centre; [vertical] turns it to read bottom-to-top. */
private class EdgeLabel(val layout: TextLayoutResult, val center: Offset, val vertical: Boolean = false)

/**
 * The Koog agent loop as a flow chart. Sized by its container: a landscape box gets the wide layout,
 * a portrait box (phones) gets wider columns and, where needed, two-line node labels.
 */
@Composable
fun KoogAgentDiagram(
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val palette = tokens
    val mono = plexMonoFamily()
    val measurer = rememberTextMeasurer(cacheSize = 2 * Node.entries.size + EDGES.size)
    val nodeStyle = remember(mono, palette.fg1) {
        TextStyle(
            fontFamily = mono,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            color = palette.fg1,
            textAlign = TextAlign.Center,
        )
    }
    val edgeLabelStyle = remember(mono, palette.fg3) {
        TextStyle(
            fontFamily = mono,
            fontSize = 9.sp,
            lineHeight = 10.sp,
            color = palette.fg3,
            textAlign = TextAlign.Center,
        )
    }
    val colors = remember(palette, accent) {
        DiagramColors(
            nodeFill = palette.paper,
            nodeStroke = accent.copy(alpha = if (palette.isDark) 0.55f else 0.40f),
            edge = palette.fg3.copy(alpha = 0.7f),
            loopEdge = accent.copy(alpha = if (palette.isDark) 0.75f else 0.65f),
            labelFill = palette.bgSubtle,
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val portrait = size.height > size.width
        val columnWidth = size.width * (if (portrait) 0.34f else 0.20f)
        val labelPadding = 12.dp.toPx()

        val singleLine = Node.entries.map { measurer.measure(it.label, nodeStyle, softWrap = false, maxLines = 1) }
        val widestLabel = singleLine.maxOf { it.size.width } + 2 * labelPadding
        // A portrait box cannot afford columns as wide as the longest label, so the labels wrap instead.
        val wrap = portrait && widestLabel > columnWidth
        val labels = if (wrap) Node.entries.map { measurer.measure(it.wrappedLabel, nodeStyle) } else singleLine
        val nodeSize = Size(
            width = if (wrap) columnWidth else max(columnWidth, widestLabel),
            height = max(size.height * 0.10f, labels.maxOf { it.size.height } + 14.dp.toPx()),
        )

        fun rectOf(node: Node): Rect {
            val cx = node.x * size.width
            val cy = node.y * size.height
            val halfWidth = nodeSize.width / 2f
            val halfHeight = nodeSize.height / 2f
            return Rect(cx - halfWidth, cy - halfHeight, cx + halfWidth, cy + halfHeight)
        }

        val strokeWidth = 1.2.dp.toPx()
        val arrowSize = 7.dp.toPx()

        for (edge in EDGES) {
            val from = rectOf(edge.from)
            val to = rectOf(edge.to)
            val text = measurer.measure(edge.label, edgeLabelStyle)
            val color = if (edge.route == EdgeRoute.Straight) colors.edge else colors.loopEdge
            val label = when (edge.route) {
                EdgeRoute.Straight -> drawStraightEdge(from, to, text, color, strokeWidth, arrowSize)
                EdgeRoute.LoopLeft -> drawLoopLeft(from, to, text, color, strokeWidth, arrowSize)
                EdgeRoute.LoopRight -> drawLoopRight(from, to, text, color, strokeWidth, arrowSize)
            }
            drawEdgeLabel(label, colors.labelFill)
        }

        Node.entries.forEachIndexed { index, node ->
            drawNode(node.shape, rectOf(node), labels[index], colors)
        }
    }
}

private fun DrawScope.drawStraightEdge(
    from: Rect,
    to: Rect,
    text: TextLayoutResult,
    color: Color,
    strokeWidth: Float,
    arrowSize: Float,
): EdgeLabel {
    val start = from.exitTowards(to.center)
    val end = to.exitTowards(from.center)
    drawLine(color = color, start = start, end = end, strokeWidth = strokeWidth)
    drawArrowhead(tip = end, angle = atan2(end.y - start.y, end.x - start.x), color = color, size = arrowSize)

    val middle = (start + end) / 2f
    if (from.center.x == to.center.x) return EdgeLabel(text, middle)
    // The two branches leave the same node and mirror each other: keep each label on its own side
    // of the axis so the pair never collides, however narrow the canvas gets.
    val axis = size.width / 2f
    val reach = (text.size.width + LabelGap.toPx()) / 2f + LabelPaddingX.toPx()
    val x = if (abs(middle.x - axis) < reach) axis + sign(to.center.x - axis) * reach else middle.x
    return EdgeLabel(text, Offset(x, middle.y))
}

private fun DrawScope.drawLoopLeft(
    from: Rect,
    to: Rect,
    text: TextLayoutResult,
    color: Color,
    strokeWidth: Float,
    arrowSize: Float,
): EdgeLabel {
    val start = from.centerLeft
    val end = to.centerLeft
    // Stay inside the canvas when the column sits close to its left edge.
    val bulge = min(size.width * 0.09f, start.x - 10.dp.toPx())
    val c1 = Offset(start.x - bulge, start.y)
    val c2 = Offset(end.x - bulge, end.y)
    drawLoop(start, c1, c2, end, color, strokeWidth, arrowSize)

    val center = cubicAt(start, c1, c2, end, 0.5f)
    val half = text.size.width / 2f + LabelPaddingX.toPx()
    val fits = center.x - half >= 0f && center.x + half <= from.left - LabelGap.toPx()
    return EdgeLabel(text, center, vertical = !fits)
}

private fun DrawScope.drawLoopRight(
    from: Rect,
    to: Rect,
    text: TextLayoutResult,
    color: Color,
    strokeWidth: Float,
    arrowSize: Float,
): EdgeLabel {
    val start = from.centerRight
    val end = to.centerLeft
    // The curve runs up between the two columns; cap the bulges so it cannot swing past the gap.
    val gap = end.x - start.x
    val c1 = Offset(start.x + min(size.width * 0.10f, gap * 0.85f), start.y)
    val c2 = Offset(end.x - min(size.width * 0.05f, gap * 0.45f), end.y)
    drawLoop(start, c1, c2, end, color, strokeWidth, arrowSize)

    val center = cubicAt(start, c1, c2, end, 0.5f)
    val half = text.size.width / 2f + LabelPaddingX.toPx()
    val fits = center.x - half >= from.right + LabelGap.toPx() && center.x + half <= to.left - LabelGap.toPx()
    return EdgeLabel(text, center, vertical = !fits)
}

private fun DrawScope.drawLoop(
    start: Offset,
    c1: Offset,
    c2: Offset,
    end: Offset,
    color: Color,
    strokeWidth: Float,
    arrowSize: Float,
) {
    val path = Path().apply {
        moveTo(start.x, start.y)
        cubicTo(c1.x, c1.y, c2.x, c2.y, end.x, end.y)
    }
    drawPath(path, color = color, style = Stroke(width = strokeWidth))
    drawArrowhead(tip = end, angle = atan2(end.y - c2.y, end.x - c2.x), color = color, size = arrowSize)
}

private fun cubicAt(p0: Offset, p1: Offset, p2: Offset, p3: Offset, t: Float): Offset {
    val u = 1f - t
    return p0 * (u * u * u) + p1 * (3 * u * u * t) + p2 * (3 * u * t * t) + p3 * (t * t * t)
}

/** The point where a ray from this rectangle's centre towards [target] crosses its border. */
private fun Rect.exitTowards(target: Offset): Offset {
    val delta = target - center
    if (delta == Offset.Zero) return center
    val tx = if (delta.x != 0f) width / 2f / abs(delta.x) else Float.POSITIVE_INFINITY
    val ty = if (delta.y != 0f) height / 2f / abs(delta.y) else Float.POSITIVE_INFINITY
    return center + delta * min(tx, ty)
}

private fun DrawScope.drawArrowhead(tip: Offset, angle: Float, color: Color, size: Float) {
    val back = angle + PI.toFloat()
    val spread = 0.45f
    val path = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(tip.x + cos(back - spread) * size, tip.y + sin(back - spread) * size)
        lineTo(tip.x + cos(back + spread) * size, tip.y + sin(back + spread) * size)
        close()
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawNode(shape: NodeShape, rect: Rect, label: TextLayoutResult, colors: DiagramColors) {
    val border = Stroke(width = 1.dp.toPx())
    when (shape) {
        NodeShape.Rect -> {
            val corner = CornerRadius(6.dp.toPx())
            drawRoundRect(colors.nodeFill, rect.topLeft, rect.size, corner)
            drawRoundRect(colors.nodeStroke, rect.topLeft, rect.size, corner, style = border)
        }

        NodeShape.Hex -> {
            val path = hexPath(rect)
            drawPath(path, color = colors.nodeFill)
            drawPath(path, color = colors.nodeStroke, style = border)
        }
    }
    drawText(
        textLayoutResult = label,
        topLeft = Offset(
            x = rect.left + (rect.width - label.size.width) / 2f,
            y = rect.top + (rect.height - label.size.height) / 2f,
        ),
    )
}

private fun hexPath(rect: Rect): Path {
    val inset = rect.height * 0.42f
    return Path().apply {
        moveTo(rect.left + inset, rect.top)
        lineTo(rect.right - inset, rect.top)
        lineTo(rect.right, rect.center.y)
        lineTo(rect.right - inset, rect.bottom)
        lineTo(rect.left + inset, rect.bottom)
        lineTo(rect.left, rect.center.y)
        close()
    }
}

private val LabelPaddingX = 5.dp
private val LabelPaddingY = 2.dp

/** Clearance kept between an edge label and whatever it must not touch. */
private val LabelGap = 6.dp

private fun DrawScope.drawEdgeLabel(label: EdgeLabel, fill: Color) {
    if (label.vertical) {
        rotate(degrees = -90f, pivot = label.center) { drawHorizontalLabel(label, fill) }
    } else {
        drawHorizontalLabel(label, fill)
    }
}

private fun DrawScope.drawHorizontalLabel(label: EdgeLabel, fill: Color) {
    val text = label.layout
    val width = text.size.width.toFloat()
    val height = text.size.height.toFloat()
    val left = label.center.x - width / 2f
    val top = label.center.y - height / 2f
    val px = LabelPaddingX.toPx()
    val py = LabelPaddingY.toPx()
    drawRoundRect(
        color = fill,
        topLeft = Offset(left - px, top - py),
        size = Size(width + px * 2f, height + py * 2f),
        cornerRadius = CornerRadius(3.dp.toPx()),
    )
    drawText(text, topLeft = Offset(left, top))
}
