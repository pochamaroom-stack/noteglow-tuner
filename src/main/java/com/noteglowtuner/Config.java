package com.noteglowtuner;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/** config/noteglowtuner.properties に保存される簡易設定。 */
public final class Config {
	private Config() {}

	public static boolean glow = true;
	public static int glowDensity = 10;
	/** 光る長さ(tick)。1tick = 0.05秒。 */
	public static int glowTicks = 5;
	/** 発光色 (RGB)。デフォルトは白。 */
	public static int glowColor = 0xFFFFFF;
	public static String midiDevice = "";

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("noteglowtuner.properties");
	}

	public static void load() {
		Path path = file();
		if (!Files.exists(path)) return;
		try (Reader reader = Files.newBufferedReader(path)) {
			Properties p = new Properties();
			p.load(reader);
			glow = Boolean.parseBoolean(p.getProperty("glow", "true"));
			glowDensity = Integer.parseInt(p.getProperty("glowDensity", "10").trim());
			glowTicks = Math.max(1, Math.min(100, Integer.parseInt(p.getProperty("glowTicks", "5").trim())));
			glowColor = Integer.parseInt(p.getProperty("glowColor", "FFFFFF").trim(), 16) & 0xFFFFFF;
			midiDevice = p.getProperty("midiDevice", "");
		} catch (IOException | NumberFormatException e) {
			NoteGlowTunerClient.LOGGER.warn("設定の読み込みに失敗しました", e);
		}
	}

	public static void save() {
		Properties p = new Properties();
		p.setProperty("glow", Boolean.toString(glow));
		p.setProperty("glowDensity", Integer.toString(glowDensity));
		p.setProperty("glowTicks", Integer.toString(glowTicks));
		p.setProperty("glowColor", String.format("%06X", glowColor & 0xFFFFFF));
		p.setProperty("midiDevice", midiDevice);
		try (Writer writer = Files.newBufferedWriter(file())) {
			p.store(writer, "NoteGlow Tuner");
		} catch (IOException e) {
			NoteGlowTunerClient.LOGGER.warn("設定の保存に失敗しました", e);
		}
	}
}
