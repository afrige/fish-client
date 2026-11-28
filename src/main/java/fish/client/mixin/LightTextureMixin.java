package fish.client.mixin;

import fish.client.modules.render.Fullbright;
import fish.client.modules.render.BrightnessBoost;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Fullbright: treat the player as having night vision for lightmap purposes only. */
@Mixin(LightTexture.class)
public abstract class LightTextureMixin {
	@Redirect(method = "updateLightTexture", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/player/LocalPlayer;hasEffect(Lnet/minecraft/core/Holder;)Z"))
	private boolean fishclient$nightVision(LocalPlayer player, Holder<MobEffect> effect) {
		return Fullbright.active() || player.hasEffect(effect);
	}

	@Redirect(method = "updateLightTexture", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/GameRenderer;getNightVisionScale(Lnet/minecraft/world/entity/LivingEntity;F)F"))
	private float fishclient$nightVisionScale(LivingEntity entity, float partialTick) {
		float base = GameRenderer.getNightVisionScale(entity, partialTick);
		if (Fullbright.active()) base = Math.max(base, Fullbright.INSTANCE.strength.floatValue() / 100f);
		base = (float)Math.min(1.0, base + BrightnessBoost.extra() * 0.1f);
		return base;
	}
}
