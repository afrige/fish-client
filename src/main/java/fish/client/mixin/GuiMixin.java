package fish.client.mixin;

import fish.client.modules.combat.CustomCrosshair;
import fish.client.modules.render.NoBossBar;
import fish.client.modules.render.NoScoreboard;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {
	@Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
	private void fishclient$crosshair(GuiGraphics g, DeltaTracker delta, CallbackInfo ci) {
		CustomCrosshair c = CustomCrosshair.INSTANCE;
		Minecraft mc = Minecraft.getInstance();
		if (c != null && c.isEnabled() && mc.options.getCameraType().isFirstPerson() && !mc.player.isSpectator()) {
			g.nextStratum();
			c.draw(g);
			ci.cancel();
		}
	}

	@Inject(method = "renderBossOverlay", at = @At("HEAD"), cancellable = true, require = 0)
	private void fishclient$boss(GuiGraphics g, DeltaTracker delta, CallbackInfo ci) {
		if (NoBossBar.active()) ci.cancel();
	}

}
