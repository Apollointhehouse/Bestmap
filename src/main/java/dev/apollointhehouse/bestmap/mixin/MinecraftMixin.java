package dev.apollointhehouse.bestmap.mixin;

import dev.apollointhehouse.bestmap.event.TickCallback;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
	@Inject(method = "runTick", at = @At("RETURN"))
	private static void onTick(CallbackInfo ci) {
		TickCallback.EVENT.emit((c) -> c.handle(new TickCallback.Event()));
	}
}
