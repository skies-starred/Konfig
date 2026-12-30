package foo.starred.konfig.mixin.mixins;

import foo.starred.konfig.config.AbstractKonfig;
import foo.starred.konfig.registry.KonfigRegistry;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FontManager.class)
public abstract class FontManagerMixin {
    @Inject(method = "apply", at = @At("RETURN"))
    private void konfig$onFontReload(@Coerce Object preparations, ProfilerFiller profiler, CallbackInfo ci) {
        for (@NotNull AbstractKonfig konfig : KonfigRegistry.INSTANCE.getAll()) {
            konfig.getHud().constrain();
        }
    }
}
