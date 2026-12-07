package dev.apollointhehouse.bestmap.mc.impl;

import dev.apollointhehouse.bestmap.Bestmap;
import dev.apollointhehouse.bestmap.render.block.TileColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.render.block.model.BlockModel;
import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.texture.stitcher.AtlasStitcher;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.block.Block;
import net.minecraft.core.util.collection.NamespaceID;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class TileColorsBTA extends TileColors {

	public static final TileColorsBTA instance = new TileColorsBTA(Minecraft.getMinecraft());

	public Minecraft mc;

	public final Map<IconCoordinate, Integer> mapColors = new HashMap<>();

	private TileColorsBTA(Minecraft minecraft) {
		this.mc = minecraft;

		GameSettings.BIOME_WATER.addOnChangeCallback((mc, opt) -> {
			if (!opt.value) return;

			createTileColors();

			Bestmap.instance.mapRender.updateAllTiles();
		});
	}

	@Override
	public void createTileColors() {
		mapColors.clear();

		AtlasStitcher atlas = TextureRegistry.worldAtlas;
		BufferedImage atlasImage = atlas.colorImage;

		Set<IconCoordinate> allTextures = new HashSet<>(atlas.iconMap.values());

		for(IconCoordinate texture : allTextures) {
			mapColors.put(texture, getAverageColor(atlasImage, texture.iconX, texture.iconY, texture.width, texture.height, 0));
		}

		int waterColorOverride;
		if(GameSettings.BIOME_WATER.value) {
			waterColorOverride = 0xFF808080;
		}else {
			waterColorOverride = 0xFF1828FF;
		}

		try {
			IconCoordinate water_still = TextureRegistry.worldAtlas.iconMap.get(NamespaceID.fromPool("minecraft:water_still"));
			IconCoordinate water_flowing = TextureRegistry.worldAtlas.iconMap.get(NamespaceID.fromPool("minecraft:water_flowing"));

			mapColors.put(water_still, waterColorOverride);
			mapColors.put(water_flowing, waterColorOverride);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public int getTileColor(World world, int x, int y, int z, Block<?> block) {
		BlockModel<?> model = BlockModelDispatcher.getInstance().getDispatch(block);

		IconCoordinate texture = model.getOverlayTexture(Side.TOP.id);

		Integer color = mapColors.get(texture);
		if(color == null) {
			return 0xFFFFFF;
		}
		return color;
	}
}
