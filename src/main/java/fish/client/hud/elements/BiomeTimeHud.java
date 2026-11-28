package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class BiomeTimeHud extends TextHud {
  public BiomeTimeHud(){ super("World Time","In-game time",false,HudAnchor.TOP_LEFT,4,122); }
  @Override protected String label(){ return "World"; }
  @Override protected String value(){ if(mc.level==null) return "-"; long t = mc.level.getDayTime()%24000L; int h=(int)((t/1000L+6)%24); int m=(int)((t%1000L)*60/1000L); return String.format(java.util.Locale.ROOT,"%02d:%02d",h,m); }
}