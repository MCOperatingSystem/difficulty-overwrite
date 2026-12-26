package net.kinggregv.difficultyoverwrite.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Keeps the difficulty button and its lock usable in the options of a hardcore world. */
//? if >=26.3 {
@Mixin(targets = "net.minecraft.client.gui.screens.WorldOptionsScreen$DifficultyButtons")
//?} else if >=26.1 {
/*@Mixin(net.minecraft.client.gui.screens.options.DifficultyButtons.class)
*///?} else {
/*@Mixin(net.minecraft.client.gui.screens.options.OptionsScreen.class)
*///?}
abstract class DifficultyButtonsMixin {
	//? if >=26.3 {
	@ModifyExpressionValue(method = {"isDifficultyLocked", "updateDifficultyButtonsState"}, at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/level/storage/LevelData;isHardcore()Z"))
	private static boolean difficultyoverwrite$enableButton(boolean hardcore) {
	//?} else if >=26.1 {
	/*@ModifyExpressionValue(method = "isDifficultyLocked", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/level/storage/LevelData;isHardcore()Z"))
	private static boolean difficultyoverwrite$enableButton(boolean hardcore) {
	*///?} else {
	/*@ModifyExpressionValue(method = "createOnlineButton", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/multiplayer/ClientLevel$ClientLevelData;isHardcore()Z"))
	private boolean difficultyoverwrite$enableButton(boolean hardcore) {
	*///?}
		return false;
	}
}
