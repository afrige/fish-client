package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class JavaMemoryHud extends TextHud {
  public JavaMemoryHud(){ super("Java Memory","JVM memory usage",false,HudAnchor.TOP_LEFT,4,106); }
  @Override protected String label(){ return "Mem"; }
  @Override protected String value(){ long used=(Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory())/1048576; long max=Runtime.getRuntime().maxMemory()/1048576; return used+"/"+max+"MB"; }
}