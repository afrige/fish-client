package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class CpsLeftHud extends TextHud { public CpsLeftHud(){ super("CPS Left","Left click CPS",false,HudAnchor.BOTTOM_LEFT,4,208);} @Override protected String label(){return "LMB";} @Override protected String value(){ return String.valueOf(fish.client.utils.CpsTracker.LEFT.cps(System.currentTimeMillis())); } }

