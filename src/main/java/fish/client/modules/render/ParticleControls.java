package fish.client.modules.render;

import fish.client.core.Category;
import fish.client.core.Module;
import fish.client.settings.BooleanSetting;
import fish.client.settings.NumberSetting;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.particle.CritParticle;
import net.minecraft.client.particle.ExplodeParticle;
import net.minecraft.client.particle.HugeExplosionParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.TerrainParticle;

/** Filters particles before they are added (ParticleEngineMixin). */
public final class ParticleControls extends Module {
	public static ParticleControls INSTANCE;
	public final NumberSetting amount = add(new NumberSetting("Amount", "Percentage of particles to keep", 100, 0, 100, 5, "%"));
	public final BooleanSetting blockBreak = add(new BooleanSetting("Block Break", "Show block breaking particles", true));
	public final BooleanSetting explosions = add(new BooleanSetting("Explosions", "Show explosion particles", true));
	public final BooleanSetting crits = add(new BooleanSetting("Critical Hits", "Show critical hit particles", true));

	public ParticleControls() {
		super("Particle Controls", "Reduce or hide particle types", Category.RENDER);
		INSTANCE = this;
	}

	public boolean allow(Particle p) {
		if (!blockBreak.on() && p instanceof TerrainParticle) {
			return false;
		}
		if (!explosions.on() && (p instanceof HugeExplosionParticle || p instanceof ExplodeParticle)) {
			return false;
		}
		if (!crits.on() && p instanceof CritParticle) {
			return false;
		}
		double a = amount.get();
		return a >= 100 || ThreadLocalRandom.current().nextDouble(100) < a;
	}
}
