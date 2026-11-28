package fish.client.mixin;

import fish.client.core.FishClient;
import fish.client.gui.theme.Theme;
import fish.client.utils.ColorUtil;
import java.util.function.IntSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fish Client loading screen. Progress always comes from the real resource reload. */
@Mixin(LoadingOverlay.class)
public abstract class LoadingOverlayMixin {
	@Shadow private float currentProgress;
	@Shadow @Final private boolean fadeIn;
	@Shadow @Final private ReloadInstance reload;
	@Shadow private long fadeOutStart;

	@Redirect(method = "render", at = @At(value = "INVOKE", target = "Ljava/util/function/IntSupplier;getAsInt()I"))
	private int fishclient$background(IntSupplier supplier) {
		return 0xFF040D18;
	}

	@Redirect(method = "render", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screens/LoadingOverlay;drawProgressBar(Lnet/minecraft/client/gui/GuiGraphics;IIIIF)V"))
	private void fishclient$progressBar(LoadingOverlay self, GuiGraphics g, int x1, int y1, int x2, int y2, float alpha) {
		int a = Math.round(alpha * 255);
		Theme t = Theme.OCEAN_BLUE;
		int h = 6;
		int cy = (y1 + y2) / 2;
		int r = 3;
		// track
		g.fill(x1, cy - h / 2, x2, cy + h / 2, ColorUtil.withAlpha(0x182A40, Math.round(a * 0.9f)));
		int fill = x1 + Mth.ceil((x2 - x1) * currentProgress);
		if (fill > x1) {
			for (int x = x1; x < fill; x++) {
				float f = (float) (x - x1) / Math.max(1, x2 - x1);
				int c = ColorUtil.lerp(t.accent(), t.accent2(), f);
				g.fill(x, cy - h / 2, x + 1, cy + h / 2, ColorUtil.withAlpha(c, a));
			}
			g.fill(x1, cy - h / 2, fill, cy - h / 2 + 1, ColorUtil.withAlpha(0xFFFFFF, Math.round(a * 0.35f)));
			g.fill(fill - 2, cy - h / 2 - 1, fill, cy + h / 2 + 1, ColorUtil.withAlpha(0xFFFFFF, a));
		}
		// outer glow
		g.fill(x1, cy + h / 2, x2, cy + h / 2 + 1, ColorUtil.withAlpha(t.accent2(), Math.round(a * 0.15f)));
	}

	@Inject(method = "render", at = @At("TAIL"))
	private void fishclient$label(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		Minecraft mc = Minecraft.getInstance();
		if (!fadeIn || fadeOutStart > -1L || mc.font == null) return;
		int w = g.guiWidth();
		int h = g.guiHeight();
		int a = 255;
		int accent = 0xFF00D4FF;
		int accent2 = 0xFF2B8CFF;
		String brand = "FISH CLIENT";
		String ver = "v" + fish.client.core.FishClient.DISPLAY_VERSION;
		int bw = mc.font.width(brand);
		int cx = w / 2;
		int top = (int)(h * 0.38f);
		// simple glass card
		g.fill(cx - 150, top - 30, cx + 150, top + 92, 0x66101824);
		g.fill(cx - 150, top - 30, cx + 150, top - 29, ColorUtil.withAlpha(accent, 120));
		g.fill(cx - 150, top + 91, cx + 150, top + 92, ColorUtil.withAlpha(accent2, 90));
		g.drawString(mc.font, brand, cx - bw / 2, top, accent, false);
		g.drawString(mc.font, ver, cx - mc.font.width(ver) / 2, top + 12, 0xFF9FB3C8, false);
		int pct = Math.round(reload.getActualProgress() * 100);
		String status = reload.isDone() ? "Finishing up..." : "Loading resources...";
		String line = status + "  " + pct + "%";
		g.drawString(mc.font, line, cx - mc.font.width(line) / 2, top + 42, 0xFFEAF6FF, false);
		String tip = "Liquid glass HUD • Revamped GUI • Discord RPC";
		g.drawString(mc.font, tip, cx - mc.font.width(tip) / 2, top + 62, 0xFF87A9C6, false);
	}
}
