package al.expresso.app.ui.wallet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import al.expresso.app.R
import al.expresso.app.ui.components.ExpressoScreen
import al.expresso.app.ui.components.PassCard
import al.expresso.app.ui.theme.ExpressoTheme
import al.expresso.core.model.Pass
import java.time.LocalDateTime

@Composable
fun WalletScreen(
    viewModel: WalletViewModel,
    onBuyPass: () -> Unit,
    onOpenPass: (code: String) -> Unit,
) {
    val snapshot by viewModel.state.collectAsState()

    ExpressoScreen(
        title = stringResource(R.string.tab_wallet),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onBuyPass,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.buy_pass)) },
            )
        },
    ) { padding ->
        val now = LocalDateTime.now()
        val passes = snapshot.passes.sortedWith(compareBy<Pass> { it.isExpired(now) }.thenByDescending { it.purchasedAt })
        if (passes.isEmpty()) {
            EmptyWallet(Modifier.padding(padding))
        } else {
            val spacing = ExpressoTheme.spacing
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                items(passes, key = { it.code }) { pass ->
                    PassCard(pass, now, onClick = { onOpenPass(pass.code) })
                }
                item { Spacer(Modifier.height(ExpressoTheme.dimens.fabClearance)) }
            }
        }
    }
}

@Composable
private fun EmptyWallet(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().padding(ExpressoTheme.spacing.xl), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Filled.AccountBalanceWallet,
                contentDescription = null,
                modifier = Modifier.size(ExpressoTheme.dimens.emptyIcon),
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(ExpressoTheme.spacing.md))
            Text(stringResource(R.string.wallet_empty_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.wallet_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}
