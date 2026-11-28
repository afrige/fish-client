package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
import net.minecraft.util.Mth;
public final class FacingHud extends TextHud {
  public FacingHud(){ super("Facing","Cardinal facing with axis",false,HudAnchor.TOP_RIGHT,4,194); }
  @Override protected String label(){ return "Facing"; }
  @Override protected String value(){ if(mc.player==null) return "-"; String dir=mc.player.getDirection().getName(); float yaw=Mth.wrapDegrees(mc.player.getYRot()); String axis = Math.abs(yaw%180) < 45 || Math.abs(yaw%180)>135 ? "Z" : "X"; return dir + " ("+axis+")"; }
}