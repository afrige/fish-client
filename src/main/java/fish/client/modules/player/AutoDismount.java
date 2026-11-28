package fish.client.modules.player;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events;
public final class AutoDismount extends Module {
  private boolean wasSneak;
  public AutoDismount(){ super("Auto Dismount","Dismounts when sneak is pressed",Category.PLAYER); listen(Events.Tick.class,e->tick()); }
  private void tick(){ if(mc.player==null||mc.screen!=null) return; boolean sneak=mc.options.keyShift.isDown(); if(sneak&&!wasSneak && mc.player.isPassenger()) mc.player.stopRiding(); wasSneak=sneak; }
}