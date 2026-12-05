package com.noteglowtuner;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 音ブロックを目標の音階に合わせる。目標に達するまで右クリックを自動で送る
 * （サーバー側のMODは不要で、マルチでも使える）。
 */
public final class Tuner {
	private Tuner() {}

	private static final int MAX_TRIES = 60;
	private static final int WAIT_TICKS = 12;
	private static final double MAX_DIST_SQ = 36.0;

	private static final class Job {
		final BlockPos pos;
		final int target;
		int tries;
		int waited;
		int noteBeforeClick = -1;

		Job(BlockPos pos, int target) {
			this.pos = pos;
			this.target = target;
		}
	}

	private static final Deque<Job> QUEUE = new ArrayDeque<>();
	/** 自動クリック中は UseBlockCallback を素通しさせるためのフラグ。 */
	public static volatile boolean injecting = false;

	public static void request(BlockPos pos, int target) {
		QUEUE.removeIf(j -> j.pos.equals(pos));
		QUEUE.add(new Job(pos.immutable(), target));
	}

	/** クロスヘアが指している音ブロックの位置。なければ null。 */
	public static BlockPos targetedNoteBlock(Minecraft client) {
		if (client.level == null) return null;
		if (client.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
			BlockPos pos = hit.getBlockPos();
			if (client.level.getBlockState(pos).getBlock() instanceof NoteBlock) return pos;
		}
		return null;
	}

	/** MIDIなどから呼ばれる：いま見ている音ブロックを調律する。 */
	public static void tuneTargeted(Minecraft client, int note) {
		BlockPos pos = targetedNoteBlock(client);
		if (pos != null) request(pos, note);
	}

	public static void tick(Minecraft client) {
		if (QUEUE.isEmpty()) return;
		if (client.player == null || client.level == null || client.gameMode == null) {
			QUEUE.clear();
			return;
		}

		Job job = QUEUE.peek();
		BlockState state = client.level.getBlockState(job.pos);

		boolean invalid = !(state.getBlock() instanceof NoteBlock)
				|| job.tries >= MAX_TRIES
				|| client.player.getEyePosition().distanceToSqr(Vec3.atCenterOf(job.pos)) > MAX_DIST_SQ;
		if (invalid) {
			QUEUE.poll();
			return;
		}

		int current = state.getValue(NoteBlock.NOTE);
		if (current == job.target) {
			QUEUE.poll();
			return;
		}

		// クリック後、サーバーから新しい音階が返ってくるまで待つ（ズレ防止）
		if (job.noteBeforeClick == current && job.waited < WAIT_TICKS) {
			job.waited++;
			return;
		}

		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(job.pos), Direction.UP, job.pos, false);
		injecting = true;
		try {
			client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, hit);
		} finally {
			injecting = false;
		}
		client.player.swing(InteractionHand.MAIN_HAND);
		job.noteBeforeClick = current;
		job.waited = 0;
		job.tries++;
	}

	/** Ctrlを押しながら音ブロックを見ると、アクションバーに音名を表示する。 */
	public static void showNoteName(Minecraft client) {
		BlockPos pos = targetedNoteBlock(client);
		if (pos == null || client.player == null) return;
		BlockState state = client.level.getBlockState(pos);
		int note = state.getValue(NoteBlock.NOTE);
		String instrument = state.getValue(NoteBlock.INSTRUMENT).getSerializedName();
		client.player.displayClientMessage(
				Component.literal("♪ " + Notes.name(note) + "  (" + note + ")  [" + instrument + "]"), true);
	}
}
