package fish.client.modules.misc;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events;
public final class AutoScreenshot extends Module {
  private boolean wasDead;
  public AutoScreenshot(){ super("Death Screenshot","Takes screenshot on death",Category.MISC); listen(Events.Tick.class,e->tick()); }
  private void tick(){ if(mc.player==null) return; boolean dead = mc.player.isDeadOrDying(); if(dead && !wasDead){ try { net.minecraft.client.Screenshot.grab(mc.gameDirectory, mc.getMainRenderTarget(), t -> mc.execute(() -> fish.client.core.FishClient.get().notifications().info("Screenshot", t.getString()))); } catch(Throwable ignored){} } wasDead=dead; }
}