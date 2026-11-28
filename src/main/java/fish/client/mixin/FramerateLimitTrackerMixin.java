package fish.client.mixin;

import com.mojang.blaze3d.platform.FramerateLimitTracker;
import fish.client.modules.performance.BackgroundFpsLimit;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FramerateLimitTracker.class)
public abstract class FramerateLimitTrackerMixin {
	@Inject(method = "getFramerateLimit", at = @At("RETURN"), cancellable = true)
	private void fishclient$background(CallbackInfoReturnable<Integer> cir) {
		BackgroundFpsLimit m = BackgroundFpsLimit.INSTANCE;
		if (m != null && m.isEnabled() && !Minecraft.getInstance().isWindowActive()) {
			cir.setReturnValue(Math.min(cir.getReturnValueI(), m.limit.intValue()));
		}
	}
}
