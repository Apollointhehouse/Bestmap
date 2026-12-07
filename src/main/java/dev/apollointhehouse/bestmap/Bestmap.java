package dev.apollointhehouse.bestmap;

import dev.apollointhehouse.bestmap.config.Config;
import dev.apollointhehouse.bestmap.config.Keybind;
import dev.apollointhehouse.bestmap.config.MapConfig;
import dev.apollointhehouse.bestmap.data.WorldData;
import dev.apollointhehouse.bestmap.data.WorldDataManager;
import dev.apollointhehouse.bestmap.event.RenderGuiCallback;
import dev.apollointhehouse.bestmap.event.TickCallback;
import dev.apollointhehouse.bestmap.gui.GuiConfigGeneral;
import dev.apollointhehouse.bestmap.gui.GuiScreen;
import dev.apollointhehouse.bestmap.gui.IGuiUtils;
import dev.apollointhehouse.bestmap.gui.waypoint.GuiCreateWaypoint;
import dev.apollointhehouse.bestmap.gui.waypoint.GuiWaypoints;
import dev.apollointhehouse.bestmap.mc.IMinecraftHelper;
import dev.apollointhehouse.bestmap.mc.impl.GuiUtilsImpl;
import dev.apollointhehouse.bestmap.mc.impl.MinecraftHelperImpl;
import dev.apollointhehouse.bestmap.render.MapRender;
import dev.apollointhehouse.bestmap.render.block.BlockRenderManager;
import dev.apollointhehouse.bestmap.render.block.TileColors;
import dev.apollointhehouse.bestmap.render.style.MapStyle;
import dev.apollointhehouse.bestmap.render.style.MapStyleCustom;
import dev.apollointhehouse.bestmap.render.style.MapStyleGenerated;
import dev.apollointhehouse.bestmap.render.style.MapStyleInternal;
import net.fabricmc.api.ModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.renderer.BlendFactor;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.Shaders;
import net.minecraft.client.render.renderer.State;
import net.minecraft.core.world.World;
import org.lwjgl.input.Keyboard;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import turniplabs.halplibe.HalpLibe;
import turniplabs.halplibe.util.dependency.Key;

import java.io.File;


