package fish.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import fish.client.core.FishClient;
import fish.client.modules.player.NoHurtCam;
import fish.client.modules.player.Zoom;
import fish.client.modules.render.CustomFov;
import fish.client.modules.render.MotionBlur;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	@Unique private static int fishclient$prevFbo = -1;
	@Unique private static int fishclient$prevTex = -1;
	@Unique private static int fishclient$prevW = -1;
	@Unique private static int fishclient$prevH = -1;
	@Unique private static boolean fishclient$prevInit = false;
	@Unique private static boolean fishclient$motionBlurFailed = false;

	@Inject(method = "render", at = @At("HEAD"))
	private void fishclient$onFrame(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
		FishClient client = FishClient.get();
		if (client != null) client.performance().onFrame();
	}

	@Inject(method = "render", at = @At("TAIL"))
	private void fishclient$motionBlur(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
		MotionBlur mb = MotionBlur.INSTANCE;
		Minecraft mc = Minecraft.getInstance();
		if (mb == null || !mb.isEnabled() || fishclient$motionBlurFailed || !renderLevel || mc.level == null || mc.getMainRenderTarget() == null) {
			if (mb != null && !mb.isEnabled()) fishclient$prevInit = false;
			return;
		}
		try {
			int w = mc.getMainRenderTarget().width;
			int h = mc.getMainRenderTarget().height;
			if (w <= 0 || h <= 0) return;
			fishclient$applyMotionBlur(w, h, mb.strength.floatValue());
		} catch (Throwable t) {
			fishclient$motionBlurFailed = true;
			fishclient$disposeMotionBlur();
			if (mb != null) mb.setEnabled(false);
			fish.client.notifications.NotificationManager nm = FishClient.get() != null ? FishClient.get().notifications() : null;
			if (nm != null) nm.warning("Motion Blur", "Disabled: " + t.getClass().getSimpleName());
		}
	}

	@Unique
	private static void fishclient$applyMotionBlur(int w, int h, float strength) {
		int mainFbo = org.lwjgl.opengl.GL11.glGetInteger(org.lwjgl.opengl.GL30.GL_FRAMEBUFFER_BINDING);
		if (fishclient$prevFbo == -1 || fishclient$prevW != w || fishclient$prevH != h) {
			fishclient$disposeMotionBlur();
			fishclient$prevTex = org.lwjgl.opengl.GL11.glGenTextures();
			org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, fishclient$prevTex);
			org.lwjgl.opengl.GL11.glTexParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, org.lwjgl.opengl.GL11.GL_TEXTURE_MIN_FILTER, org.lwjgl.opengl.GL11.GL_LINEAR);
			org.lwjgl.opengl.GL11.glTexParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, org.lwjgl.opengl.GL11.GL_TEXTURE_MAG_FILTER, org.lwjgl.opengl.GL11.GL_LINEAR);
			org.lwjgl.opengl.GL11.glTexParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, org.lwjgl.opengl.GL11.GL_TEXTURE_WRAP_S, org.lwjgl.opengl.GL12.GL_CLAMP_TO_EDGE);
			org.lwjgl.opengl.GL11.glTexParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, org.lwjgl.opengl.GL11.GL_TEXTURE_WRAP_T, org.lwjgl.opengl.GL12.GL_CLAMP_TO_EDGE);
			org.lwjgl.opengl.GL11.glTexImage2D(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, 0, org.lwjgl.opengl.GL11.GL_RGBA8, w, h, 0, org.lwjgl.opengl.GL11.GL_RGBA, org.lwjgl.opengl.GL11.GL_UNSIGNED_BYTE, (java.nio.ByteBuffer) null);
			fishclient$prevFbo = org.lwjgl.opengl.GL30.glGenFramebuffers();
			org.lwjgl.opengl.GL30.glBindFramebuffer(org.lwjgl.opengl.GL30.GL_FRAMEBUFFER, fishclient$prevFbo);
			org.lwjgl.opengl.GL30.glFramebufferTexture2D(org.lwjgl.opengl.GL30.GL_FRAMEBUFFER, org.lwjgl.opengl.GL30.GL_COLOR_ATTACHMENT0, org.lwjgl.opengl.GL11.GL_TEXTURE_2D, fishclient$prevTex, 0);
			int status = org.lwjgl.opengl.GL30.glCheckFramebufferStatus(org.lwjgl.opengl.GL30.GL_FRAMEBUFFER);
			org.lwjgl.opengl.GL30.glBindFramebuffer(org.lwjgl.opengl.GL30.GL_FRAMEBUFFER, mainFbo);
			if (status != org.lwjgl.opengl.GL30.GL_FRAMEBUFFER_COMPLETE) {
				fishclient$disposeMotionBlur();
				fishclient$motionBlurFailed = true;
				MotionBlur mb = MotionBlur.INSTANCE;
				if (mb != null) mb.setEnabled(false);
				fish.client.notifications.NotificationManager nm = FishClient.get() != null ? FishClient.get().notifications() : null;
				if (nm != null) nm.warning("Motion Blur", "Framebuffer unsupported; disabled");
				return;
			}
			fishclient$prevW = w; fishclient$prevH = h; fishclient$prevInit = false;
			return;
		}

		if (fishclient$prevInit) {
			// Blend previous frame over current frame for a trail effect.
			float a = Math.max(0.15f, Math.min(0.90f, strength));
			org.lwjgl.opengl.GL30.glBindFramebuffer(org.lwjgl.opengl.GL30.GL_FRAMEBUFFER, mainFbo);
			org.lwjgl.opengl.GL11.glPushAttrib(org.lwjgl.opengl.GL11.GL_ALL_ATTRIB_BITS);
			org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_DEPTH_TEST);
			org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_CULL_FACE);
			org.lwjgl.opengl.GL11.glDepthMask(false);
			org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_BLEND);
			org.lwjgl.opengl.GL11.glBlendFunc(org.lwjgl.opengl.GL11.GL_SRC_ALPHA, org.lwjgl.opengl.GL11.GL_ONE_MINUS_SRC_ALPHA);
			org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_TEXTURE_2D);
			org.lwjgl.opengl.GL13.glActiveTexture(org.lwjgl.opengl.GL13.GL_TEXTURE0);
			org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, fishclient$prevTex);
			org.lwjgl.opengl.GL11.glColor4f(1f, 1f, 1f, a);

			org.lwjgl.opengl.GL11.glMatrixMode(org.lwjgl.opengl.GL11.GL_PROJECTION);
			org.lwjgl.opengl.GL11.glPushMatrix();
			org.lwjgl.opengl.GL11.glLoadIdentity();
			org.lwjgl.opengl.GL11.glOrtho(0, w, 0, h, -1, 1);
			org.lwjgl.opengl.GL11.glMatrixMode(org.lwjgl.opengl.GL11.GL_MODELVIEW);
			org.lwjgl.opengl.GL11.glPushMatrix();
			org.lwjgl.opengl.GL11.glLoadIdentity();

			org.lwjgl.opengl.GL11.glBegin(org.lwjgl.opengl.GL11.GL_QUADS);
			org.lwjgl.opengl.GL11.glTexCoord2f(0f, 0f); org.lwjgl.opengl.GL11.glVertex2f(0f, 0f);
			org.lwjgl.opengl.GL11.glTexCoord2f(1f, 0f); org.lwjgl.opengl.GL11.glVertex2f(w, 0f);
			org.lwjgl.opengl.GL11.glTexCoord2f(1f, 1f); org.lwjgl.opengl.GL11.glVertex2f(w, h);
			org.lwjgl.opengl.GL11.glTexCoord2f(0f, 1f); org.lwjgl.opengl.GL11.glVertex2f(0f, h);
			org.lwjgl.opengl.GL11.glEnd();

			org.lwjgl.opengl.GL11.glPopMatrix();
			org.lwjgl.opengl.GL11.glMatrixMode(org.lwjgl.opengl.GL11.GL_PROJECTION);
			org.lwjgl.opengl.GL11.glPopMatrix();
			org.lwjgl.opengl.GL11.glMatrixMode(org.lwjgl.opengl.GL11.GL_MODELVIEW);
			org.lwjgl.opengl.GL11.glColor4f(1f, 1f, 1f, 1f);
			org.lwjgl.opengl.GL11.glDepthMask(true);
			org.lwjgl.opengl.GL11.glPopAttrib();
		}

		org.lwjgl.opengl.GL30.glBindFramebuffer(org.lwjgl.opengl.GL30.GL_READ_FRAMEBUFFER, mainFbo);
		org.lwjgl.opengl.GL30.glBindFramebuffer(org.lwjgl.opengl.GL30.GL_DRAW_FRAMEBUFFER, fishclient$prevFbo);
		org.lwjgl.opengl.GL30.glBlitFramebuffer(0, 0, w, h, 0, 0, w, h, org.lwjgl.opengl.GL11.GL_COLOR_BUFFER_BIT, org.lwjgl.opengl.GL11.GL_NEAREST);
		org.lwjgl.opengl.GL30.glBindFramebuffer(org.lwjgl.opengl.GL30.GL_FRAMEBUFFER, mainFbo);
		fishclient$prevInit = true;
	}

	@Unique
	private static void fishclient$disposeMotionBlur() {
		if (fishclient$prevFbo != -1) { org.lwjgl.opengl.GL30.glDeleteFramebuffers(fishclient$prevFbo); fishclient$prevFbo = -1; }
		if (fishclient$prevTex != -1) { org.lwjgl.opengl.GL11.glDeleteTextures(fishclient$prevTex); fishclient$prevTex = -1; }
		fishclient$prevW = -1; fishclient$prevH = -1; fishclient$prevInit = false;
	}

	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
	private void fishclient$fov(Camera camera, float partialTick, boolean useFovSetting, CallbackInfoReturnable<Float> cir) {
		float fov = cir.getReturnValueF();
		if (useFovSetting) {
			CustomFov custom = CustomFov.INSTANCE;
			if (custom != null && custom.isEnabled()) {
				float base = Minecraft.getInstance().options.fov().get();
				float modifier = custom.staticFov.on() ? 1f : net.minecraft.util.Mth.lerp(partialTick, this.fovModifier, this.fovModifier); // keep stable fallback
				float vanillaScaled = base * net.minecraft.util.Mth.lerp(partialTick, this.oldFovModifier, this.fovModifier);
				float extra = vanillaScaled == 0 ? 1f : fov / vanillaScaled;
				fov = custom.fov.floatValue() * net.minecraft.util.Mth.lerp(partialTick, this.oldFovModifier, this.fovModifier) * extra;
				if (custom.staticFov.on()) fov = custom.fov.floatValue() * extra;
			}
			Zoom zoom = Zoom.INSTANCE;
			if (zoom != null) fov *= zoom.fovMultiplier();
			cir.setReturnValue(fov);
		}
	}

	@org.spongepowered.asm.mixin.Shadow private float fovModifier;
	@org.spongepowered.asm.mixin.Shadow private float oldFovModifier;

	@Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
	private void fishclient$hurtCam(PoseStack poseStack, float partialTick, CallbackInfo ci) {
		NoHurtCam m = NoHurtCam.INSTANCE;
		if (m != null && m.isEnabled() && m.strength.get() <= 0) ci.cancel();
	}
}
