package dev.apollointhehouse.bestmap.event;

import turniplabs.halplibe.event.impl.SortedBaseEvent;

public interface RenderGuiCallback {
	SortedBaseEvent<RenderGuiCallback> EVENT = new SortedBaseEvent<>();

	record Event(float partialTicks) {}

	void handle(Event event);
}
