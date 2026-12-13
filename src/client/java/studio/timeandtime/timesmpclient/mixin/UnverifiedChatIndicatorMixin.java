package studio.timeandtime.timesmpclient.mixin;

import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import studio.timeandtime.timesmpclient.TimeSmpClient;

/**
 * Hides the vanilla "unverified message" chat indicator on Time SMP.
 *
 * <p>Time SMP runs with {@code online-mode=false}, so every player message is
 * {@code ChatTrustLevel.NOT_SECURE} and carries {@link GuiMessageTag#chatNotSecure()}
 * — the coloured bar at the left of each line whose tooltip reads
 * "Unverified message. Cannot be reported." On this server the marker is just
 * noise, so the tag is dropped before the message reaches the HUD.
 *
 * <p>Player messages all funnel through {@code ChatComponent.addPlayerMessage},
 * so nulling that one argument covers the HUD and the chat screen alike. Other
 * tags (modified, error, system) are left untouched, and nothing is changed
 * when the current server is not Time SMP.
 */
@Mixin(ChatComponent.class)
public abstract class UnverifiedChatIndicatorMixin {

	@ModifyVariable(method = "addPlayerMessage", at = @At("HEAD"), argsOnly = true, index = 3)
	private GuiMessageTag timesmp$hideUnverifiedIndicator(GuiMessageTag tag) {
		if (TimeSmpClient.isOnTimeSmp() && tag == GuiMessageTag.chatNotSecure()) {
			return null;
		}
		return tag;
	}
}
