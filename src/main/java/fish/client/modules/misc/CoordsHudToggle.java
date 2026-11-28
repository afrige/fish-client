package fish.client.modules.misc;
import fish.client.core.Category;
import fish.client.core.Module;
public final class CoordsHudToggle extends Module {
  public CoordsHudToggle(){ super("Coords Quick Copy","Copies coords to clipboard when enabled", Category.MISC); }
  @Override protected void onEnable(){ if(mc.player!=null){ String s=Math.round(mc.player.getX())+" "+Math.round(mc.player.getY())+" "+Math.round(mc.player.getZ()); mc.keyboardHandler.setClipboard(s); fish.client.core.FishClient.get().notifications().success("Coords",s);} setEnabled(false,false); }
}