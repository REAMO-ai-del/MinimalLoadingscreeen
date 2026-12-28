package com.minimalloadingscreen;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Settings read once at startup. This class has no Minecraft dependencies. */
public final class ModConfig {
	public boolean enabled = true;
	public boolean progressBar = true;
	public boolean backgroundInteraction = true;
	public int barHeight = 3;
	public int startColor = 0xFF8B5CF6;
	public int endColor = 0xFF3B82F6;
	public int trackColor = 0x99101018;

	private static final String DEFAULT_FILE = """
			# MinimalLoadingScreen. Restart the game after editing.
			enabled=true
			progressBar=true
			# Allow clicks on safe menus while resources reload
			backgroundInteraction=true
			# Height in real screen pixels (1-16)
			barHeight=3
			# Colors: #RRGGBB or #AARRGGBB (AA = opacity)
			startColor=#8B5CF6
			endColor=#3B82F6
			trackColor=#99101018
			""";

	public static ModConfig load(Path file) {
		ModConfig config = new ModConfig();
		try {
			if (Files.notExists(file)) {
				Files.createDirectories(file.toAbsolutePath().getParent());
				Files.writeString(file, DEFAULT_FILE, StandardCharsets.UTF_8);
				return config;
			}
			Properties properties = new Properties();
			try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
				properties.load(reader);
			}
			config.apply(properties);
		} catch (IOException | IllegalArgumentException e) {
			System.err.println("[MinimalLoadingScreen] Could not read " + file + ", using defaults: " + e);
		}
		return config;
	}

	void apply(Properties p) {
		enabled = bool(p, "enabled", enabled);
		progressBar = bool(p, "progressBar", progressBar);
		backgroundInteraction = bool(p, "backgroundInteraction", backgroundInteraction);
		try {
			barHeight = Math.max(1, Math.min(16, Integer.parseInt(p.getProperty("barHeight", "3").trim())));
		} catch (NumberFormatException ignored) {
			// keep the default
		}
		startColor = color(p.getProperty("startColor"), startColor);
		endColor = color(p.getProperty("endColor"), endColor);
		trackColor = color(p.getProperty("trackColor"), trackColor);
	}

	private static boolean bool(Properties p, String key, boolean fallback) {
		String value = p.getProperty(key);
		if (value == null) return fallback;
		value = value.trim();
		if (value.equalsIgnoreCase("true")) return true;
		if (value.equalsIgnoreCase("false")) return false;
		return fallback;
	}

	static int color(String text, int fallback) {
		if (text == null) return fallback;
		String hex = text.trim();
		if (hex.startsWith("#")) hex = hex.substring(1);
		if (!hex.matches("[0-9a-fA-F]{6}|[0-9a-fA-F]{8}")) return fallback;
		long value = Long.parseLong(hex, 16);
		if (hex.length() == 6) value |= 0xFF000000L;
		return (int) value;
	}
}
