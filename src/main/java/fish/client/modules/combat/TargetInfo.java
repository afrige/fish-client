package fish.client.modules.combat;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events; import fish.client.gui.render.RenderUtil; import fish.client.settings.BooleanSetting; import fish.client.settings.NumberSetting; import net.minecraft.client.gui.GuiGraphics; import net.minecraft.world.entity.LivingEntity; import net.minecraft.world.item.ItemStack;
public final class TargetInfo extends Module {
  public final BooleanSetting showHealth = add(new BooleanSetting("Health","Show target health",true));
  public final BooleanSetting showDistance = add(new BooleanSetting("Distance","Show distance",true));
  public TargetInfo(){ super("Target Info","Shows info about entity you're aiming at",Category.COMBAT); listen(Events.HudRender.class,this::render); }
  private void render(Events.HudRender e){ if(mc.crosshairPickEntity instanceof LivingEntity t && mc.player!=null){ String s=t.getName().getString(); if(showHealth.on()) s+=" "+String.format("%.1f❤", t.getHealth()); if(showDistance.on()) s+=String.format(" %.1fm", mc.player.distanceTo(t)); RenderUtil.centeredText(e.graphics, s, e.graphics.guiWidth()/2f, e.graphics.guiHeight()/2f - 26, 0xFFFFFFFF, true); } }
}