public class Bestmap implements ModInitializer, TickCallback, RenderGuiCallback {
	public static final String MOD_ID = HalpLibe.registerMod("bestmap", true);
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);


	public static Bestmap instance;

	public IMinecraftHelper minecraftHelper = new MinecraftHelperImpl();
	public Minecraft mc = minecraftHelper.getMinecraftInstance();
	public MapRender mapRender;
	public World theWorld;
	public Config config;
	public BlockRenderManager blockRenderManager;
	public TileColors tileColors;
	public IGuiUtils guiUtils;
	public WorldDataManager worldDataManager;
	public WorldData worldData;

	public Bestmap() {
		instance = this;
	}

	@Override
	public void onInitialize() {
//		CommonEvents.BEFORE_GAME_START.listen(Key.of(MOD_ID), this::beforeGameStart);
//		CommonEvents.AFTER_GAME_START.listen(Key.of(MOD_ID), this::afterGameStart);

		log("init------------------!");

		TickCallback.EVENT.listen(Key.of("bestmap"), this);
		RenderGuiCallback.EVENT.listen(Key.of("bestmap"), this);

		config = new Config();
		loadConfig();
		worldDataManager = new WorldDataManager(this);
		guiUtils = new GuiUtilsImpl(mc);
	}

	private void initRendering() {
		log("Initializing rendering...");

		mapRender = new MapRender(this);
		minecraftHelper.addWorldListener(theWorld, mapRender);
		tileColors = minecraftHelper.getTileColors();
		tileColors.createTileColors();
		blockRenderManager = new BlockRenderManager(tileColors);
		updateStyle();

		log("Done!");
	}

	public void loadConfig() {
		log("Loading Configuration...");

		File configFolder = getConfigFolder();

		config.read(new File(configFolder, "config.txt"));
		config.mapConfig.read(new File(configFolder, "map.txt"));

		log("Done!");
	}

	public void saveConfig() {
		log("Saving Configuration...");

		File configFolder = getConfigFolder();
		configFolder.mkdirs();

		config.write(new File(configFolder, "config.txt"));
		config.mapConfig.write(new File(configFolder, "map.txt"));

		log("Done!");
	}

	public void updateStyle() {
		if(mapRender == null) return;
		mapRender.setStyle(getMapStyleFromConfig());
	}

	public MapStyle getMapStyleFromConfig() {
		boolean round = config.mapConfig.roundMap.value;
		int style = config.mapConfig.mapStyle.value;

		if(style == 1) return new MapStyleGenerated(round, 0xc22020); // Red
		if(style == 2) return new MapStyleGenerated(round, 0x22b422); // Green
		if(style == 3) return new MapStyleGenerated(round, 0x0a0a0a); // Gray
		if(style == 4) return new MapStyleInternal("/assets/textures/rei/", round, true);
		if(style == 5) return new MapStyleInternal("/assets/textures/zan/", round, false);
		if(style == 6) return new MapStyleCustom(round);

		return new MapStyleGenerated(round, 0x0f39ae); // Blue
	}

	public File getConfigFolder() {
		return new File(minecraftHelper.getMinecraftDir(), "minimap");
	}

	@Override
	public void handle(TickCallback.Event event) {}

	public void onReload() {
		if(mapRender == null) return;
		tileColors.createTileColors();
		updateStyle();
	}

	@Override
	public void handle(RenderGuiCallback.Event event) {
		float partialTicks = event.partialTicks();

		if(mapRender == null) {
			initRendering();
		}

//		log("render!");

		World newWorld = mc.currentWorld;
		if(newWorld != theWorld) {
			onWorldChange(newWorld);
		}

		if(theWorld == null) {
			return;
		}

		if(!guiUtils.isGuiOpened()) {
			updateInput();
		}

		boolean unlocked = config.requireItem.value == 0;
		if(config.requireItem.value == 1) unlocked = minecraftHelper.doesPlayerHaveCompass();

		GuiScreen screen = guiUtils.getCurrentScreen();

		boolean renderMap = config.mapVisible.value && unlocked && minecraftHelper.isGuiVisible() && !minecraftHelper.isDebugScreenOpened() && (!guiUtils.isGuiOpened() || guiUtils.isMinimapGuiOpened() || minecraftHelper.isChatOpened());
		boolean renderGui = screen != null;

		if(!renderMap && !renderGui) {
			return;
		}

		if(renderMap) {
			beginOverlayFrame(minecraftHelper.getDisplayWidth(), minecraftHelper.getDisplayHeight());
			try {
				mapRender.renderMap(partialTicks);
			} finally {
				endOverlayFrame();
			}
		}

		if(renderGui) {
			float guiScale = minecraftHelper.getGuiScaleFactor();

			beginOverlayFrame(minecraftHelper.getDisplayWidth() / guiScale, minecraftHelper.getDisplayHeight() / guiScale);
			try {
				if(!screen.isInitialized()) {
					screen.init();
				}

				int w = minecraftHelper.getScaledWidth();
				int h = minecraftHelper.getScaledHeight();
				if(w != screen.width || h != screen.height) {
					screen.width = w;
					screen.height = h;
					screen.onResize();
				}

				screen.draw(partialTicks);
			} finally {
				endOverlayFrame();
			}
		}
	}

	private static void beginOverlayFrame(float width, float height) {
		GLRenderer.pushFrame();
		GLRenderer.projectionM4f().setOrtho(0, width, height, 0, -1000, 1000);
		GLRenderer.viewM4f().identity();
		GLRenderer.modelM4f().identity();
		GLRenderer.textureM4f().identity();
		GLRenderer.setShader(Shaders.INTERFACE);
		GLRenderer.setColor1i(0xFFFFFFFF);
		GLRenderer.setAlphaTest(0.0f);
		GLRenderer.setLightMapStrength(0.0f);
		GLRenderer.disableState(State.DEPTH_TEST);
		GLRenderer.disableState(State.CULL_FACE);
		GLRenderer.enableState(State.BLEND);
		GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);
		GLRenderer.setColorMask(true, true, true, true);
		GLRenderer.setDepthMask(true);
	}

	private static void endOverlayFrame() {
		GLRenderer.popFrame();
		GLRenderer.projectionM4f();
	}

	public void updateInput() {
		for(int i=0; i < config.keyBinds.length; i++) {
			Keybind key = config.keyBinds[i];
			if(key.value == Keyboard.KEY_NONE || key.value == Keyboard.KEY_ESCAPE) {
				continue;
			}

			boolean pressed = Keyboard.isKeyDown(key.value);

			if(pressed != key.press) {
				key.press = pressed;
				keyEvent(key, pressed);
			}
		}
	}

	public void keyEvent(Keybind keybind, boolean press) {
		if(Keyboard.isKeyDown(Keyboard.KEY_F3)) {
			return;
		}
		if(press) {
			if(keybind == config.keyMap) guiUtils.displayGui(new GuiConfigGeneral(null));
			if(keybind == config.keyHideMap) config.mapVisible.value = !config.mapVisible.value;

			if(config.mapVisible.value) {
				MapConfig mapConfig = config.mapConfig;
				if(keybind == config.keyFullscreen) mapConfig.fullscreenMap.toggle();

				if(mapConfig.fullscreenMap.value) {
					if(keybind == config.keyZoomIn && mapConfig.fullscreenZoomLevel.value < 4) mapConfig.fullscreenZoomLevel.value = mapConfig.fullscreenZoomLevel.value + 1;
					if(keybind == config.keyZoomOut && mapConfig.fullscreenZoomLevel.value > 0) mapConfig.fullscreenZoomLevel.value = mapConfig.fullscreenZoomLevel.value - 1;
				}else {
					if(keybind == config.keyZoomIn && mapConfig.zoomLevel.value < 4) mapConfig.zoomLevel.value = mapConfig.zoomLevel.value + 1;
					if(keybind == config.keyZoomOut && mapConfig.zoomLevel.value > 0) mapConfig.zoomLevel.value = mapConfig.zoomLevel.value - 1;
				}
				if(keybind == config.keyWaypointToggle) mapConfig.showWaypoints.toggle();
			}

			if(keybind == config.keyWaypointCreate) guiUtils.displayGui(new GuiCreateWaypoint(null));
			if(keybind == config.keyWaypointList) guiUtils.displayGui(new GuiWaypoints(null));
		}
	}

	public void onWorldChange(World newWorld) {
		log("World Changed!");

		if(this.worldData != null) {
			this.worldData.save();
			this.worldData = null;
		}

		this.theWorld = newWorld;

		minecraftHelper.onWorldChanged(newWorld);

		if(theWorld != null) {
			this.worldData = worldDataManager.getWorldData(theWorld);
			this.worldData.load();

			mapRender.onWorldChange(newWorld);
		}

		saveConfig();
	}

	public static void log(String str) {
		LOGGER.info(str);
	}

}
