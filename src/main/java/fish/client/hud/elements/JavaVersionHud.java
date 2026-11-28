package fish.client.hud.elements;
import fish.client.core.FishClient; import fish.client.gui.render.RenderUtil; import fish.client.hud.HudAnchor; import fish.client.hud.HudModule; import net.minecraft.client.gui.GuiGraphics;
public final class JavaVersionHud extends HudModule {
  public JavaVersionHud(){ super("Java Version","Java runtime version",false,HudAnchor.TOP_LEFT,4,154); }
  @Override public int width(){return 150;} @Override public int height(){return 18;}
  @Override public void draw(GuiGraphics g,float p,boolean e){ panel(g,width(),height()); String v=RenderUtil.trim(System.getProperty("java.version","?"),90); text(g,"Java",6,5,FishClient.get().theme().textDim()); text(g,v,width()-6-RenderUtil.width(v),5,textColor.argb()); }
}
