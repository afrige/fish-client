package fish.client.modules.player;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events;
public final class AutoRespawn extends Module {
	public AutoRespawn(){super("Auto Respawn","Automatically respawn on death",Category.PLAYER); listen(Events.Tick.class,e->tick());}
	private void tick(){ if(mc.player!=null && mc.player.isDeadOrDying() && mc.screen instanceof net.minecraft.client.gui.screens.DeathScreen){ mc.player.respawn(); mc.setScreen(null); } }
}