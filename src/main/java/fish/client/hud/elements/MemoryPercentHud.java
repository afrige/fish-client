package fish.client.hud.elements;
import fish.client.core.FishClient; import fish.client.gui.render.RenderUtil; import fish.client.hud.HudAnchor; import fish.client.hud.HudModule; import net.minecraft.client.gui.GuiGraphics;
public final class MemoryPercentHud extends HudModule {
  public MemoryPercentHud(){ super("Memory %","RAM usage percentage",false,HudAnchor.TOP_LEFT,4,194); }
  @Override public int width(){return 110;} @Override public int height(){return 18;}
  @Override public void draw(GuiGraphics g,float p,boolean e){ panel(g,width(),height()); var pm=FishClient.get().performance(); int pct=(int)(pm.usedMemory()*100/Math.max(1,pm.maxMemory())); String v=pct+"%"; text(g,"Mem",6,5,FishClient.get().theme().textDim()); text(g,v,width()-6-RenderUtil.width(v),5,textColor.argb()); }
}
