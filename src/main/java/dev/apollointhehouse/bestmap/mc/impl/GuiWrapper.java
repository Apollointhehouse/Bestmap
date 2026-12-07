package dev.apollointhehouse.bestmap.mc.impl;

import dev.apollointhehouse.bestmap.gui.CancelEventException;
import dev.apollointhehouse.bestmap.gui.GuiScreen;
import net.minecraft.client.gui.Screen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class GuiWrapper extends Screen {

	public GuiScreen minimapGui;
	public int mouseX;
	public int mouseY;

	/**
	 * Fixes a bug where a character is typed into the focused textbox immediately when opening the create waypoint GUI using the hotkey
	 */
	public boolean skipInput = true;

	public GuiWrapper(GuiScreen minimapGui) {
		this.minimapGui = minimapGui;
	}

	@Override
	public void render(int mouseX, int mouseY, float renderPartialTicks) {
		this.mouseX = mouseX;
		this.mouseY = mouseY;

		if(minimapGui.isInitialized()) {
			minimapGui.cursorX = mouseX;
			minimapGui.cursorY = mouseY;

			while(Keyboard.next()) {
				int key = Keyboard.getEventKey();
//				boolean repeat = Keyboard.isRepeatEvent();
//				boolean pressed = Keyboard.getEventKeyState();
				char c = Keyboard.getEventCharacter();
				keyPressed(c, key, mouseX, mouseY);
			}
			while(Mouse.next()) {
				int button = Mouse.getEventButton();
				boolean pressed = Mouse.getEventButtonState();
				mouseClicked(button, mouseX, mouseY);
			}

			handleScrolling(Mouse.getDWheel());

			if(skipInput) {
				skipInput = false;
			}
		}
	}

	@Override
	public void keyPressed(char eventCharacter, int eventKey, int mx, int my) {
		if(skipInput) {
			return;
		}
		if(eventKey == Keyboard.KEY_F11) {
			if(Keyboard.isKeyDown(Keyboard.KEY_F12)) {
				mc.gameWindow.toggleFullscreen();
			}
		}else {
			try{
				minimapGui.keyEvent(eventCharacter, eventKey, mx, my);
			}catch (CancelEventException e) {}
		}
	}

	@Override
	public void mouseClicked(int mx, int my, int buttonNum) {
		if(skipInput) {
			return;
		}
		if(buttonNum >= 0) {
			try{
				minimapGui.mouseEvent(buttonNum, mx, my);
			}catch (CancelEventException e) {}
		}
	}

//	@Override
	public void handleScrolling(int scrollAmount) {
		if(skipInput) {
			return;
		}
		if(scrollAmount != 0) {
			try{
				minimapGui.scrollEvent(scrollAmount, mouseX, mouseY);
			}catch (CancelEventException e) {}
		}
	}

	@Override
	public void updateEvents() {
	}

	@Override
	public void removed() {
		Keyboard.enableRepeatEvents(false);

		minimapGui.onGuiClosed();
	}

	public void onOpened() {
		Keyboard.enableRepeatEvents(true);

		minimapGui.onGuiOpened();
	}

}
