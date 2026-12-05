package com.noteglowtuner;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.sound.midi.MidiDevice;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.NoteBlock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NoteGlowTunerClient implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("noteglowtuner");

	private static final Map<String, Integer> COLORS = new LinkedHashMap<>();
	static {
		COLORS.put("white", 0xFFFFFF);
		COLORS.put("yellow", 0xFFF066);
		COLORS.put("orange", 0xFFA030);
		COLORS.put("red", 0xFF4040);
		COLORS.put("pink", 0xFF80C0);
		COLORS.put("purple", 0xB060FF);
		COLORS.put("blue", 0x4080FF);
		COLORS.put("aqua", 0x40FFFF);
		COLORS.put("green", 0x50FF70);
	}

	@Override
	public void onInitializeClient() {
		Config.load();

		// Ctrl + 右クリックで音ブロックのチューニングGUIを開く
		UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
			if (!(world instanceof ClientLevel)) return InteractionResult.PASS; // 統合サーバー側の呼び出しは無視
			if (Tuner.injecting) return InteractionResult.PASS;                 // 自動クリックは素通し
			if (!Keys.ctrlDown()) return InteractionResult.PASS;
			if (!(world.getBlockState(hitResult.getBlockPos()).getBlock() instanceof NoteBlock)) return InteractionResult.PASS;

			Minecraft.getInstance().setScreen(new TunerScreen(hitResult.getBlockPos()));
			return InteractionResult.SUCCESS;
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			Tuner.tick(client);
			if (client.screen == null && client.player != null && Keys.ctrlDown()) {
				Tuner.showNoteName(client);
			}
		});

		registerCommands();
		MidiInput.autoOpen();
		LOGGER.info("NoteGlow Tuner loaded");
	}

	private void registerCommands() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
			// /noteglow [on|off]  … 光る演出の切り替え
			dispatcher.register(ClientCommands.literal("noteglow")
					.executes(ctx -> {
						Config.glow = !Config.glow;
						Config.save();
						ctx.getSource().sendFeedback(Component.literal("音ブロックの発光: " + (Config.glow ? "ON" : "OFF")));
						return 1;
					})
					.then(ClientCommands.literal("on").executes(ctx -> {
						Config.glow = true;
						Config.save();
						ctx.getSource().sendFeedback(Component.literal("音ブロックの発光: ON"));
						return 1;
					}))
					.then(ClientCommands.literal("off").executes(ctx -> {
						Config.glow = false;
						Config.save();
						ctx.getSource().sendFeedback(Component.literal("音ブロックの発光: OFF"));
						return 1;
					}))
					// /noteglow color <名前|#RRGGBB> … 光る色
					.then(ClientCommands.literal("color")
							.then(ClientCommands.argument("color", StringArgumentType.word())
									.suggests((ctx, builder) -> {
										String typed = builder.getRemaining().toLowerCase();
										for (String name : COLORS.keySet()) {
											if (name.startsWith(typed)) builder.suggest(name);
										}
										return builder.buildFuture();
									})
									.executes(ctx -> {
										String input = StringArgumentType.getString(ctx, "color").toLowerCase();
										Integer rgb = COLORS.get(input);
										if (rgb == null) {
											try {
												rgb = Integer.parseInt(input.startsWith("#") ? input.substring(1) : input, 16) & 0xFFFFFF;
											} catch (NumberFormatException e) {
												ctx.getSource().sendFeedback(Component.literal(
														"色は名前（" + String.join(", ", COLORS.keySet()) + "）か #RRGGBB で指定してください"));
												return 0;
											}
										}
										Config.glowColor = rgb;
										Config.save();
										ctx.getSource().sendFeedback(Component.literal(
												"発光色: #" + String.format("%06X", rgb)));
										return 1;
									})))
					// /noteglow ticks <1-100> … 光る長さ(tick)
					.then(ClientCommands.literal("ticks")
							.then(ClientCommands.argument("value", IntegerArgumentType.integer(1, 100))
									.executes(ctx -> {
										Config.glowTicks = IntegerArgumentType.getInteger(ctx, "value");
										Config.save();
										ctx.getSource().sendFeedback(Component.literal(
												"発光時間: " + Config.glowTicks + " tick (" + (Config.glowTicks * 50) + "ms)"));
										return 1;
									})))
					// /noteglow density <1-30> … 光の粒の量
					.then(ClientCommands.literal("density")
							.then(ClientCommands.argument("value", IntegerArgumentType.integer(1, 30))
									.executes(ctx -> {
										Config.glowDensity = IntegerArgumentType.getInteger(ctx, "value");
										Config.save();
										ctx.getSource().sendFeedback(Component.literal("発光の密度: " + Config.glowDensity));
										return 1;
									}))));

			// /notemidi list | use <番号> | off
			dispatcher.register(ClientCommands.literal("notemidi")
					.then(ClientCommands.literal("list").executes(ctx -> {
						List<MidiDevice.Info> list = MidiInput.inputs();
						if (list.isEmpty()) {
							ctx.getSource().sendFeedback(Component.literal("MIDI入力デバイスが見つかりません"));
						}
						for (int i = 0; i < list.size(); i++) {
							ctx.getSource().sendFeedback(Component.literal("[" + i + "] " + list.get(i).getName()));
						}
						return 1;
					}))
					.then(ClientCommands.literal("use")
							.then(ClientCommands.argument("index", IntegerArgumentType.integer(0))
									.executes(ctx -> {
										List<MidiDevice.Info> list = MidiInput.inputs();
										int index = IntegerArgumentType.getInteger(ctx, "index");
										if (index >= list.size()) {
											ctx.getSource().sendFeedback(Component.literal("その番号のデバイスはありません"));
											return 0;
										}
										boolean ok = MidiInput.open(list.get(index));
										ctx.getSource().sendFeedback(Component.literal(ok
												? "MIDI入力を開始: " + list.get(index).getName()
												: "MIDIデバイスを開けませんでした"));
										return ok ? 1 : 0;
									})))
					.then(ClientCommands.literal("off").executes(ctx -> {
						MidiInput.close();
						Config.midiDevice = "";
						Config.save();
						ctx.getSource().sendFeedback(Component.literal("MIDI入力を停止しました"));
						return 1;
					})));
		});
	}
}
