package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class EntityCountHud extends TextHud {
  public EntityCountHud(){ super("Entity Count","Loaded entities around client",false,HudAnchor.TOP_RIGHT,4,226); }
  @Override protected String label(){ return "Entities"; }
  @Override protected String value(){ if(mc.level==null) return "-"; int c=0; for(var e: mc.level.entitiesForRendering()) c++; return String.valueOf(c); }
}