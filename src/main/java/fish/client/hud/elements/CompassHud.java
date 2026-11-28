package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class CompassHud extends TextHud {
  public CompassHud(){ super("Compass","Simple compass direction",false,HudAnchor.TOP_CENTER,0,40);} 
  public static String dir(float yaw){ yaw=net.minecraft.util.Mth.wrapDegrees(yaw); String[] d={"S","SW","W","NW","N","NE","E","SE"}; int i=(int)Math.round((yaw+180)/45.0)%8; return d[i]; }
  @Override protected String label(){return "Compass";} 
  @Override protected String value(){ return mc.player==null?"-":dir(mc.player.getYRot()); }
}