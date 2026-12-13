package studio.timeandtime.timesmpclient;

import net.fabricmc.loader.api.FabricLoader;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Tiny persistent settings file for the client mod ({@code config/timesmp-client.properties}).
 *
 * <p>Currently only remembers whether the chat HUD is hidden by the Quick Hub
 * toggle, so the choice survives restarts. Only the HUD <em>rendering</em> is
 * affected: the server-side {@code chat_visibility} option is never touched.
 */
public final class TimeSmpClientConfig {
	private static final String FILE_NAME = "timesmp-client.properties";
	private static final String KEY_CHAT_HIDDEN = "chatHudHidden";

	private static boolean chatHudHidden;
	private static boolean loaded;

	private TimeSmpClientConfig() {
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
	}

	private static synchronized void ensureLoaded() {
		if (loaded) return;
		loaded = true;
		Path file = file();
		if (!Files.exists(file)) {
			chatHudHidden = false;
			return;
		}
		Properties props = new Properties();
		try (BufferedReader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			props.load(in);
			chatHudHidden = Boolean.parseBoolean(props.getProperty(KEY_CHAT_HIDDEN, "false").trim());
		} catch (Exception e) {
			chatHudHidden = false;
			TimeSmpClient.LOGGER.warn("[timesmp-client] Could not read {}: {}", file, e.getMessage());
		}
	}

	/** Whether the chat HUD should be hidden. */
	public static synchronized boolean isChatHudHidden() {
		ensureLoaded();
		return chatHudHidden;
	}

	/** Persists the chat HUD visibility choice. */
	public static synchronized void setChatHudHidden(boolean hidden) {
		ensureLoaded();
		chatHudHidden = hidden;
		save();
	}

	/** Flips the chat HUD visibility and returns the new value. */
	public static synchronized boolean toggleChatHud() {
		ensureLoaded();
		chatHudHidden = !chatHudHidden;
		save();
		return chatHudHidden;
	}

	private static void save() {
		Path file = file();
		Properties props = new Properties();
		// Preserve any other keys the file may already hold.
		if (Files.exists(file)) {
			try (BufferedReader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
				props.load(in);
			} catch (IOException ignored) {
				// Start from an empty set rather than failing the write.
			}
		}
		props.setProperty(KEY_CHAT_HIDDEN, Boolean.toString(chatHudHidden));
		try {
			Path parent = file.getParent();
			if (parent != null) Files.createDirectories(parent);
			try (BufferedWriter out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
				props.store(out, "Time SMP client settings");
			}
		} catch (IOException e) {
			TimeSmpClient.LOGGER.warn("[timesmp-client] Could not write {}: {}", file, e.getMessage());
		}
	}
}
