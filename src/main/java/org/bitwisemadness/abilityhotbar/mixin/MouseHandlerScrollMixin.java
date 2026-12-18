//? if fabric {
/*package org.bitwisemadness.abilityhotbar.mixin;

import net.minecraft.client.MouseHandler;
import org.bitwisemadness.abilityhotbar.client.HotbarInputHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/^*
 * Claims the raw GLFW scroll for the hotbar's modifier chords (2h-3c).
 *
 * <p>fabric-api 0.116.19 ships no raw-scroll event - the spec loaders'
 * {@code InputEvent.MouseScrollingEvent} has no fabric equivalent - so
 * the hook is a HEAD injection on {@code MouseHandler#onScroll} that
 * forwards the wheel delta to {@link HotbarInputHandler#onScroll} and
 * cancels the vanilla body only when the handler consumed the notch
 * (a selection sent, or a bar cycle claimed it either way). Plain wheel
 * never cancels, so vanilla's hotbar scrolling and every screen's wheel
 * behaviour stay untouched.</p>
 *
 * <p>Ownership caveat, documented on the handler too: the spec arms claim
 * the chord at {@code HIGHEST} event priority against Architectury's
 * bridge; a mixin has no priority lever against another mod's own scroll
 * mixin, so where another mod targets the same method at HEAD a one-notch
 * double-drive remains possible. Injections at HEAD compose (all handlers
 * run unless one cancels); cancelling here suppresses vanilla's own body
 * and every later-phase injection for this notch.</p>
 ^/
@Mixin(MouseHandler.class)
public abstract class MouseHandlerScrollMixin {

    /^*
     * @param window   the GLFW window the event arrived for
     * @param xOffset  the horizontal wheel delta (unused - the chords read
     *                 the vertical wheel, exactly like the spec arms)
     * @param yOffset  the vertical wheel delta (raw, sign-preserving: the
     *                 handler routes on its sign only)
     * @param ci       the callback - cancelled when the chord is claimed
     ^/
    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void abilityhotbar$onScroll(long window, double xOffset, double yOffset,
            CallbackInfo ci) {
        if (HotbarInputHandler.onScroll(yOffset)) {
            ci.cancel();
        }
    }
}

*///?}
