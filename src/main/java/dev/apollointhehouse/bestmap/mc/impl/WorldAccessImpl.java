package dev.apollointhehouse.bestmap.mc.impl;

import dev.apollointhehouse.bestmap.event.UpdateChunksCallback;
import dev.apollointhehouse.bestmap.render.WorldListener;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.sound.SoundCategory;
import net.minecraft.core.world.LevelListener;

import java.util.ArrayList;
import java.util.List;

public class WorldAccessImpl implements LevelListener {

	public List<WorldListener> listeners = new ArrayList<>();

	@Override
	public void blockChanged(int x, int y, int z) {
		for (WorldListener listener : listeners) {
			listener.onUpdateBlock(x, y, z);
		}
	}

	@Override
	public void entityAdded(Entity var1) {

	}

	@Override
	public void entityRemoved(Entity var1) {

	}

	@Override
	public void levelEvent(Player var1, int var2, int var3, int var4, int var5, int var6) {

	}

	@Override
	public void playSound(Entity player, String var1, SoundCategory var2, double var3, double var5, double var7, float var9, float var10) {

	}

	@Override
	public void setBlocksDirty(int var1, int var2, int var3, int var4, int var5, int var6) {
		for (WorldListener listener : listeners) {
			listener.onUpdateBlocks(var1, var2, var3, var4, var5, var6);
		}
	}

	@Override
	public void tileEntityChanged(int var1, int var2, int var3, TileEntity var4) {

	}


	@Override
	public void addParticle(String var1, double var2, double var4, double var6, double var8, double var10, double var12, int var14, double var15, boolean var17) {}

	@Override
	public void addParticle(String var1, double var2, double var4, double var6, double var8, double var10, double var12, int var14, boolean var15) {}

	@Override
	public void allChanged(boolean arg0, boolean arg1) {
		for(int i=0; i < listeners.size(); i++) {
			listeners.get(i).handle(new UpdateChunksCallback.Event());
		}
	}

	@Override
	public void playStreamingMusic(String arg0, String arg1, int arg2, int arg3, int arg4) {

	}

}
