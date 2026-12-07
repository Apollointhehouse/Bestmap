package dev.apollointhehouse.bestmap.gui;

import java.util.ArrayList;
import java.util.List;

public class GuiContainer extends GuiElement {

	public List<GuiElement> elements = new ArrayList<>();

	public GuiContainer() {

	}

	public <E extends GuiElement> E add(E element) {
		elements.add(element);
		element.onAddToContainer(this);
		return element;
	}

	@Override
	public void draw(float partialTicks) {
		for (GuiElement element : elements) {
			element.draw(partialTicks);
		}
	}

	@Override
	public void keyEvent(char c, int key, int mouseX, int mouseY) {
		for (GuiElement element : elements) {
			element.keyEvent(c, key, mouseX, mouseY);
		}
	}

	@Override
	public void mouseEvent(int button, int mouseX, int mouseY) {
		for (GuiElement element : elements) {
			element.mouseEvent(button, mouseX, mouseY);
		}
	}

	@Override
	public void scrollEvent(int dir, int mouseX, int mouseY) {
		for (GuiElement element : elements) {
			element.scrollEvent(dir, mouseX, mouseY);
		}
	}

	@Override
	public void onResize() {
		for (GuiElement element : elements) {
			element.onResize();
		}
	}

	public GuiElement getClickElementAt(int x, int y) {
		for(int i = elements.size() - 1; i >= 0; i--) {
			GuiElement element = elements.get(i);
			if(element instanceof GuiContainer container) {
				GuiElement element1 = container.getClickElementAt(x, y);
				if(element1 != null) {
					return element1;
				}
			}
			if(element.isSolid() && element.isInside(x, y)) {
				return element;
			}
		}
		return null;
	}

	public boolean containsElement(GuiElement element) {
		for (GuiElement e : elements) {
			if (e == element) {
				return true;
			}
			if (e instanceof GuiContainer container) {
				if (container.containsElement(element)) {
					return true;
				}
			}
		}
		return false;
	}

}
