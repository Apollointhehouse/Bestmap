package dev.apollointhehouse.bestmap.gui;

import dev.apollointhehouse.bestmap.Bestmap;
import dev.apollointhehouse.bestmap.mc.IMinecraftHelper;

public abstract class Gui {

	public Bestmap minimap = Bestmap.instance;
	public IGuiUtils utils = minimap.guiUtils;
	public IMinecraftHelper minecraftHelper = minimap.minecraftHelper;

	private static int eventButton = -1;
	private static boolean eventButtonState;

	public static void setMouseEvent(int button, boolean pressed) {
		eventButton = button;
		eventButtonState = pressed;
	}

	public static void clearMouseEvent() {
		eventButton = -1;
	}

	public static boolean isMouseButtonDown(int button) {
		if(button == eventButton) {
			return eventButtonState;
		}
		return org.lwjgl.input.Mouse.isButtonDown(button);
	}

}
