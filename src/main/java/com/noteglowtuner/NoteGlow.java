package com.noteglowtuner;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;

/** 音ブロックが鳴った瞬間、ブロックの6面を単色で光らせる（短寿命パーティクル。長さは /noteglow ticks）。 */
public final class NoteGlow {
	private NoteGlow() {}

	public static void trigger(ClientLevel level, BlockPos pos, int note) {
		if (!Config.glow) return;

		Minecraft client = Minecraft.getInstance();
		DustParticleOptions dust = new DustParticleOptions(Config.glowColor & 0xFFFFFF, 3.0f);
		RandomSource random = level.getRandom();
		int density = Math.max(1, Config.glowDensity);

		for (Direction face : Direction.values()) {
			for (int i = 0; i < density; i++) {
				double x = pos.getX() + axis(face.getStepX(), random);
				double y = pos.getY() + axis(face.getStepY(), random);
				double z = pos.getZ() + axis(face.getStepZ(), random);
				Particle particle = client.particleEngine.createParticle(dust, x, y, z, 0.0, 0.0, 0.0);
				if (particle != null) {
					particle.setLifetime(Math.max(1, Config.glowTicks));
				}
			}
		}
	}

	/** その面に乗る座標（法線方向なら面の外側ぎりぎり、それ以外はランダム）。 */
	private static double axis(int normal, RandomSource random) {
		if (normal > 0) return 1.03;
		if (normal < 0) return -0.03;
		return random.nextDouble();
	}
}
