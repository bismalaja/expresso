package al.expresso.app.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import al.expresso.app.R
import al.expresso.app.data.AppSettings
import al.expresso.app.ui.asString
import al.expresso.app.ui.components.ExpressoScreen
import al.expresso.app.ui.theme.ExpressoTheme
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val message by viewModel.message.collectAsState()
    val messageText = message?.asString()
    val taxiChance by viewModel.taxiChance.collectAsState()
    val nextTripTaxi by viewModel.nextTripTaxi.collectAsState()

    LaunchedEffect(messageText) {
        if (messageText != null) {
            viewModel.messageShown()
            snackbar.showSnackbar(messageText)
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) viewModel.export(runCatching { context.contentResolver.openOutputStream(uri) }.getOrNull())
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.import(runCatching { context.contentResolver.openInputStream(uri) }.getOrNull())
    }

    ExpressoScreen(title = stringResource(R.string.tab_settings), snackbarHostState = snackbar) { padding ->
        Column(Modifier.padding(padding).verticalScroll(rememberScrollState())) {
            Text(
                stringResource(R.string.settings_wallet_section),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(ExpressoTheme.spacing.md),
            )
            SettingsRow(Icons.Filled.Upload, R.string.export_wallet, R.string.export_wallet_desc) {
                exportLauncher.launch("expresso-wallet.json")
            }
            SettingsRow(Icons.Filled.Download, R.string.import_wallet, R.string.import_wallet_desc) {
                importLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream"))
            }
            SettingsRow(Icons.Filled.DeleteSweep, R.string.remove_expired, R.string.remove_expired_desc) {
                viewModel.removeExpired()
            }
            SettingsRow(Icons.Filled.AutoAwesome, R.string.demo_wallet, R.string.demo_wallet_desc) {
                viewModel.loadDemoWallet()
            }

            Text(
                stringResource(R.string.settings_trip_section),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(ExpressoTheme.spacing.md),
            )
            ListItem(
                supportingContent = { Text(stringResource(R.string.taxi_chance_desc, (taxiChance * 100).roundToInt())) },
                leadingContent = { Icon(Icons.Filled.Casino, contentDescription = null) },
            ) {
                Text(stringResource(R.string.taxi_chance))
            }
            Slider(
                value = taxiChance,
                onValueChange = { viewModel.setTaxiChance((it * 20).roundToInt() / 20f) },
                valueRange = 0f..AppSettings.MAX_TAXI_CHANCE,
                steps = 9,
                modifier = Modifier.padding(horizontal = ExpressoTheme.spacing.md),
            )
            ListItem(
                modifier = Modifier.clickable { viewModel.setNextTripTaxi(!nextTripTaxi) },
                supportingContent = { Text(stringResource(R.string.next_trip_taxi_desc)) },
                leadingContent = { Icon(Icons.Filled.LocalTaxi, contentDescription = null) },
                trailingContent = { Switch(checked = nextTripTaxi, onCheckedChange = viewModel::setNextTripTaxi) },
            ) {
                Text(stringResource(R.string.next_trip_taxi))
            }
        }
    }
}

@Composable
private fun SettingsRow(icon: ImageVector, title: Int, description: Int, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        supportingContent = { Text(stringResource(description)) },
        leadingContent = { Icon(icon, contentDescription = null) },
    ) {
        Text(stringResource(title))
    }
}
