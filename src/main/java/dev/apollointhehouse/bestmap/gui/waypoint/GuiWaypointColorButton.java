package dev.apollointhehouse.bestmap.gui.waypoint;

import dev.apollointhehouse.bestmap.gui.GuiButton;
import dev.apollointhehouse.bestmap.gui.GuiScreen;
import dev.apollointhehouse.bestmap.waypoint.Waypoint;

public class GuiWaypointColorButton extends GuiButton {

	public Waypoint waypoint;

	public GuiWaypointColorButton(GuiScreen screen, Waypoint waypoint) {
		super(screen);

		this.waypoint = waypoint;
	}

	@Override
	public int getColor() {
		return waypoint.color | 0xFF000000;
	}

}
