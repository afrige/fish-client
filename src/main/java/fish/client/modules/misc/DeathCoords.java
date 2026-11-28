package fish.client.modules.misc;
import fish.client.core.Category;
import fish.client.core.Module;
public final class DeathCoords extends Module {
  private boolean wasDead;
  public DeathCoords(){ super("Death Coords","Shows death coords notification", Category.MISC); listen(fish.client.event.Events.Tick.class,e->tick()); }
  private void tick(){ if(mc.player==null) return; boolean dead=mc.player.isDeadOrDying(); if(dead&&!wasDead){ String s=Math.round(mc.player.getX())+" "+Math.round(mc.player.getY())+" "+Math.round(mc.player.getZ()); fish.client.core.FishClient.get().notifications().info("Death Coords",s); } wasDead=dead; }
}