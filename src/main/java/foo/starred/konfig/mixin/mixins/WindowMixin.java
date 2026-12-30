package foo.starred.konfig.mixin.mixins;

import com.mojang.blaze3d.platform.Window;
import foo.starred.konfig.config.AbstractKonfig;
import foo.starred.konfig.registry.KonfigRegistry;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Window.class)
public abstract class WindowMixin {
    @Inject(method = "setGuiScale", at = @At("RETURN"))
    private void konfig$setGuiScale(int guiScale, CallbackInfo ci) {
        for (@NotNull AbstractKonfig konfig : KonfigRegistry.INSTANCE.getAll()) {
            konfig.getHud().compute();
        }
    }
}
