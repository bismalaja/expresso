package al.expresso.app.ui.gate

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Nfc
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import al.expresso.app.R
import al.expresso.app.ui.components.ExpressoScreen
import al.expresso.app.ui.components.PassCard
import al.expresso.app.ui.components.TransportBadge
import al.expresso.app.ui.components.label
import al.expresso.app.ui.gate.GateViewModel.ReaderState
import al.expresso.app.ui.theme.ExpressoTheme
import al.expresso.core.gate.Gate
import al.expresso.core.model.ValidationResult
import java.time.LocalDateTime

@Composable
fun GateScreen(viewModel: GateViewModel) {
    val state by viewModel.state.collectAsState()
    val wallet by viewModel.wallet.collectAsState()
    val spacing = ExpressoTheme.spacing

    val scrollState = rememberScrollState()

    LaunchedEffect(state.reader) {
        if (state.reader is ReaderState.Done) {
            withFrameNanos { }
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    ExpressoScreen(title = stringResource(R.string.gate_title)) { padding ->
        val now = LocalDateTime.now()
        Column(
            modifier = Modifier.padding(padding).verticalScroll(scrollState).padding(vertical = spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            SectionTitle(stringResource(R.string.gate_choose_gate))
            GatePicker(state.gates, state.selectedGate, onSelect = viewModel::selectGate)

            SectionTitle(stringResource(R.string.gate_choose_pass))
            if (wallet.passes.isEmpty()) {
                Text(
                    stringResource(R.string.gate_no_passes),
                    modifier = Modifier.padding(horizontal = spacing.md),
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = spacing.md),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    items(wallet.passes, key = { it.code }) { pass ->
                        val selected = pass.code == state.selectedPassCode
                        val borderModifier = if (selected) {
                            Modifier.border(
                                ExpressoTheme.dimens.selectedBorder,
                                MaterialTheme.colorScheme.onSurface,
                                RoundedCornerShape(ExpressoTheme.dimens.cardCorner),
                            )
                        } else {
                            Modifier
                        }
                        PassCard(
                            pass = pass,
                            now = now,
                            modifier = Modifier.width(ExpressoTheme.dimens.passPickerWidth).then(borderModifier),
                            onClick = { viewModel.selectPass(pass.code) },
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.md),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                NfcReader(reading = state.reader == ReaderState.Reading)
                Button(
                    onClick = viewModel::tap,
                    enabled = state.selectedGate != null && state.selectedPassCode != null &&
                        state.reader != ReaderState.Reading,
                ) {
                    Text(
                        stringResource(
                            if (state.reader == ReaderState.Reading) R.string.gate_reading else R.string.gate_tap,
                        ),
                    )
                }
                when (val reader = state.reader) {
                    is ReaderState.Done -> ResultCard(reader.result)
                    else -> if (state.selectedPassCode == null && wallet.passes.isNotEmpty()) {
                        Text(
                            stringResource(R.string.gate_pick_pass_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GatePicker(gates: List<Gate>, selected: Gate?, onSelect: (Gate) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val spacing = ExpressoTheme.spacing
    Box(Modifier.padding(horizontal = spacing.md)) {
        OutlinedCard(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(spacing.md), verticalAlignment = Alignment.CenterVertically) {
                if (selected != null) {
                    TransportBadge(selected.line.transportType)
                    Spacer(Modifier.width(spacing.md))
                    Column(Modifier.weight(1f)) {
                        Text(selected.stationName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            stringResource(
                                R.string.gate_line,
                                stringResource(selected.line.transportType.label),
                                selected.line.name,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                TextButton(onClick = { expanded = true }) { Text(stringResource(R.string.gate_change)) }
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            gates.forEach { gate ->
                DropdownMenuItem(
                    text = { Text("${gate.stationName} · ${gate.line.name}") },
                    leadingIcon = { TransportBadge(gate.line.transportType) },
                    onClick = {
                        onSelect(gate)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun NfcReader(reading: Boolean) {
    val pulse = rememberInfiniteTransition(label = "nfc-pulse")
    val scale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 500), RepeatMode.Reverse),
        label = "nfc-scale",
    )
    Box(
        modifier = Modifier
            .size(ExpressoTheme.dimens.readerSize)
            .scale(if (reading) scale else 1f)
            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Icons.Filled.Nfc,
            contentDescription = null,
            modifier = Modifier.size(ExpressoTheme.dimens.readerIcon),
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@Composable
private fun ResultCard(result: ValidationResult) {
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(result) { haptics.performHapticFeedback(HapticFeedbackType.LongPress) }

    val accepted = result.isAccepted
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(ExpressoTheme.dimens.cardCorner),
        colors = CardDefaults.cardColors(
            containerColor = if (accepted) ExpressoTheme.colors.gateAccepted else ExpressoTheme.colors.gateRejected,
            contentColor = ExpressoTheme.colors.onGateResult,
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(ExpressoTheme.spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                if (accepted) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                contentDescription = null,
                modifier = Modifier.size(ExpressoTheme.dimens.readerIcon),
            )
            Text(
                stringResource(if (accepted) R.string.gate_accepted else R.string.gate_rejected),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(result.message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = ExpressoTheme.spacing.md),
    )
}
