package dev.apollointhehouse.bestmap.mixin;

import net.minecraft.client.option.GameSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameSettings.class)
public abstract class GameSettingsMixin {
	@Inject(method = "saveOptions", at = @At("RETURN"))
	private static void saveOptions(CallbackInfo ci) {

	}
}
