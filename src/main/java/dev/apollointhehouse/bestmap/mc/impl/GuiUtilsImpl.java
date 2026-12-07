package dev.apollointhehouse.bestmap.mc.impl;

import dev.apollointhehouse.bestmap.gui.GuiScreen;
import dev.apollointhehouse.bestmap.gui.IGuiUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.Shaders;
import net.minecraft.client.render.tessellator.TessellatorShader;
import net.minecraft.core.sound.SoundCategory;

public class GuiUtilsImpl implements IGuiUtils {

	public Minecraft mc;

	public GuiUtilsImpl(Minecraft mc) {
		this.mc = mc;
	}

	public static int fixTextAlpha(int color) {
		return (color & 0xFF000000) == 0 ? color | 0xFF000000 : color;
	}

	@Override
	public void drawString(String string, int x, int y, int color) {
		mc.font.render(string, x, y).setColor(fixTextAlpha(color)).call();
	}

	@Override
	public void drawCenteredString(String string, int x, int y, int color) {
		mc.font.renderCentered(string, x, y).setColor(fixTextAlpha(color)).call();
	}

	@Override
	public int getStringWidth(String string) {
		return mc.font.stringWidth(string);
	}

	@Override
	public void drawRectangle(int x, int y, int w, int h, int color) {
		TessellatorShader tessellator = GLRenderer.getTessellator();
		int a = (color >> 24) & 0xFF;
		int r = (color >> 16) & 0xFF;
		int g = (color >>  8) & 0xFF;
		int b = (color >>  0) & 0xFF;
		int x0 = x;
		int y0 = y;
		int x1 = x + w;
		int y1 = y + h;
		GLRenderer.pushFrame();
		GLRenderer.setShader(Shaders.COLOR);
		GLRenderer.setColor4i(r, g, b, a);
		tessellator.startDrawingQuads();
		tessellator.addVertex(x0, y0, 0);
		tessellator.addVertex(x0, y1, 0);
		tessellator.addVertex(x1, y1, 0);
		tessellator.addVertex(x1, y0, 0);
		tessellator.draw();
		GLRenderer.popFrame();
	}

	@Override
	public void playButtonSound() {
		mc.sndManager.playSound("random.click", SoundCategory.GUI_SOUNDS, 1.0f, 1.0f);
	}

	@Override
	public boolean isGuiOpened() {
		return mc.currentScreen != null;
	}

	@Override
	public boolean isMinimapGuiOpened() {
		return mc.currentScreen instanceof GuiWrapper;
	}

	@Override
	public void displayGui(GuiScreen screen) {
		if(screen != null) {
			GuiWrapper wrapper = new GuiWrapper(screen);
			mc.displayScreen(wrapper);
			wrapper.onOpened();
		}else {
			mc.displayScreen(null);
		}
	}

	@Override
	public GuiScreen getCurrentScreen() {
		if(mc.currentScreen instanceof GuiWrapper) {
			GuiWrapper guiWrapper = (GuiWrapper) mc.currentScreen;
			return guiWrapper.minimapGui;
		}
		return null;
	}

	@Override
	public void drawIcon(int icon, int x, int y, int color) {
		mc.textureManager.loadTexture("/minimap/gui.png").bind();

		int a = color >> 24 & 0xFF;
		int r = color >> 16 & 0xFF;
		int g = color >>  8 & 0xFF;
		int b = color >>  0 & 0xFF;

		if(a == 0) {
			a = 255;
		}

		int iconX = icon & 3;
		int iconY = icon >> 2;

		float u0 = iconX / 4.0f;
		float v0 = iconY / 4.0f;

		float u1 = (iconX + 1) / 4.0f;
		float v1 = (iconY + 1) / 4.0f;

		int x1 = x + 8;
		int y1 = y + 8;

		TessellatorShader tessellator = GLRenderer.getTessellator();
		GLRenderer.pushFrame();
		GLRenderer.setShader(Shaders.INTERFACE);
		GLRenderer.setColor4i(r, g, b, a);
		tessellator.startDrawingQuads();
		tessellator.addVertexWithUV(x, y, 0, u0, v0);
		tessellator.addVertexWithUV(x, y1, 0, u0, v1);
		tessellator.addVertexWithUV(x1, y1, 0, u1, v1);
		tessellator.addVertexWithUV(x1, y, 0, u1, v0);
		tessellator.draw();
		GLRenderer.popFrame();
	}

	@Override
	public void drawIconWithShadow(int icon, int x, int y, int color) {
		int shadowColor = color;
        int alphaChannelOnly = shadowColor & 0xFF000000;
        shadowColor = (shadowColor & 0xFCFCFC) >> 2;
        shadowColor += alphaChannelOnly;

        drawIcon(icon, x + 1, y + 1, shadowColor);
        drawIcon(icon, x, y, color);
	}

	@Override
	public void drawTexturedRectangle(int x, int y, int w, int h, float u0, float v0, float u1, float v1, int color) {
		TessellatorShader tessellator = GLRenderer.getTessellator();
		int a = (color >> 24) & 0xFF;
		int r = (color >> 16) & 0xFF;
		int g = (color >>  8) & 0xFF;
		int b = (color >>  0) & 0xFF;
		int x0 = x;
		int y0 = y;
		int x1 = x + w;
		int y1 = y + h;
		GLRenderer.pushFrame();
		GLRenderer.setShader(Shaders.INTERFACE);
		GLRenderer.setColor4i(r, g, b, a);
		tessellator.startDrawingQuads();
		tessellator.addVertexWithUV(x0, y0, 0, u0, v0);
		tessellator.addVertexWithUV(x0, y1, 0, u0, v1);
		tessellator.addVertexWithUV(x1, y1, 0, u1, v1);
		tessellator.addVertexWithUV(x1, y0, 0, u1, v0);
		tessellator.draw();
		GLRenderer.popFrame();
	}

}
