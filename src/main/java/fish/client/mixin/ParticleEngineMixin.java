package fish.client.mixin;

import fish.client.modules.render.ParticleControls;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
	@Inject(method = "add", at = @At("HEAD"), cancellable = true)
	private void fishclient$filter(Particle particle, CallbackInfo ci) {
		ParticleControls p = ParticleControls.INSTANCE;
		if (p != null && p.isEnabled() && !p.allow(particle)) {
			ci.cancel();
		}
	}
}
