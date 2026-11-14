package app.kyoku.viewer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RichTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kyoku.booru.Note
import kotlinx.coroutines.launch

private val NoteShape = RoundedCornerShape(6.dp)

@Composable
fun NoteLayer(notes: List<Note>, imageWidth: Int, imageHeight: Int, mode: NoteMode, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val scaleX = maxWidth / imageWidth
        val scaleY = maxHeight / imageHeight
        notes.forEach { note ->
            NoteBox(
                note = note,
                inline = mode == NoteMode.Inline,
                modifier = Modifier
                    .offset(scaleX * note.x, scaleY * note.y)
                    .size(scaleX * note.width, scaleY * note.height),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoteBox(note: Note, inline: Boolean, modifier: Modifier = Modifier) {
    val text = remember(note.body) { AnnotatedString.fromHtml(note.body) }
    val tooltipState = rememberTooltipState(isPersistent = true)
    val scope = rememberCoroutineScope()
    val accent = MaterialTheme.colorScheme.primary

    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
        tooltip = { RichTooltip { Text(text) } },
        state = tooltipState,
        enableUserInput = false,
        modifier = modifier,
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .clip(NoteShape)
                .background(if (inline) Color.White.copy(alpha = 0.95f) else accent.copy(alpha = 0.18f))
                .border(1.5.dp, if (inline) accent else Color.White.copy(alpha = 0.85f), NoteShape)
                .clickable { scope.launch { tooltipState.show() } },
        ) {
            if (inline) {
                BasicText(
                    text = text,
                    style = TextStyle(color = Color.Black, textAlign = TextAlign.Center),
                    autoSize = TextAutoSize.StepBased(minFontSize = 5.sp, maxFontSize = 18.sp),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(2.dp),
                )
            }
        }
    }
}
