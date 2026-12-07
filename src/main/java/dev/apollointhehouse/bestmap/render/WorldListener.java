package dev.apollointhehouse.bestmap.render;

import dev.apollointhehouse.bestmap.event.UpdateChunksCallback;

public interface WorldListener extends UpdateChunksCallback {
	void onUpdateBlock(int x, int y, int z);

	void onUpdateBlocks(int minX, int minY, int minZ, int maxX, int maxY, int maxZ);

}
