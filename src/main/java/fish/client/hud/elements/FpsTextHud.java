package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class FpsTextHud extends TextHud {
  public FpsTextHud(){ super("FPS Simple","Simple FPS text",false,HudAnchor.TOP_LEFT,4,138); }
  @Override protected String label(){ return "FPS"; }
  @Override protected String value(){ return String.valueOf(fish.client.core.FishClient.get().performance().currentFps()); }
}