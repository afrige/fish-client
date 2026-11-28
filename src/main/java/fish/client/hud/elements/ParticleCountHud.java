package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class ParticleCountHud extends TextHud { public ParticleCountHud(){ super("Particles","Particle setting",false,HudAnchor.TOP_LEFT,4,186);} @Override protected String label(){return "Particles";} @Override protected String value(){ return String.valueOf(mc.options.particles().get()); } }