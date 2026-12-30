package foo.starred.konfig.mixin.mixins;

import foo.starred.konfig.config.AbstractKonfig;
import foo.starred.konfig.registry.KonfigRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if < 26.4
import net.minecraft.client.DeltaTracker;

@Mixin(Hud.class)
public abstract class HudMixin {
    @Inject(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    //? if >= 26.4 {
                    /*target = "Lnet/minecraft/client/gui/Hud;extractSleepOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"
                    *///?} else {
                    target = "Lnet/minecraft/client/gui/Hud;extractSleepOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"
                    //?}
            )
    )
    //~ if >= 26.4 'GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci' -> 'GuiGraphicsExtractor graphics, CallbackInfo ci'
    private void konfig$extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        for (@NotNull AbstractKonfig konfig : KonfigRegistry.INSTANCE.getAll()) {
            konfig.getHud().render(graphics);
        }
    }
}
