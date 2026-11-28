package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class ServerIpHud extends TextHud {
  public ServerIpHud(){ super("Server IP","Current server address",false,HudAnchor.TOP_RIGHT,4,242); }
  @Override protected String label(){ return "IP"; }
  @Override protected String value(){ if(mc.getCurrentServer()!=null) return mc.getCurrentServer().ip; if(mc.hasSingleplayerServer()) return "Singleplayer"; return "-"; }
}