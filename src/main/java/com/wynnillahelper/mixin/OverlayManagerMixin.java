package com.wynnillahelper.mixin;

import com.wynnillahelper.HelperController;
import com.wynnillahelper.WynnillaHelperClient;
import com.wynntils.core.consumers.overlays.OverlayManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hooks Wynntils' overlay system at the point where it recalculates its nine screen sections
 * (window resize, GUI scale change, game load). Positions are stored relative to those sections,
 * so this is exactly when the Wynnilla info box needs repositioning.
 *
 * The target is a Wynntils class, not a Minecraft one, hence remap = false. The injection is
 * optional (require = 0): if Wynntils renames the method, the helper still notices size changes
 * on the next tick instead of crashing the game.
 */
@Mixin(value = OverlayManager.class, remap = false)
public abstract class OverlayManagerMixin {
    @Inject(method = "calculateSections", at = @At("TAIL"), remap = false, require = 0)
    private void wynnillahelper$afterCalculateSections(CallbackInfo ci) {
        HelperController controller = WynnillaHelperClient.controller();
        if (controller != null) {
            controller.requestRelayout();
        }
    }
}
