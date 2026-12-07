package dev.apollointhehouse.bestmap.mc.impl;

import dev.apollointhehouse.bestmap.mc.IDimension;
import net.minecraft.core.world.Dimension;

public class DimensionWrapper implements IDimension {

	public Dimension dimension;

	public DimensionWrapper(Dimension dimension) {
		this.dimension = dimension;
	}

	@Override
	public String getDisplayName() {
		return dimension.getTranslatedName();
	}

	@Override
	public String getId() {
		return String.valueOf(dimension.id);
	}

	@Override
	public int compareTo(IDimension o) {
		DimensionWrapper w = (DimensionWrapper) o;

		return dimension.id - w.dimension.id;
	}

}
