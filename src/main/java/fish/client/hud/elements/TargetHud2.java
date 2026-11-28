package fish.client.hud.elements;
import fish.client.core.FishClient; import fish.client.gui.render.RenderUtil; import fish.client.hud.HudAnchor; import fish.client.hud.HudModule; import net.minecraft.client.gui.GuiGraphics; import net.minecraft.world.entity.LivingEntity;
public final class TargetHud2 extends HudModule {
  public TargetHud2(){ super("Target Info HUD","Shows current target info panel",false,HudAnchor.TOP_CENTER,0,90); }
  @Override public int width(){ return 140; } @Override public int height(){ return 28; }
  @Override public void draw(GuiGraphics g,float p,boolean e){ panel(g,width(),height()); LivingEntity t = mc.crosshairPickEntity instanceof LivingEntity l?l:null; if(t==null){ text(g,"Target",6,5,FishClient.get().theme().textDim()); text(g,"None",width()-6-RenderUtil.width("None"),5,textColor.argb()); return; } String name=RenderUtil.trim(t.getName().getString(),80); String hp=String.format("%.1f❤ %.1fm", t.getHealth(), mc.player!=null?mc.player.distanceTo(t):0); text(g,name,6,4,textColor.argb()); text(g,hp,6,15,FishClient.get().theme().textDim()); }
}
