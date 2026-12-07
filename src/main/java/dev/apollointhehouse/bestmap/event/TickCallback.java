package dev.apollointhehouse.bestmap.event;

import turniplabs.halplibe.event.impl.SortedBaseEvent;

public interface TickCallback {
	SortedBaseEvent<TickCallback> EVENT = new SortedBaseEvent<>();

	record Event() {}

	void handle(Event event);
}
