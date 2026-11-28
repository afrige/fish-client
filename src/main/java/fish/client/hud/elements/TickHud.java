package fish.client.hud.elements;
import fish.client.core.FishClient; import fish.client.gui.render.RenderUtil; import fish.client.hud.HudAnchor; import fish.client.hud.HudModule; import net.minecraft.client.gui.GuiGraphics; import java.util.Locale;
public final class TickHud extends HudModule {
  public TickHud(){ super("Frame MS","Current frame time from FPS",false,HudAnchor.TOP_LEFT,4,214); }
  @Override public int width(){return 120;} @Override public int height(){return 18;}
  @Override public void draw(GuiGraphics g,float p,boolean e){ panel(g,width(),height()); int fps=Math.max(1, FishClient.get().performance().currentFps()); String v=String.format(Locale.ROOT,"%.1f ms/f",1000f/fps); text(g,"Frame",6,5,FishClient.get().theme().textDim()); text(g,v,width()-6-RenderUtil.width(v),5,textColor.argb()); }
}
