package com.noteglowtuner;

import java.util.ArrayList;
import java.util.List;
import javax.sound.midi.MidiDevice;
import javax.sound.midi.MidiMessage;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.MidiUnavailableException;
import javax.sound.midi.Receiver;
import javax.sound.midi.ShortMessage;
import net.minecraft.client.Minecraft;

/** MIDIキーボードで、見ている音ブロックを調律する（javax.sound.midi）。 */
public final class MidiInput {
	private MidiInput() {}

	private static MidiDevice device;

	/** 入力に使えるMIDIデバイス一覧。 */
	public static List<MidiDevice.Info> inputs() {
		List<MidiDevice.Info> list = new ArrayList<>();
		for (MidiDevice.Info info : MidiSystem.getMidiDeviceInfo()) {
			try {
				MidiDevice d = MidiSystem.getMidiDevice(info);
				if (d.getMaxTransmitters() != 0) list.add(info);
			} catch (MidiUnavailableException ignored) {
			}
		}
		return list;
	}

	public static synchronized boolean open(MidiDevice.Info info) {
		close();
		try {
			MidiDevice d = MidiSystem.getMidiDevice(info);
			d.open();
			d.getTransmitter().setReceiver(new Receiver() {
				@Override
				public void send(MidiMessage message, long timeStamp) {
					if (message instanceof ShortMessage sm
							&& sm.getCommand() == ShortMessage.NOTE_ON
							&& sm.getData2() > 0) {
						int note = Notes.fromMidi(sm.getData1());
						Minecraft client = Minecraft.getInstance();
						client.execute(() -> Tuner.tuneTargeted(client, note));
					}
				}

				@Override
				public void close() {
				}
			});
			device = d;
			Config.midiDevice = info.getName();
			Config.save();
			return true;
		} catch (MidiUnavailableException e) {
			NoteGlowTunerClient.LOGGER.warn("MIDIデバイスを開けませんでした: {}", info.getName(), e);
			return false;
		}
	}

	public static synchronized void close() {
		if (device != null) {
			device.close();
			device = null;
		}
	}

	/** 前回使ったデバイスがあれば自動で開く。 */
	public static void autoOpen() {
		if (Config.midiDevice == null || Config.midiDevice.isEmpty()) return;
		for (MidiDevice.Info info : inputs()) {
			if (info.getName().equals(Config.midiDevice)) {
				open(info);
				return;
			}
		}
	}
}
