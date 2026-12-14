package al.expresso.core.wallet

import al.expresso.core.model.Pass
import java.io.File

interface WalletStorage {
    fun load(): List<Pass>
    fun save(passes: List<Pass>)
}

class JsonFileWalletStorage(private val file: File) : WalletStorage {

    override fun load(): List<Pass> =
        if (file.exists()) WalletJson.decode(file.readText()) else emptyList()

    override fun save(passes: List<Pass>) = file.writeText(WalletJson.encode(passes))
}

class InMemoryWalletStorage : WalletStorage {
    private var saved: List<Pass> = emptyList()
    override fun load(): List<Pass> = saved
    override fun save(passes: List<Pass>) { saved = passes.toList() }
}
