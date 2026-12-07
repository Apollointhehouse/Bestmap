package dev.apollointhehouse.bestmap.gui;

import dev.apollointhehouse.bestmap.Bestmap;
import dev.apollointhehouse.bestmap.mc.IMinecraftHelper;

public abstract class Gui {

	public Bestmap minimap = Bestmap.instance;
	public IGuiUtils utils = minimap.guiUtils;
	public IMinecraftHelper minecraftHelper = minimap.minecraftHelper;

}
