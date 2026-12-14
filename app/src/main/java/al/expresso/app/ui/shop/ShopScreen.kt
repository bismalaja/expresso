package al.expresso.app.ui.shop

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import al.expresso.app.R
import al.expresso.app.ui.components.ExpressoScreen
import al.expresso.app.ui.components.TransportBadge
import al.expresso.app.ui.components.label
import al.expresso.app.ui.theme.ExpressoTheme
import al.expresso.core.model.PassKind

@Composable
fun ShopScreen(
    viewModel: ShopViewModel,
    onBack: () -> Unit,
    onBought: (code: String) -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val spacing = ExpressoTheme.spacing

    ExpressoScreen(
        title = stringResource(R.string.shop_title),
        onBack = onBack,
        bottomBar = {
            Surface(tonalElevation = spacing.xs) {
                Row(
                    Modifier.fillMaxWidth().padding(spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.shop_total), style = MaterialTheme.typography.labelMedium)
                        Text(
                            state.priceLek?.let { stringResource(R.string.price_lek, it) } ?: stringResource(R.string.shop_pick_line),
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                    Button(
                        onClick = { viewModel.buy()?.let { onBought(it.code) } },
                        enabled = state.selectedLine != null,
                    ) { Text(stringResource(R.string.shop_buy)) }
                }
            }
        },
    ) { padding ->
        LazyColumn(Modifier.padding(padding)) {
            item { SectionTitle(stringResource(R.string.shop_pass_kind)) }
            item {
                Row(
                    Modifier.padding(horizontal = spacing.md),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    PassKind.entries.forEach { kind ->
                        FilterChip(
                            selected = kind == state.selectedKind,
                            onClick = { viewModel.selectKind(kind) },
                            label = { Text(stringResource(kind.label)) },
                        )
                    }
                }
            }
            item { SectionTitle(stringResource(R.string.shop_choose_line)) }
            items(state.lines, key = { it.id }) { line ->
                ListItem(
                    modifier = Modifier.clickable { viewModel.selectLine(line) },
                    supportingContent = {
                        Text(
                            stringResource(
                                R.string.shop_line_fare,
                                stringResource(line.transportType.label),
                                line.fareLek,
                            ),
                        )
                    },
                    leadingContent = {
                        TransportBadge(line.transportType)
                    },
                    trailingContent = {
                        RadioButton(selected = line == state.selectedLine, onClick = { viewModel.selectLine(line) })
                    },
                ) {
                    Text(line.name)
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(
            start = ExpressoTheme.spacing.md,
            end = ExpressoTheme.spacing.md,
            top = ExpressoTheme.spacing.md,
            bottom = ExpressoTheme.spacing.sm,
        ),
    )
}
