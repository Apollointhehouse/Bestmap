package dev.apollointhehouse.bestmap.gui;


public class GuiContainerBox extends GuiContainer {

	public int bgColor = Colors.boxBackground;

	@Override
	public void draw(float partialTicks) {
		utils.drawRectangle(posX, posY, width, height, bgColor);

		super.draw(partialTicks);
	}

}
