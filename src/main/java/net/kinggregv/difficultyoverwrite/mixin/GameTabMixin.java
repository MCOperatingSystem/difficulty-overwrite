package net.kinggregv.difficultyoverwrite.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.world.Difficulty;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps the difficulty button usable when Hardcore is picked in the Create World screen. */
@Mixin(targets = "net.minecraft.client.gui.screens.worldselection.CreateWorldScreen$GameTab")
abstract class GameTabMixin {
	// the buttons in the tab, in order: game mode, difficulty, allow commands
	@Inject(method = "<init>", at = @At("RETURN"))
	private void difficultyoverwrite$enableButton(CreateWorldScreen screen, CallbackInfo ci,
			@Local(ordinal = 1) CycleButton<Difficulty> difficultyButton) {
		screen.getUiState().addListener(state -> {
			if (state.isHardcore()) difficultyButton.active = true;
		});
	}
}
