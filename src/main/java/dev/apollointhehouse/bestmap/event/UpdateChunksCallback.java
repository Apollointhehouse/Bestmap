package dev.apollointhehouse.bestmap.event;

import turniplabs.halplibe.event.impl.SortedBaseEvent;

public interface UpdateChunksCallback {
	SortedBaseEvent<UpdateChunksCallback> EVENT = new SortedBaseEvent<>();

	record Event() {}

	void handle(Event event);
}
