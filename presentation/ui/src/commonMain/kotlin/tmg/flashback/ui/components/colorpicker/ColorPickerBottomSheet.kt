package tmg.flashback.ui.components.colorpicker

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import flashback.presentation.localisation.generated.resources.Res.string
import flashback.presentation.localisation.generated.resources.color_picker_title
import org.jetbrains.compose.resources.stringResource
import tmg.flashback.style.AppTheme
import tmg.flashback.style.ApplicationThemePreview
import tmg.flashback.style.preview.PreviewTheme
import tmg.flashback.style.text.TextHeadline1
import tmg.flashback.style.text.TextHeadline2
import tmg.flashback.style.text.TextHeadline3

/**
 * Colours shown in the picker. The UI adapts to the dimensions of this grid (rows x columns),
 * so to change it to 8x8 or 12x12 just add / remove rows and columns here.
 */
val colourGrid: List<List<Color>> = listOf(
    listOf(Color(0xFF000000), Color(0xFF1C1C1C), Color(0xFF393939), Color(0xFF555555), Color(0xFF717171), Color(0xFF8E8E8E), Color(0xFFAAAAAA), Color(0xFFC6C6C6), Color(0xFFE3E3E3), Color(0xFFFFFFFF)),
    listOf(Color(0xFFF7C9C9), Color(0xFFF7DFC9), Color(0xFFF7F1C9), Color(0xFFDDF7C9), Color(0xFFC9F7E0), Color(0xFFC9F7F7), Color(0xFFC9E0F7), Color(0xFFC9C9F7), Color(0xFFE8C9F7), Color(0xFFF7C9E8)),
    listOf(Color(0xFFF19D9D), Color(0xFFF1C49D), Color(0xFFF1E69D), Color(0xFFC0F19D), Color(0xFF9DF1C7), Color(0xFF9DF1F1), Color(0xFF9DC7F1), Color(0xFF9D9DF1), Color(0xFFD59DF1), Color(0xFFF19DD5)),
    listOf(Color(0xFFEB7070), Color(0xFFEBA970), Color(0xFFEBDA70), Color(0xFFA3EB70), Color(0xFF70EBAD), Color(0xFF70EBEB), Color(0xFF70ADEB), Color(0xFF7070EB), Color(0xFFC270EB), Color(0xFFEB70C2)),
    listOf(Color(0xFFE44444), Color(0xFFE48F44), Color(0xFFE4CF44), Color(0xFF87E444), Color(0xFF44E494), Color(0xFF44E4E4), Color(0xFF4494E4), Color(0xFF4444E4), Color(0xFFAF44E4), Color(0xFFE444AF)),
    listOf(Color(0xFFDF2020), Color(0xFFDF7920), Color(0xFFDFC620), Color(0xFF70DF20), Color(0xFF20DF80), Color(0xFF20DFDF), Color(0xFF207FDF), Color(0xFF2020DF), Color(0xFF9F20DF), Color(0xFFDF209F)),
    listOf(Color(0xFFBB1B1B), Color(0xFFBB661B), Color(0xFFBBA61B), Color(0xFF5EBB1B), Color(0xFF1BBB6B), Color(0xFF1BBBBB), Color(0xFF1B6BBB), Color(0xFF1B1BBB), Color(0xFF861BBB), Color(0xFFBB1B86)),
    listOf(Color(0xFF981616), Color(0xFF985216), Color(0xFF988616), Color(0xFF4C9816), Color(0xFF169857), Color(0xFF169898), Color(0xFF165798), Color(0xFF161698), Color(0xFF6C1698), Color(0xFF98166C)),
    listOf(Color(0xFF741111), Color(0xFF743F11), Color(0xFF746711), Color(0xFF3A7411), Color(0xFF117442), Color(0xFF117474), Color(0xFF114274), Color(0xFF111174), Color(0xFF531174), Color(0xFF741153)),
    listOf(Color(0xFF500B0B), Color(0xFF502C0B), Color(0xFF50470B), Color(0xFF28500B), Color(0xFF0B502E), Color(0xFF0B5050), Color(0xFF0B2E50), Color(0xFF0B0B50), Color(0xFF390B50), Color(0xFF500B39)),
)

/**
 * Minimum size of the clickable box for each colour.
 */
private val colourMinSize: Dp = 36.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorPickerBottomSheet(
    selected: Color?,
    show: MutableState<Boolean>,
    onColorSelected: (Color) -> Unit,
    modifier: Modifier = Modifier,
    title: String = stringResource(string.color_picker_title),
    colors: List<List<Color>> = colourGrid,
) {
    ModalBottomSheet(
        modifier = modifier,
        onDismissRequest = { show.value = false },
        containerColor = AppTheme.colors.surface,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        dragHandle = {
            Box(Modifier
                .padding(vertical = AppTheme.dimens.nsmall)
                .clip(RoundedCornerShape(4.dp))
                .background(AppTheme.colors.surfaceInverse)
                .size(width = 50.dp, height = 4.dp)
            )
        },
        content = {
            ColorPicker(
                title = title,
                selected = selected,
                colors = colors,
                onColorSelected = {
                    onColorSelected(it)
                    show.value = false
                }
            )
        }
    )
}

@Composable
private fun ColorPicker(
    title: String,
    selected: Color?,
    colors: List<List<Color>>,
    onColorSelected: (Color) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = AppTheme.dimens.medium,
                vertical = AppTheme.dimens.small
            )
    ) {
        TextHeadline1(
            text = title,
            modifier = Modifier.padding(bottom = AppTheme.dimens.medium)
        )
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val columns = colors.maxOfOrNull { it.size } ?: 1
            // Fill the available width, but never shrink below the minimum click size. If the
            // minimum can't fit, the grid scrolls horizontally.
            val cellSize = maxOf(colourMinSize, maxWidth / columns)
            Column(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = AppTheme.dimens.large)
            ) {
                colors.forEach { row ->
                    Row {
                        row.forEach { color ->
                            ColorCell(
                                color = color,
                                isSelected = color == selected,
                                size = cellSize,
                                onClick = { onColorSelected(color) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorCell(
    color: Color,
    isSelected: Boolean,
    size: Dp,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(size)
            .padding(2.dp)
            .clip(RoundedCornerShape(AppTheme.dimens.radiusSmall))
            .background(color)
            .border(1.dp, AppTheme.colors.outlineVariant, RoundedCornerShape(AppTheme.dimens.radiusSmall))
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            val tint = if (color.luminance() > 0.5f) Color.Black else Color.White
            Canvas(Modifier.size(20.dp)) {
                val stroke = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                val a = Offset(this.size.width * 0.1f, this.size.height * 0.55f)
                val b = Offset(this.size.width * 0.4f, this.size.height * 0.85f)
                val c = Offset(this.size.width * 0.92f, this.size.height * 0.2f)
                drawLine(tint, a, b, stroke.width, stroke.cap)
                drawLine(tint, b, c, stroke.width, stroke.cap)
            }
        }
    }
}

@PreviewTheme
@Composable
private fun PreviewColorPicker() {
    ApplicationThemePreview {
        Box(Modifier.background(AppTheme.colors.surface)) {
            ColorPicker(
                title = "Pick a colour",
                selected = colourGrid[3][2],
                colors = colourGrid,
                onColorSelected = { }
            )
        }
    }
}
