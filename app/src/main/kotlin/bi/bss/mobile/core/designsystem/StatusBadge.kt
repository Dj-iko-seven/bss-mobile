package bi.bss.mobile.core.designsystem

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import bi.bss.mobile.ui.theme.BssAmber
import bi.bss.mobile.ui.theme.BssAmberBg
import bi.bss.mobile.ui.theme.BssGreen
import bi.bss.mobile.ui.theme.BssGreenLight
import bi.bss.mobile.ui.theme.BssInfo
import bi.bss.mobile.ui.theme.BssInfoBg
import bi.bss.mobile.ui.theme.BssRed

@Composable
fun BssStatusBadge(label: String, tone: StatusTone, modifier: Modifier = Modifier) {
    val (bg, fg) = when (tone) {
        StatusTone.SUCCESS -> BssGreenLight to BssGreen
        StatusTone.WARNING -> BssAmberBg to BssAmber
        StatusTone.ERROR -> MaterialTheme.colorScheme.errorContainer to BssRed
        StatusTone.INFO -> BssInfoBg to BssInfo
        StatusTone.NEUTRAL -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(color = bg, contentColor = fg, shape = RoundedCornerShape(999.dp), modifier = modifier) {
        Text(label, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelMedium)
    }
}

enum class StatusTone { SUCCESS, WARNING, ERROR, INFO, NEUTRAL }
