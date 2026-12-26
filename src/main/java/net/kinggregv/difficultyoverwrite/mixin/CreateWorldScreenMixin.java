package net.kinggregv.difficultyoverwrite.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.kinggregv.difficultyoverwrite.HardcoreDifficulty;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.world.level.LevelSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Re-Create on a hardcore world starts with that world's difficulty. */
@Mixin(CreateWorldScreen.class)
abstract class CreateWorldScreenMixin {
	@Inject(method = "createFromExisting", at = @At("RETURN"))
	private static void difficultyoverwrite$keepDifficulty(CallbackInfoReturnable<CreateWorldScreen> cir,
			@Local(argsOnly = true) LevelSettings settings) {
		((HardcoreDifficulty) cir.getReturnValue().getUiState()).difficultyoverwrite$setHardcoreDifficulty(
			//? if >=26.1 {
			settings.difficultySettings().difficulty()
			//?} else {
			/*settings.difficulty()
			*///?}
		);
	}
}
