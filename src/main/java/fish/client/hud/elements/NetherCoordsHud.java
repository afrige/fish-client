package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class NetherCoordsHud extends TextHud {
  public NetherCoordsHud(){ super("Nether Coords","Overworld/nether converted coords",false,HudAnchor.TOP_RIGHT,4,258); }
  @Override protected String label(){ return "Nether"; }
  @Override protected String value(){ if(mc.player==null||mc.level==null) return "-"; double x=mc.player.getX(), z=mc.player.getZ(); String dim = String.valueOf(mc.level.dimension()); boolean nether = dim.contains("nether"); if(nether) return Math.round(x*8)+" "+Math.round(z*8)+" (OW)"; return Math.round(x/8)+" "+Math.round(z/8)+" (N)"; }
}
