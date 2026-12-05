package com.noteglowtuner.mixin;

import com.noteglowtuner.NoteGlow;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 音ブロックが実際に鳴るタイミング（サーバーからのブロックイベント）を検知する。 */
@Mixin(NoteBlock.class)
public class NoteBlockMixin {

	@Inject(method = "triggerEvent", at = @At("HEAD"))
	private void noteglowtuner$onPlay(BlockState state, Level level, BlockPos pos, int id, int param,
									  CallbackInfoReturnable<Boolean> cir) {
		if (level instanceof ClientLevel clientLevel) {
			NoteGlow.trigger(clientLevel, pos, state.getValue(NoteBlock.NOTE));
		}
	}
}
