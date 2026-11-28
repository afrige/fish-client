package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class ArmorPointsHud extends TextHud {
  public ArmorPointsHud(){ super("Armor Points","Armor value",false,HudAnchor.BOTTOM_LEFT,4,192); }
  @Override protected String label(){ return "Armor"; }
  @Override protected String value(){ if(mc.player==null) return "-"; return mc.player.getArmorValue()+"/20"; }
}