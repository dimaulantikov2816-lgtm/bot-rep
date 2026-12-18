package dev.astra.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import dev.astra.AstraFusionClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class ScreenRedirectMixin {
    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void astrafusion$replaceLegacyMenus(Screen screen, CallbackInfo ci) {
        if (screen != null) {
            String name = screen.getClass().getName();
            if (name.equals("dev.aquavisuals.gui.AquaMenuScreen") || name.equals("dev.anchormacro.SettingsScreen")) {
                ((MinecraftClient) (Object) this).setScreen(new AstraFusionClient.Panel());
                ci.cancel();
            }
        }
    }
}
