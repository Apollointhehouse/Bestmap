package dev.apollointhehouse.bestmap.gui;

import dev.apollointhehouse.bestmap.config.BooleanOption;

public class GuiOptionButtonBoolean extends GuiOptionButton<Boolean> {

	public GuiOptionButtonBoolean(GuiScreen screen, BooleanOption booleanOption) {
		super(screen, booleanOption);
	}

	@Override
	public void onClick(int button) {
		option.value = !option.value;
		onOptionValueChanged();
	}

}
