package fish.client.hud.elements;
import fish.client.core.FishClient; import fish.client.gui.render.RenderUtil; import fish.client.hud.HudAnchor; import fish.client.hud.HudModule; import net.minecraft.client.gui.GuiGraphics;
public final class GcHud extends HudModule {
  public GcHud(){ super("GC Count","Garbage collections since last sample",false,HudAnchor.TOP_LEFT,4,134); }
  @Override public int width(){return 110;} @Override public int height(){return 18;}
  @Override public void draw(GuiGraphics g,float p,boolean e){ panel(g,width(),height()); String v=String.valueOf(FishClient.get().performance().gcSinceLastSample()); text(g,"GC",6,5,FishClient.get().theme().textDim()); text(g,v,width()-6-RenderUtil.width(v),5,textColor.argb()); }
}
