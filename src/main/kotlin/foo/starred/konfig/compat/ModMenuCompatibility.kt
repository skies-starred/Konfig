package foo.starred.konfig.compat

import com.terraformersmc.modmenu.api.ConfigScreenFactory
import com.terraformersmc.modmenu.api.ModMenuApi
import foo.starred.konfig.registry.KonfigRegistry

object ModMenuCompatibility : ModMenuApi {
    override fun getProvidedConfigScreenFactories(): Map<String, ConfigScreenFactory<*>> {
        return KonfigRegistry.all.associate { it.id to ConfigScreenFactory { _ -> it.ui } }
    }
}
