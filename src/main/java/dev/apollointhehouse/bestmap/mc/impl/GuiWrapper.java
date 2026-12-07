package dev.apollointhehouse.bestmap.mc.impl;

import dev.apollointhehouse.bestmap.gui.CancelEventException;
import dev.apollointhehouse.bestmap.gui.Gui;
import dev.apollointhehouse.bestmap.gui.GuiScreen;
import net.minecraft.client.gui.Screen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import static dev.apollointhehouse.bestmap.Bestmap.LOGGER;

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

			handleScrolling(Mouse.getDWheel());

			if(skipInput) {
				skipInput = false;
			}
		}
	}

	@Override
	public void updateEvents() {
		while(Mouse.next()) {
			int button = Mouse.getEventButton();
			if(button < 0) {
				continue; // Movement / wheel; scrolling is handled via getDWheel()
			}
			int mx = Mouse.getEventX() * this.width / mc.resolution.getWidthScreenCoords();
			int my = this.height - Mouse.getEventY() * this.height / mc.resolution.getHeightScreenCoords() - 1;
			dispatchMouseEvent(button, Mouse.getEventButtonState(), mx, my);
		}

		while(Keyboard.next()) {
			int key = Keyboard.getEventKey();
			char c = Keyboard.getEventCharacter();
			if(Keyboard.getEventKeyState() || (key == 0 && Character.isDefined(c))) {
				keyPressed(c, key, mouseX, mouseY);
			}
		}
	}

	private void dispatchMouseEvent(int button, boolean pressed, int mx, int my) {
		if(skipInput || !minimapGui.isInitialized()) {
			return;
		}
		minimapGui.cursorX = mx;
		minimapGui.cursorY = my;
		Gui.setMouseEvent(button, pressed);
		try {
			minimapGui.mouseEvent(button, mx, my);
		} catch (CancelEventException ignored) {
		} finally {
			Gui.clearMouseEvent();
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
			} catch (CancelEventException ignored) {}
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
			} catch (CancelEventException ignored) {}
		}
	}

//	@Override
//	public void updateEvents() {
//	}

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
