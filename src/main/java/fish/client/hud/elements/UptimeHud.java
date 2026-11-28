package fish.client.hud.elements;
import fish.client.core.FishClient;
import fish.client.gui.render.RenderUtil;
import fish.client.hud.HudAnchor;
import fish.client.hud.HudModule;
import net.minecraft.client.gui.GuiGraphics;
public final class UptimeHud extends HudModule {
    public UptimeHud(){ super("Uptime","How long this session has been running",false,HudAnchor.TOP_LEFT,4,94); }
    @Override public int width(){ return 120; } @Override public int height(){ return 18; }
    @Override public void draw(GuiGraphics g,float p,boolean e){ panel(g,width(),height()); long ms=Math.max(0,System.currentTimeMillis()-FishClient.get().performance().sessionStart()); long s=ms/1000,m=s/60,h=m/60; s%=60; m%=60; String v=h>0?String.format("%dh %02dm",h,m):String.format("%dm %02ds",m,s); text(g,"Uptime",6,5,FishClient.get().theme().textDim()); text(g,v,width()-6-RenderUtil.width(v),5,textColor.argb()); }
}
