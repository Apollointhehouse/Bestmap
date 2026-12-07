package dev.apollointhehouse.bestmap.mixin;

import dev.apollointhehouse.bestmap.event.RenderGuiCallback;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin {
	@Inject(method = "updateCameraAndRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/toasts/GuiElementToastsHud;render(F)V"))
	void updateCameraAndRender(float partialTick, CallbackInfo ci) {
		RenderGuiCallback.EVENT.emit((c) -> c.handle(new RenderGuiCallback.Event(partialTick)));
	}
}
