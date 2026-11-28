package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
public final class RealTimeHud extends TextHud {
  public RealTimeHud(){ super("Real Time","Local system clock",false,HudAnchor.TOP_LEFT,4,90); }
  @Override protected String label(){ return "Time"; }
  @Override protected String value(){ return LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")); }
}