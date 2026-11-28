package fish.client.hud.elements;
import fish.client.core.FishClient; import fish.client.gui.render.RenderUtil; import fish.client.hud.HudAnchor; import fish.client.hud.HudModule; import net.minecraft.client.gui.GuiGraphics;
public final class PacketsHud extends HudModule {
  public PacketsHud(){ super("Connection","Connection state indicator",false,HudAnchor.TOP_LEFT,4,234); }
  @Override public int width(){return 140;} @Override public int height(){return 18;}
  @Override public void draw(GuiGraphics g,float p,boolean e){ panel(g,width(),height()); String v=mc.getConnection()!=null?"Connected":"Offline"; text(g,"Net",6,5,FishClient.get().theme().textDim()); text(g,v,width()-6-RenderUtil.width(v),5,textColor.argb()); }
}
