package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class ReachHud extends TextHud {
  private static double lastReach; private static long lastTime;
  public ReachHud(){ super("Reach","Last hit reach distance (client-side)",false,HudAnchor.TOP_CENTER,0,72); }
  public static void record(double r){ lastReach=r; lastTime=System.currentTimeMillis(); }
  @Override protected String label(){ return "Reach"; }
  @Override protected String value(){ if(System.currentTimeMillis()-lastTime>5000) return "-"; return String.format(java.util.Locale.ROOT,"%.2f", lastReach); }
}