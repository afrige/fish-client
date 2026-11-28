package fish.client.hud.elements;
import fish.client.core.FishClient;
import fish.client.gui.render.RenderUtil;
import fish.client.hud.HudAnchor;
import fish.client.hud.HudModule;
import net.minecraft.client.gui.GuiGraphics;
import java.util.Locale;
public final class FrameTimeHud extends HudModule {
    public FrameTimeHud(){ super("Frame Time","Average frame render time",false,HudAnchor.TOP_LEFT,4,74); }
    @Override public int width(){ return 116; }
    @Override public int height(){ return 18; }
    @Override public void draw(GuiGraphics g,float p,boolean e){ panel(g,width(),height()); double ms=FishClient.get().performance().frameTimeMs(); String v=String.format(Locale.ROOT,"%.2f ms",ms); text(g,"Frame",6,5,FishClient.get().theme().textDim()); text(g,v,width()-6-RenderUtil.width(v),5,textColor.argb()); }
}
