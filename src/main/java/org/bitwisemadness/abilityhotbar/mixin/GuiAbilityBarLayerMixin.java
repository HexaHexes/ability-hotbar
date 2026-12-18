//? if fabric {
/*package org.bitwisemadness.abilityhotbar.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.bitwisemadness.abilityhotbar.client.AbilityBarLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/^*
 * Draws the ability bar <b>below</b> the vanilla hotbar on the Z axis
 * (2h-3d) - the fabric equivalent of the spec arms'
 * {@code registerBelow(VanillaGuiLayers.HOTBAR)} registration.
 *
 * <p><b>Why a mixin and not {@code HudRenderCallback}:</b> the callback in
 * fabric-api 0.116.19 fires from a TAIL injection on {@code Gui#render},
 * AFTER every vanilla layer including the hotbar, so a callback-registered
 * bar would draw OVER the vanilla hotbar wherever configs overlap -
 * inverting the documented spec-loader contract ("wherever the two overlap
 * the vanilla hotbar draws over ours"). This fabric-api line has no
 * {@code HudElementRegistry}/{@code HudLayerRegistrationCallback} to place
 * a layer, so the ordering is done here instead: the vanilla hotbar's own
 * layer body is {@code Gui#renderHotbarAndDecorations}, and a HEAD
 * injection on it draws the ability bar first, letting the hotbar draw
 * over ours exactly like the spec loaders. Method-targeted (no ordinal),
 * and the draw inherits {@code hideGui} and every transform the layered
 * draw applies.</p>
 *
 * <p>The draw body itself is {@link AbilityBarLayer#drawHud} - the same
 * guards (no player, no snapshot, hidden GUI) and the same provider and
 * stored paths the spec arms run; no other registration exists, so the bar
 * draws once per frame.</p>
 ^/
@Mixin(Gui.class)
public abstract class GuiAbilityBarLayerMixin {

    /^*
     * Draws the ability bar right before the vanilla hotbar's own draw,
     * keeping the spec loaders' below-hotbar Z-order (the vanilla hotbar
     * wins wherever the two overlap).
     *
     * @param gui   the draw context the layered draw passes through
     * @param delta the render-time delta tracker
     * @param ci    the callback - never cancelled (the hotbar must draw)
     ^/
    @Inject(method = "renderHotbarAndDecorations", at = @At("HEAD"))
    private void abilityhotbar$belowHotbar(GuiGraphics gui, DeltaTracker delta,
            CallbackInfo ci) {
        AbilityBarLayer.drawHud(gui, delta);
    }
}

*///?}
