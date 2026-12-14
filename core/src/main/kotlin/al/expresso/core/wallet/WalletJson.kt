package al.expresso.core.wallet

import al.expresso.core.model.Pass
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

object WalletJson {

    @Serializable
    private data class WalletFile(
        val app: String,
        val version: Int,
        val passes: List<Pass>,
    )

    private const val APP_ID = "expresso"
    private const val VERSION = 1

    private val json = Json {
        prettyPrint = true
        classDiscriminator = "passType"
    }

    fun encode(passes: List<Pass>): String = json.encodeToString(WalletFile.serializer(), WalletFile(APP_ID, VERSION, passes))

    fun decode(text: String): List<Pass> {
        val file = try {
            json.decodeFromString(WalletFile.serializer(), text)
        } catch (e: SerializationException) {
            throw WalletImportException("This file is not a valid Expresso wallet.", e)
        } catch (e: IllegalArgumentException) {
            throw WalletImportException("This file contains invalid data.", e)
        } catch (e: java.time.format.DateTimeParseException) {
            throw WalletImportException("This file contains an invalid date.", e)
        }
        if (file.app != APP_ID) throw WalletImportException("This file belongs to another app (\"${file.app}\").")
        if (file.version > VERSION) throw WalletImportException("This wallet file is from a newer version of Expresso.")
        file.passes.forEach { pass ->
            if (pass.code.isBlank()) throw WalletImportException("A pass in this file has no code.")
            if (pass.priceLek < 0) throw WalletImportException("Pass ${pass.code} has a negative price.")
        }
        return file.passes
    }
}
