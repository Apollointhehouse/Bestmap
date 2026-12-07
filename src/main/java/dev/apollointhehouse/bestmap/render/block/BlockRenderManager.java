package dev.apollointhehouse.bestmap.render.block;

import dev.apollointhehouse.bestmap.Bestmap;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;

import java.util.Arrays;

public class BlockRenderManager {

	public RenderType[] renderTypes = new RenderType[Blocks.blocksList.length];

	public BlockRenderManager(TileColors tileColors) {
		addDefaultColors();
	}

	public void addDefaultColors() {
		Arrays.fill(renderTypes, RenderType.OPAQUE);

		renderTypes[0] = RenderType.INVISIBLE;

		Bestmap.instance.minecraftHelper.setupBlockRenderTypes(this);
	}

	public void setRenderType(Block<?> block, RenderType renderType) {
		renderTypes[block.id()] = renderType;
	}

	public RenderType getRenderType(int id) {
		return renderTypes[id];
	}

}
