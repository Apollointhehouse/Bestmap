package dev.apollointhehouse.bestmap.mc.impl;

import dev.apollointhehouse.bestmap.mc.IDimension;
import dev.apollointhehouse.bestmap.mc.IMinecraftHelper;
import dev.apollointhehouse.bestmap.mc.Player;
import dev.apollointhehouse.bestmap.render.WorldListener;
import dev.apollointhehouse.bestmap.render.block.BlockRenderManager;
import dev.apollointhehouse.bestmap.render.block.RenderType;
import dev.apollointhehouse.bestmap.render.block.TileColors;
import com.b100.utils.ReflectUtils;
import net.minecraft.client.GLAllocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.PlayerLocal;
import net.minecraft.client.gui.chat.ScreenChat;
import net.minecraft.client.net.handler.PacketHandlerClient;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.util.helper.Buffer;
import net.minecraft.client.world.WorldClient;
import net.minecraft.client.world.save.LevelStorageClientSP;
import net.minecraft.core.Global;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import net.minecraft.core.net.NetworkManager;
import net.minecraft.core.util.helper.NetCharacters;
import net.minecraft.core.world.Dimension;
import net.minecraft.core.world.World;
import net.minecraft.core.world.save.LevelStorageBase;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;

public class MinecraftHelperImpl implements IMinecraftHelper {

	private final Minecraft mc = Minecraft.getMinecraft();
	private final PlayerWrapper playerWrapper = new PlayerWrapper();
	public WorldAccessImpl worldAccessImpl = new WorldAccessImpl();
	private final Map<Dimension, DimensionWrapper> dimensionWrappers = new HashMap<>();

	@Override
	public Minecraft getMinecraftInstance() {
		return mc;
	}

	@Override
	public File getMinecraftDir() {
		return Global.accessor.getMinecraftDir();
	}

	@Override
	public int getDisplayWidth() {
		return mc.resolution.getWidthScreenCoords();
	}

	@Override
	public int getDisplayHeight() {
		return mc.resolution.getHeightScreenCoords();
	}

	@Override
	public int getScaledWidth() {
		return mc.resolution.getScaledWidthScreenCoords();
	}

	@Override
	public int getScaledHeight() {
		return mc.resolution.getScaledHeightScreenCoords();
	}

	@Override
	public int getGuiScaleFactor() {
		return mc.resolution.getScale();
	}

	@Override
	public void addWorldListener(World world, WorldListener listener) {
		worldAccessImpl.listeners.add(listener);
	}

	@Override
	public void removeWorldListener(World world, WorldListener listener) {
		worldAccessImpl.listeners.remove(listener);
	}

	@Override
	public Player getThePlayer() {
		PlayerLocal player = mc.thePlayer;
		if(player != playerWrapper.player) {
			playerWrapper.player = player;
		}
		return playerWrapper;
	}

	@Override
	public int generateTexture() {
		return GLAllocation.generateTexture();
	}

	@Override
	public int getTexture(String path) {
		return mc.textureManager.loadTexture(path).id();
	}

	@Override
	public BufferedImage getTextureAsImage(String path) {

		try (InputStream stream = mc.texturePackList.getResourceAsStream(path)) {
			try {
				return ImageIO.read(stream);
			} catch (Exception e) {
				e.printStackTrace();
			}
		} catch (Exception ignored) {}

		return null;
	}

	@Override
	public ByteBuffer getBufferWithCapacity(int capacity) {
		Buffer.checkBufferSize(capacity);
		return Buffer.buffer;
	}

	@Override
	public boolean isGuiVisible() {
		return GameSettings.IMMERSIVE_MODE.value <= 1;
	}

	@Override
	public boolean isChatOpened() {
		return mc.currentScreen instanceof ScreenChat;
	}

