package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class DurabilityHudSimple extends TextHud {
  public DurabilityHudSimple(){ super("Hand Durability","Main hand durability",false,HudAnchor.BOTTOM_LEFT,4,160); }
  @Override protected String label(){ return "Dur"; }
  @Override protected String value(){ if(mc.player==null) return "-"; var s=mc.player.getMainHandItem(); if(s.isEmpty()||!s.isDamageableItem()) return "-"; return (s.getMaxDamage()-s.getDamageValue())+"/"+s.getMaxDamage(); }
}