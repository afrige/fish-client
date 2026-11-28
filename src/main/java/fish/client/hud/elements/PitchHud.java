package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class PitchHud extends TextHud {
  public PitchHud(){ super("Pitch","Player pitch",false,HudAnchor.TOP_RIGHT,4,290); }
  @Override protected String label(){ return "Pitch"; }
  @Override protected String value(){ if(mc.player==null) return "-"; return String.format(java.util.Locale.ROOT,"%.1f", mc.player.getXRot()); }
}