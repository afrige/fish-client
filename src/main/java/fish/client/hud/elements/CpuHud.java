package fish.client.hud.elements;
import fish.client.core.FishClient; import fish.client.gui.render.RenderUtil; import fish.client.hud.HudAnchor; import fish.client.hud.HudModule; import net.minecraft.client.gui.GuiGraphics; import java.util.Locale;
public final class CpuHud extends HudModule {
  public CpuHud(){ super("CPU","Process CPU usage",false,HudAnchor.TOP_LEFT,4,114); }
  @Override public int width(){return 110;} @Override public int height(){return 18;}
  @Override public void draw(GuiGraphics g,float p,boolean e){ panel(g,width(),height()); double c=FishClient.get().performance().cpuLoad(); String v=c<0?"N/A":String.format(Locale.ROOT,"%.0f%%",c*100); text(g,"CPU",6,5,FishClient.get().theme().textDim()); text(g,v,width()-6-RenderUtil.width(v),5,textColor.argb()); }
}
