package dev.apollointhehouse.bestmap.render.style;

import dev.apollointhehouse.bestmap.Bestmap;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;

public class MapStyleCustom implements MapStyle {

	public boolean round;

	public MapStyleCustom(boolean round) {
		this.round = round;
	}

	public InputStream getResource(String path) {
		return Bestmap.instance.minecraftHelper.getResource(path);
	}

	public BufferedImage getImage(String path) {
		try (InputStream stream = getResource(path)) {
			try {
				return ImageIO.read(stream);
			} catch (Exception e) {
				throw new RuntimeException("Error reading image: '" + path + "'", e);
			}
		} catch (Exception ignored) {}

		return null;
	}

	@Override
	public BufferedImage getMapTexture() {
		if(round) {
			return getImage("/assets/textures/minimap/roundmap.png");
		} else {
			return getImage("/assets/textures/minimap/squaremap.png");
		}
	}

	@Override
	public BufferedImage getMaskTexture() {
		if(round) {
			return getImage("/assets/textures/minimap/roundmap_mask.png");
		}else {
			return getImage("/assets/textures/minimap/squaremap_mask.png");
		}
	}

	@Override
	public boolean isRound() {
		return round;
	}

	@Override
	public boolean useLinearFiltering() {
		return false;
	}

	@Override
	public void closeStreams() {

	}

}
