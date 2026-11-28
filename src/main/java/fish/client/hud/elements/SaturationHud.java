package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class SaturationHud extends TextHud {
  public SaturationHud(){ super("Saturation","Food saturation only",false,HudAnchor.BOTTOM_LEFT,4,176); }
  @Override protected String label(){ return "Sat"; }
  @Override protected String value(){ if(mc.player==null) return "-"; return String.format(java.util.Locale.ROOT,"%.1f", mc.player.getFoodData().getSaturationLevel()); }
}