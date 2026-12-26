package net.kinggregv.difficultyoverwrite.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Minecraft turns every difficulty into Hard here when the world is hardcore. */
@Mixin(MinecraftServer.class)
abstract class MinecraftServerMixin {
	@ModifyExpressionValue(method = "setDifficulty", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/level/storage/WorldData;isHardcore()Z"))
	private boolean difficultyoverwrite$anyDifficulty(boolean hardcore) {
		return false;
	}
}
