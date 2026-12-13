package studio.timeandtime.timesmpclient.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import studio.timeandtime.timesmpclient.TimeSmpClientConfig;

/**
 * Hides the chat HUD when the Quick Hub chat toggle has been switched off.
 *
 * <p>Only {@link Hud}'s chat overlay extraction is cancelled, so the chat
 * <em>screen</em> (opened with T / the chat key) still works normally and the
 * server's {@code chat_visibility} setting is never modified — messages keep
 * arriving and are simply not drawn on the HUD.
 */
@Mixin(Hud.class)
public abstract class ChatHudToggleMixin {

	@Inject(method = "extractChat", at = @At("HEAD"), cancellable = true)
	private void timesmp$hideChatOverlay(GuiGraphicsExtractor extractor, DeltaTracker delta, CallbackInfo ci) {
		if (TimeSmpClientConfig.isChatHudHidden()) {
			ci.cancel();
		}
	}
}
