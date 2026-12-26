package net.kinggregv.difficultyoverwrite;

import net.minecraft.world.Difficulty;

/** The difficulty the Create World screen uses for hardcore. Every WorldCreationUiState is one. */
public interface HardcoreDifficulty {
	void difficultyoverwrite$setHardcoreDifficulty(Difficulty difficulty);
}
