package dev.apollointhehouse.bestmap.gui;

import org.lwjgl.input.Keyboard;

public abstract class GuiScreen extends GuiContainer {

	private GuiScreen parentScreen;

	public int width;
	public int height;

	public int cursorX;
	public int cursorY;

	private boolean initialized = false;

	public GuiScreen(GuiScreen parentScreen) {
		this.parentScreen = parentScreen;
	}

	public final void init() {
		elements.clear();

		onInit();

		if(initialized) {
			onResize();
		}

		initialized = true;
	}

	@Override
	public void keyEvent(char c, int key, int mouseX, int mouseY) {
		super.keyEvent(c, key, mouseX, mouseY);
		if(Keyboard.isKeyDown(key)) {
			if(key == Keyboard.KEY_ESCAPE) {
				close();
				throw new CancelEventException();
			}
			if(key == Keyboard.KEY_BACK) {
				back();
				throw new CancelEventException();
			}
			if(key == Keyboard.KEY_F5) {
				onResize();
			}
		}
	}

	public abstract void onInit();

	public boolean isInitialized() {
		return initialized;
	}

	public void back() {
		utils.displayGui(parentScreen);
	}

	public void close() {
		utils.displayGui(null);
	}

	public void onGuiOpened() {

	}

	public void onGuiClosed() {

	}

}
