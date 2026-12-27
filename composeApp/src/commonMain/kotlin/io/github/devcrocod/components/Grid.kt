package io.github.devcrocod.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.LayoutScopeMarker
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.ParentDataModifier
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import io.github.devcrocod.theme.Spacing
import io.github.devcrocod.theme.WindowSize
import io.github.devcrocod.theme.gridGap
import io.github.devcrocod.theme.pick
import io.github.devcrocod.theme.windowSize

/** Where a child of [Grid] says how many of the grid's columns it takes. */
@LayoutScopeMarker
@Immutable
interface GridScope {
    /**
     * The number of columns the child takes at each window size; [Grid] has 4, 8 and 12 of them.
     * A child that asks for more than there are gets the whole row. Zero leaves the child out at that size.
     * A child with no span takes one column.
     */
    fun Modifier.span(compact: Int, medium: Int, expanded: Int): Modifier
}

/** An empty cell that shifts what follows it by [expanded] columns in a wide window, and is not there in others. */
@Composable
fun GridScope.GridOffset(expanded: Int) {
    Box(Modifier.span(compact = 0, medium = 0, expanded = expanded))
}

internal data class GridSpan(val compact: Int, val medium: Int, val expanded: Int) : ParentDataModifier {
    override fun Density.modifyParentData(parentData: Any?): Any = this@GridSpan

    fun columnsAt(windowSize: WindowSize, totalColumns: Int): Int =
        windowSize.pick(compact, medium, expanded).coerceIn(0, totalColumns)
}

private val SingleColumn = GridSpan(1, 1, 1)

private object GridScopeInstance : GridScope {
    override fun Modifier.span(compact: Int, medium: Int, expanded: Int): Modifier =
        this.then(GridSpan(compact, medium, expanded))
}

/**
 * Lays its children out in rows on a grid of 4, 8 or 12 columns, by window size. A child that does not fit
 * into what is left of a row starts the next one, and every child of a row gets the height of the tallest.
 *
 * @param gap the space between columns, and between rows too unless [rowGap] says otherwise.
 */
@Composable
fun Grid(
    modifier: Modifier = Modifier,
    gap: Dp = gridGap(),
    rowGap: Dp = gap,
    content: @Composable GridScope.() -> Unit,
) {
    val ws = windowSize
    val totalCols = ws.pick(Spacing.GridColumnsCompact, Spacing.GridColumnsMedium, Spacing.GridColumnsLarge)
    Layout(
        modifier = modifier,
        content = { GridScopeInstance.content() },
    ) { measurables, constraints ->
        val gapPx = gap.roundToPx()
        val rowGapPx = rowGap.roundToPx()
        val maxWidth = constraints.maxWidth
        val colWidth = ((maxWidth - (totalCols - 1) * gapPx) / totalCols).coerceAtLeast(0)

        val spans = measurables.map { (it.parentData as? GridSpan ?: SingleColumn).columnsAt(ws, totalCols) }
        val widths = spans.map { span -> span * colWidth + (span - 1).coerceAtLeast(0) * gapPx }

        // A child with no columns at this size gets into no row: it is neither measured nor placed.
        val rows = mutableListOf<MutableList<Int>>()
        var columnsTaken = 0
        for (i in measurables.indices) {
            val span = spans[i]
            if (span == 0) continue
            if (rows.isEmpty() || columnsTaken + span > totalCols) {
                rows += mutableListOf<Int>()
                columnsTaken = 0
            }
            rows.last() += i
            columnsTaken += span
        }

        val rowHeights = rows.map { row -> row.maxOf { measurables[it].minIntrinsicHeight(widths[it]) } }
        val placeables = rows.mapIndexed { r, row ->
            row.map { measurables[it].measure(Constraints.fixed(widths[it], rowHeights[r])) }
        }
        val height = rowHeights.sum() + (rows.size - 1).coerceAtLeast(0) * rowGapPx

        layout(maxWidth, height) {
            var y = 0
            rows.forEachIndexed { r, row ->
                var column = 0
                row.forEachIndexed { k, i ->
                    placeables[r][k].place(x = column * (colWidth + gapPx), y = y)
                    column += spans[i]
                }
                y += rowHeights[r] + rowGapPx
            }
        }
    }
}
