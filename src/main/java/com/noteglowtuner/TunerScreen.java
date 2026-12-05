package com.noteglowtuner;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.NoteBlock;

/**
 * ピアノ風のチューニングGUI。黒鍵は上段、白鍵は下段に並べる（重なりなし）。
 * 範囲は F#3(0) ～ F#5(24) の25音。
 */
public class TunerScreen extends Screen {
	private static final int KEY_W = 22;
	private static final int WHITE_H = 40;
	private static final int BLACK_H = 28;

	private final BlockPos pos;

	public TunerScreen(BlockPos pos) {
		super(Component.literal("音ブロックをチューニング"));
		this.pos = pos;
	}

	@Override
	protected void init() {
		int whiteCount = 0;
		for (int n = 0; n <= 24; n++) if (!Notes.isBlackKey(n)) whiteCount++;

		int totalW = whiteCount * KEY_W;
		int left = (this.width - totalW) / 2;
		int top = this.height / 2 - 20;

		int whiteIndex = 0;
		for (int n = 0; n <= 24; n++) {
			final int note = n;
			String label = Notes.name(note);
			if (Notes.isBlackKey(n)) {
				int x = left + whiteIndex * KEY_W - KEY_W / 2 + 1;
				addRenderableWidget(Button.builder(Component.literal("#"), b -> choose(note))
						.bounds(x, top - BLACK_H - 4, KEY_W - 2, BLACK_H)
						.tooltip(Tooltip.create(Component.literal(label)))
						.build());
			} else {
				int x = left + whiteIndex * KEY_W;
				addRenderableWidget(Button.builder(
								Component.literal(label.length() > 2 ? label.substring(0, 1) : label), b -> choose(note))
						.bounds(x, top, KEY_W - 2, WHITE_H)
						.tooltip(Tooltip.create(Component.literal(label)))
						.build());
				whiteIndex++;
			}
		}
	}

	private void choose(int note) {
		Tuner.request(pos, note);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);

		graphics.centeredText(this.font, this.title, this.width / 2, this.height / 2 - 80, 0xFFFFFFFF);

		String current = "";
		if (this.minecraft != null && this.minecraft.level != null) {
			var state = this.minecraft.level.getBlockState(pos);
			if (state.getBlock() instanceof NoteBlock) {
				int note = state.getValue(NoteBlock.NOTE);
				current = "現在: " + Notes.name(note) + " (" + note + ")  /  "
						+ state.getValue(NoteBlock.INSTRUMENT).getSerializedName();
			}
		}
		graphics.centeredText(this.font, Component.literal(current), this.width / 2, this.height / 2 - 64, 0xFFFFD27F);
		graphics.centeredText(this.font, Component.literal("鍵盤をクリックで調律 / Escで閉じる"),
				this.width / 2, this.height / 2 + 34, 0xFFA0A0A0);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
