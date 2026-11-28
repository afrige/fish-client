package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
import net.minecraft.util.Mth;
public final class YawHud extends TextHud {
  public YawHud(){ super("Yaw","Player yaw",false,HudAnchor.TOP_RIGHT,4,274); }
  @Override protected String label(){ return "Yaw"; }
  @Override protected String value(){ if(mc.player==null) return "-"; return String.format(java.util.Locale.ROOT,"%.1f", Mth.wrapDegrees(mc.player.getYRot())); }
}