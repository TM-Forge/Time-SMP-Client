package studio.timeandtime.timesmpclient.mixin;

import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Suppresses the vanilla "Chat messages can't be verified" toast.
 *
 * <p>Joining Time SMP (which runs {@code online-mode=false}) makes the client
 * show {@code SystemToastId.UNSECURE_SERVER_WARNING} because the server cannot
 * enforce secure chat. The warning is expected and useless on this server, so
 * the toast is dropped.
 *
 * <p>Only the {@code addToast} call inside {@link ClientPacketListener#handleLogin}
 * is redirected, and only for that one toast id — every other system toast
 * (low disk space, chunk save failure, pack copy failure, …) is passed through
 * untouched.
 */
@Mixin(ClientPacketListener.class)
public abstract class InsecureChatWarningMixin {

	@Redirect(method = "handleLogin", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/components/toasts/ToastManager;addToast(Lnet/minecraft/client/gui/components/toasts/Toast;)V"))
	private void timesmp$hideInsecureChatWarning(ToastManager manager, Toast toast) {
		if (toast instanceof SystemToast systemToast
				&& systemToast.getToken() == SystemToast.SystemToastId.UNSECURE_SERVER_WARNING) {
			return;
		}
		manager.addToast(toast);
	}
}
