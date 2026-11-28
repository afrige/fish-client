package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class DayCounterHud extends TextHud {
  public DayCounterHud(){ super("Day Counter","In-game day count",false,HudAnchor.TOP_RIGHT,4,210); }
  @Override protected String label(){ return "Day"; }
  @Override protected String value(){ if(mc.level==null) return "-"; return String.valueOf(mc.level.getDayTime()/24000L); }
}