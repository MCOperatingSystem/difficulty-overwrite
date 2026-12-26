package net.kinggregv.difficultyoverwrite.mixin;

import net.kinggregv.difficultyoverwrite.HardcoreDifficulty;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.world.Difficulty;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hardcore gets its own difficulty while creating a world: Hard, as in vanilla, until another one is picked. */
@Mixin(WorldCreationUiState.class)
abstract class WorldCreationUiStateMixin implements HardcoreDifficulty {
	@Unique private Difficulty difficultyoverwrite$hardcore = Difficulty.HARD;

	@Shadow public abstract boolean isHardcore();

	@Shadow public abstract void onChanged();

	@Inject(method = "getDifficulty", at = @At("HEAD"), cancellable = true)
	private void difficultyoverwrite$get(CallbackInfoReturnable<Difficulty> cir) {
		if (isHardcore()) cir.setReturnValue(difficultyoverwrite$hardcore);
	}

	@Inject(method = "setDifficulty", at = @At("HEAD"), cancellable = true)
	private void difficultyoverwrite$set(Difficulty difficulty, CallbackInfo ci) {
		if (isHardcore()) {
			difficultyoverwrite$setHardcoreDifficulty(difficulty);
			ci.cancel();
		}
	}

	@Override
	public void difficultyoverwrite$setHardcoreDifficulty(Difficulty difficulty) {
		difficultyoverwrite$hardcore = difficulty;
		onChanged();
	}
}
