package io.github.devcrocod.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.devcrocod.components.interaction.collectIsActiveAsState
import io.github.devcrocod.components.interaction.focusRing
import io.github.devcrocod.components.interaction.interactive
import io.github.devcrocod.components.interaction.rememberInteractiveSource
import io.github.devcrocod.platform.copyToClipboard
import io.github.devcrocod.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private enum class CopyStatus(val label: String) { Idle("Copy"), Copied("Copied"), Failed("Failed") }

private val CopyButtonShape = RoundedCornerShape(4.dp)

@Composable
fun CodeBlock(
    filename: String?,
    code: String,
    modifier: Modifier = Modifier,
) {
    var copyStatus by remember { mutableStateOf(CopyStatus.Idle) }
    val scope = rememberCoroutineScope()
    val copySource = rememberInteractiveSource()
    val copyActive by copySource.collectIsActiveAsState()
    val isDark = tokens.isDark
    val annotated = remember(code, isDark) {
        highlightKotlin(code, if (isDark) CodeDarkPalette else CodeLightPalette)
    }
    val bg = if (isDark) CodeDarkPalette.bg else CodeLightPalette.bg
    val fg = if (isDark) CodeDarkPalette.fg else CodeLightPalette.fg
    val scrollNarrow = !windowSize.isExpanded

    LaunchedEffect(copyStatus) {
        if (copyStatus != CopyStatus.Idle) {
            delay(1200.milliseconds)
            copyStatus = CopyStatus.Idle
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(color = bg)
            .border(width = 1.dp, color = tokens.border),
    ) {
        if (filename != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = tokens.paper)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DisableSelection {
                    Text(text = filename, style = type.codeFilename, color = tokens.fg3)
                }
                Box(
                    modifier = Modifier
                        .focusRing(copySource, CopyButtonShape)
                        .border(
                            width = 1.dp,
                            color = if (copyActive) tokens.borderStrong else tokens.border,
                            shape = CopyButtonShape,
                        )
                        .background(color = tokens.paper, shape = CopyButtonShape)
                        .interactive(copySource) {
                            scope.launch {
                                copyStatus = if (copyToClipboard(code)) CopyStatus.Copied else CopyStatus.Failed
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    DisableSelection {
                        Text(
                            text = copyStatus.label,
                            style = type.codeFilename.copy(fontSize = 11.sp),
                            color = if (copyActive) tokens.fg1 else tokens.fg2,
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = tokens.border)
        }
        SelectionContainer {
            val scrollState = rememberScrollState()
            val codeBox: @Composable () -> Unit = {
                Text(
                    text = annotated,
                    style = type.codeBlock,
                    color = fg,
                    softWrap = !scrollNarrow,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                )
            }
            if (scrollNarrow) {
                Box(modifier = Modifier.fillMaxWidth().horizontalScroll(scrollState)) {
                    codeBox()
                }
            } else {
                Box(modifier = Modifier.fillMaxWidth()) {
                    codeBox()
                }
            }
        }
    }
}