	@Override
	public boolean doesPlayerHaveCompass() {
		PlayerWrapper wrapper = (PlayerWrapper) getThePlayer();
		var player = wrapper.player;
		for(int i=0; i < player.inventory.getContainerSize(); i++) {
			ItemStack stack = player.inventory.getItem(i);
			if(stack != null && Items.TOOL_COMPASS.equals(stack.getItem())) {
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean isDebugScreenOpened() {
		return GameSettings.SHOW_DEBUG_SCREEN.value;
	}

	@Override
	public boolean isMultiplayer(World world) {
		return world instanceof WorldClient;
	}

	@Override
	public String getWorldDirectoryName(World world) {
		LevelStorageClientSP saveHandler = (LevelStorageClientSP) world.getLevelStorage();
		File saveDirectory = ReflectUtils.getValue(ReflectUtils.getField(LevelStorageBase.class, "saveDirectory"), saveHandler, File.class);
		return saveDirectory.getName();
	}

	@Override
	public String getServerName(World world) {
		WorldClient worldClient = (WorldClient) world;
		PacketHandlerClient sendQueue = mc.getSendQueue();
		NetworkManager netManager = ReflectUtils.getValue(ReflectUtils.getField(PacketHandlerClient.class, "netManager"), sendQueue, NetworkManager.class);
		Socket socket = ReflectUtils.getValue(ReflectUtils.getField(NetworkManager.class, "networkSocket"), netManager, Socket.class);
		return socket.getInetAddress().toString() + ":" + socket.getPort();
	}

	@Override
	public boolean isCharacterAllowed(char c) {
		return NetCharacters.isAllowed(c);
	}

	@Override
	public float getScreenPaddingPercentage() {
		return GameSettings.SCREEN_PADDING.value * 0.125f;
	}

	@Override
	public void onWorldChanged(World world) {
		if(world != null) {
			world.addListener(worldAccessImpl);
		}
	}

	@Override
	public void setupBlockRenderTypes(BlockRenderManager m) {
		m.setRenderType(Blocks.GLASS, RenderType.INVISIBLE);
		m.setRenderType(Blocks.TORCH_COAL, RenderType.INVISIBLE);

		m.setRenderType(Blocks.TALLGRASS, RenderType.INVISIBLE);
		m.setRenderType(Blocks.TALLGRASS_FERN, RenderType.INVISIBLE);
		m.setRenderType(Blocks.FLOWER_RED, RenderType.INVISIBLE);
		m.setRenderType(Blocks.FLOWER_YELLOW, RenderType.INVISIBLE);
		m.setRenderType(Blocks.ALGAE, RenderType.INVISIBLE);

		m.setRenderType(Blocks.FLUID_WATER_FLOWING, RenderType.TRANSPARENT);
		m.setRenderType(Blocks.FLUID_WATER_STILL, RenderType.TRANSPARENT);
		m.setRenderType(Blocks.ICE, RenderType.TRANSPARENT);
	}

	@Override
	public boolean getEnableCheats() {
		return mc.currentWorld.isClientSide || mc.currentWorld.getLevelData().getCheatsEnabled();
	}

	public DimensionWrapper getDimensionWrapper(Dimension dimension) {
		return dimensionWrappers.computeIfAbsent(dimension, DimensionWrapper::new);
	}

	@Override
	public IDimension getDimension(String id) {
		try {
			return getDimensionWrapper(Dimension.getDimensionList().get(Integer.parseInt(id)));
		}catch (NumberFormatException e) {
			return null;
		}
	}

	@Override
	public IDimension getDimensionFromWorld(World world) {
		return getDimensionWrapper(world.dimension);
	}

	@Override
	public IDimension getDefaultDimension(World world) {
		return getDimensionWrapper(Dimension.OVERWORLD);
	}

	@Override
	public TileColors getTileColors() {
		return TileColorsBTA.instance;
	}

	@Override
	public InputStream getResource(String path) {
		return mc.texturePackList.getResourceAsStream(path);
	}

}
