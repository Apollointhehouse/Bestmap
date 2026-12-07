package dev.apollointhehouse.bestmap.gui;

import dev.apollointhehouse.bestmap.config.Keybind;
import org.lwjgl.input.Keyboard;

public class GuiOptionsButtonKeybind extends GuiOptionButton<Integer> {

	private boolean selected = false;
	public Keybind keybind;

	public GuiOptionsButtonKeybind(GuiScreen screen, Keybind keybind) {
		super(screen, keybind);

		this.keybind = keybind;
	}

	@Override
	public void keyEvent(char c, int key, int mouseX, int mouseY) {
		if(selected) {
			selected = false;
			if(keybind.canBeUnbound) {
				if(key == Keyboard.KEY_ESCAPE || key == Keyboard.KEY_NONE) {
					option.value = Keyboard.KEY_NONE;
					onOptionValueChanged();
				}else {
					option.value = key;
					onOptionValueChanged();
				}
			}else {
				if(key != Keyboard.KEY_ESCAPE && key != Keyboard.KEY_NONE) {
					option.value = key;
					onOptionValueChanged();
				}
			}
			updateText();
			throw new CancelEventException();
		}
		super.keyEvent(c, key, mouseX, mouseY);
	}

	@Override
	public void onClick(int button) {
		selected = true;

		updateText();

		super.onClick(button);
	}

	@Override
	public int getColor() {
		if(selected) {
			return Colors.buttonBackgroundHover;
		}else {
			return super.getColor();
		}
	}

	@Override
	public void updateText() {
		text = Keyboard.getKeyName(option.value);
	}

}
