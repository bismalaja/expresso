package al.expresso.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import al.expresso.app.ui.theme.ExpressoTheme
import al.expresso.core.model.TransportType

@Composable
fun TransportBadge(type: TransportType, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(type.color(), CircleShape).padding(ExpressoTheme.spacing.sm),
        contentAlignment = Alignment.Center,
    ) {
        Icon(type.icon, contentDescription = null, tint = ExpressoTheme.colors.onTransport)
    }
}
