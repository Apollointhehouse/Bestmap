package dev.apollointhehouse.bestmap.mixin;

import dev.apollointhehouse.bestmap.event.UpdateChunksCallback;
import net.minecraft.client.render.RenderGlobal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderGlobal.class)
public class RenderGlobalMixin {
	@Inject(method = "allChanged()V", at = @At("HEAD"))
	void allChanged(CallbackInfo ci) {
		UpdateChunksCallback.EVENT.emit((c) -> c.handle(new UpdateChunksCallback.Event()));
	}
}
