package al.expresso.core.wallet

import al.expresso.core.model.Pass
import java.io.InputStream
import java.io.OutputStream
import java.time.LocalDateTime

class Wallet(private val storage: WalletStorage) {

    private val passes = mutableListOf<Pass>()

    init {
        passes.addAll(storage.load())
    }

    val all: List<Pass> get() = passes.toList()

    fun find(code: String): Pass? = passes.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) }

    fun add(pass: Pass) {
        require(find(pass.code) == null) { "A pass with code ${pass.code} is already in the wallet." }
        passes.add(pass)
        save()
    }

    fun recordScan(pass: Pass, now: LocalDateTime) {
        pass.onScanned(now)
        save()
    }

    fun removeExpired(now: LocalDateTime = LocalDateTime.now()): Int {
        val before = passes.size
        passes.removeAll { it.isExpired(now) }
        save()
        return before - passes.size
    }

    fun exportTo(output: OutputStream) {
        output.bufferedWriter().use { it.write(WalletJson.encode(passes)) }
    }

    fun importFrom(input: InputStream): Int {
        val text = try {
            input.bufferedReader().use { it.readText() }
        } catch (e: java.io.IOException) {
            throw WalletImportException("The file could not be read.", e)
        }
        val newPasses = WalletJson.decode(text)
            .distinctBy { it.code.uppercase() }
            .filter { find(it.code) == null }
        passes.addAll(newPasses)
        save()
        return newPasses.size
    }

    private fun save() = storage.save(passes)
}
