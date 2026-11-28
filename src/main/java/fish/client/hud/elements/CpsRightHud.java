package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class CpsRightHud extends TextHud { public CpsRightHud(){ super("CPS Right","Right click CPS",false,HudAnchor.BOTTOM_LEFT,4,224);} @Override protected String label(){return "RMB";} @Override protected String value(){ return String.valueOf(fish.client.utils.CpsTracker.RIGHT.cps(System.currentTimeMillis())); } }

