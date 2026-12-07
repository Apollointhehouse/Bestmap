package dev.apollointhehouse.bestmap.data;

import dev.apollointhehouse.bestmap.Bestmap;
import dev.apollointhehouse.bestmap.utils.Utils;
import net.minecraft.core.world.World;

import java.io.File;

public class WorldDataManager {

	public Bestmap minimap;

	public WorldDataManager(Bestmap minimap) {
		this.minimap = minimap;
	}

	public WorldData getWorldData(World world) {
		boolean isMultiplayer = minimap.minecraftHelper.isMultiplayer(world);

		File folder = minimap.getConfigFolder();
		folder = new File(folder, "data");

		if(isMultiplayer) {
			folder = new File(folder, "multiplayer");
			folder = new File(folder, Utils.getValidFileName(minimap.minecraftHelper.getServerName(world)));
		}else {
			folder = new File(folder, "singleplayer");
			folder = new File(folder, minimap.minecraftHelper.getWorldDirectoryName(world));
		}

		return new WorldData(folder, world);
	}

}
