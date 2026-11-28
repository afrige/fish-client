package fish.client.mixin;

import fish.client.utils.CpsTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
	@Inject(method = "onButton", at = @At("HEAD"))
	private void fishclient$countClicks(long window, MouseButtonInfo info, int action, CallbackInfo ci) {
		Minecraft mc = Minecraft.getInstance();
		if (action != 1 || mc.screen != null || window != mc.getWindow().handle()) {
			return;
		}
		if (info.button() == 0) {
			CpsTracker.LEFT.click(System.currentTimeMillis());
		} else if (info.button() == 1) {
			CpsTracker.RIGHT.click(System.currentTimeMillis());
		}
	}
}
