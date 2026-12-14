package al.expresso.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonSkippableComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import al.expresso.app.ui.theme.ExpressoTheme
import al.expresso.core.model.Pass
import java.time.LocalDateTime

@NonSkippableComposable
@Composable
fun PassCard(
    pass: Pass,
    now: LocalDateTime,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(ExpressoTheme.dimens.cardCorner)
    val colors = CardDefaults.cardColors(
        containerColor = pass.transportType.color(),
        contentColor = ExpressoTheme.colors.onTransport,
    )
    val cardModifier = modifier.fillMaxWidth().heightIn(min = ExpressoTheme.dimens.cardMinHeight)

    if (onClick != null) {
        Card(onClick = onClick, modifier = cardModifier, shape = shape, colors = colors) { PassCardContent(pass, now) }
    } else {
        Card(modifier = cardModifier, shape = shape, colors = colors) { PassCardContent(pass, now) }
    }
}

@Composable
private fun ColumnScope.PassCardContent(pass: Pass, now: LocalDateTime) {
    val spacing = ExpressoTheme.spacing
    Column(Modifier.padding(spacing.md)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(pass.transportType.icon, contentDescription = null)
            Spacer(Modifier.width(spacing.sm))
            Text(stringResource(pass.transportType.label), style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.weight(1f))
            StatusBadge(pass.status(now))
        }
        Spacer(Modifier.height(spacing.sm))
        Text(pass.lineName, style = MaterialTheme.typography.titleLarge)
        Text(stringResource(pass.kind.label), style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(spacing.md))
        Text(pass.code, style = MaterialTheme.typography.titleMedium, fontFamily = FontFamily.Monospace)
    }
}

@Composable
fun StatusBadge(status: PassStatus) {
    Surface(shape = CircleShape, color = ExpressoTheme.colors.statusBadge, contentColor = status.color()) {
        Text(
            text = stringResource(status.label),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = ExpressoTheme.spacing.sm, vertical = ExpressoTheme.spacing.xs),
        )
    }
}
