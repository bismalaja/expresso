package al.expresso.app.ui.wallet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonSkippableComposable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import al.expresso.app.R
import al.expresso.app.ui.components.ExpressoScreen
import al.expresso.app.ui.components.PassCard
import al.expresso.app.ui.components.QrCode
import al.expresso.app.ui.components.formatShort
import al.expresso.app.ui.theme.ExpressoTheme
import al.expresso.core.model.Pass
import al.expresso.core.model.SingleRidePass
import java.time.LocalDateTime

@Composable
fun PassDetailScreen(code: String, viewModel: WalletViewModel, onBack: () -> Unit) {
    val snapshot by viewModel.state.collectAsState()
    val pass = snapshot.passes.firstOrNull { it.code == code }

    ExpressoScreen(title = stringResource(R.string.pass_details), onBack = onBack) { padding ->
        if (pass == null) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.pass_not_found))
            }
        } else {
            PassDetailContent(pass, Modifier.padding(padding))
        }
    }
}

@NonSkippableComposable
@Composable
private fun PassDetailContent(pass: Pass, modifier: Modifier = Modifier) {
    val now = LocalDateTime.now()
    val spacing = ExpressoTheme.spacing
    val validUntilText = pass.validUntil()?.formatShort()
        ?: stringResource(if (pass is SingleRidePass) R.string.valid_one_ride else R.string.valid_after_first_scan)

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(spacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        PassCard(pass, now)
        Surface(shape = RoundedCornerShape(ExpressoTheme.dimens.cardCorner), color = ExpressoTheme.colors.qrLight) {
            QrCode(pass.code, Modifier.padding(spacing.md).size(ExpressoTheme.dimens.qrSize))
        }
        Text(pass.validate(now).message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        InfoRow(stringResource(R.string.label_price), stringResource(R.string.price_lek, pass.priceLek))
        InfoRow(stringResource(R.string.label_purchased), pass.purchasedAt.formatShort())
        InfoRow(
            stringResource(R.string.label_first_scan),
            pass.firstScanAt?.formatShort() ?: stringResource(R.string.not_used_yet),
        )
        InfoRow(stringResource(R.string.label_valid_until), validUntilText)
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}
