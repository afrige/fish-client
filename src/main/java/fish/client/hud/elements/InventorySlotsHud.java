package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class InventorySlotsHud extends TextHud {
  public InventorySlotsHud(){ super("Inventory","Free inventory slots",false,HudAnchor.BOTTOM_LEFT,4,144); }
  @Override protected String label(){ return "Inv"; }
  @Override protected String value(){ if(mc.player==null) return "-"; int free=0; var inv=mc.player.getInventory(); for(int i=0;i<36;i++) if(inv.getItem(i).isEmpty()) free++; return free+"/36 free"; }
}