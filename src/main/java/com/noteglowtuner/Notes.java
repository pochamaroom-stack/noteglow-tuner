package com.noteglowtuner;

/** 音ブロックの値(0..24) と音名の変換。0 = F#3, 12 = F#4, 24 = F#5。 */
public final class Notes {
	private Notes() {}

	private static final String[] NAMES = {"C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B"};
	private static final int BASE_MIDI = 54; // F#3

	public static String name(int note) {
		int midi = BASE_MIDI + note;
		return NAMES[midi % 12] + (midi / 12 - 1);
	}

	public static boolean isBlackKey(int note) {
		int pc = (BASE_MIDI + note) % 12;
		return pc == 1 || pc == 3 || pc == 6 || pc == 8 || pc == 10;
	}

	/** MIDIノート番号を音ブロックの範囲(0..24)にオクターブ移動して収める。 */
	public static int fromMidi(int midi) {
		int n = midi - BASE_MIDI;
		while (n < 0) n += 12;
		while (n > 24) n -= 12;
		return n;
	}
}
