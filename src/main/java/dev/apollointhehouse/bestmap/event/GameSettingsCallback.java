package dev.apollointhehouse.bestmap.event;

import turniplabs.halplibe.event.impl.SortedBaseEvent;

public interface GameSettingsCallback {
	SortedBaseEvent<GameSettingsCallback> EVENT = new SortedBaseEvent<>();

	record Event() {}

	void handle(Event event);
}
