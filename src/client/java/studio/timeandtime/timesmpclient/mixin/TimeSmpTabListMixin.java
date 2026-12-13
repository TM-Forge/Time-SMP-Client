package studio.timeandtime.timesmpclient.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import studio.timeandtime.timesmpclient.TimeSmpClient;

import java.util.Locale;

/**
 * Marks the current server as Time SMP from its tab-list header.
 *
 * <p>Time SMP writes {@code "§6§lTime SMP §7(<n> ออนไลน์)"} into the tab header
 * (see the server's {@code TabListManager}), which is the same signal the TML
 * Android client uses for its SMP hub. Recording it here lets other mixins apply
 * Time-SMP-only tweaks without guessing from the address.
 *
 * <p>The flag is cleared on disconnect by {@link TimeSmpClient}.
 */
@Mixin(ClientPacketListener.class)
public abstract class TimeSmpTabListMixin {

	@Inject(method = "handleTabListCustomisation", at = @At("HEAD"))
	private void timesmp$detectServer(ClientboundTabListPacket packet, CallbackInfo ci) {
		String low = packet.header().getString().toLowerCase(Locale.ROOT);
		TimeSmpClient.setOnTimeSmp(low.contains("time smp") || low.contains("timesmp"));
	}
}
