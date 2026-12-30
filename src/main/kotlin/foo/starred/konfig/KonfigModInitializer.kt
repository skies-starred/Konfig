@file:Suppress("ConstPropertyName")

package foo.starred.konfig

import net.fabricmc.api.ClientModInitializer
import org.slf4j.Logger
import org.slf4j.LoggerFactory

object KonfigModInitializer : ClientModInitializer {
    @JvmField
    val LOGGER: Logger = LoggerFactory.getLogger(Data.name)

    override fun onInitializeClient() {
        LOGGER.info("${Data.name} ${Data.version} initialised.")
    }

    object Data {
        const val version: String = /*$ mod_version*/ "2026.12.2"
        const val name: String = /*$ mod_name*/ "Konfig"
        const val id: String = /*$ mod_id*/ "konfig"
    }
}
