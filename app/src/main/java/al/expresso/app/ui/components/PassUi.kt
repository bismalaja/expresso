package al.expresso.app.ui.components

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Subway
import androidx.compose.material.icons.filled.Train
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import al.expresso.app.R
import al.expresso.app.ui.theme.ExpressoTheme
import al.expresso.core.model.Pass
import al.expresso.core.model.PassKind
import al.expresso.core.model.SingleRidePass
import al.expresso.core.model.TransportType
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

enum class PassStatus(@StringRes val label: Int) {
    READY(R.string.status_ready),
    ACTIVE(R.string.status_active),
    USED(R.string.status_used),
    EXPIRED(R.string.status_expired),
}

fun Pass.status(now: LocalDateTime): PassStatus = when {
    isExpired(now) -> if (this is SingleRidePass) PassStatus.USED else PassStatus.EXPIRED
    firstScanAt == null -> PassStatus.READY
    else -> PassStatus.ACTIVE
}

@Composable
fun PassStatus.color(): Color = when (this) {
    PassStatus.READY -> ExpressoTheme.colors.statusReady
    PassStatus.ACTIVE -> ExpressoTheme.colors.statusActive
    PassStatus.USED, PassStatus.EXPIRED -> ExpressoTheme.colors.statusExpired
}

@Composable
fun TransportType.color(): Color = when (this) {
    TransportType.BUS -> ExpressoTheme.colors.bus
    TransportType.METRO -> ExpressoTheme.colors.metro
    TransportType.TRAIN -> ExpressoTheme.colors.train
}

val TransportType.icon: ImageVector
    get() = when (this) {
        TransportType.BUS -> Icons.Filled.DirectionsBus
        TransportType.METRO -> Icons.Filled.Subway
        TransportType.TRAIN -> Icons.Filled.Train
    }

@get:StringRes
val TransportType.label: Int
    get() = when (this) {
        TransportType.BUS -> R.string.type_bus
        TransportType.METRO -> R.string.type_metro
        TransportType.TRAIN -> R.string.type_train
    }

@get:StringRes
val PassKind.label: Int
    get() = when (this) {
        PassKind.SINGLE_RIDE -> R.string.kind_single
        PassKind.DAY -> R.string.kind_day
        PassKind.MONTHLY -> R.string.kind_monthly
    }

private val shortFormat = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm")

fun LocalDateTime.formatShort(): String = format(shortFormat)
