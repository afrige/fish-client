package fish.client.modules.player;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events;
public final class AutoWalk extends Module {
	public AutoWalk(){super("Auto Walk","Automatically walks forward",Category.PLAYER); listen(Events.Tick.class,e->tick());}
	private void tick(){ if(mc.player==null||mc.screen!=null) return; mc.options.keyUp.setDown(true); }
	@Override protected void onDisable(){ if(mc.options!=null) mc.options.keyUp.setDown(false); }
}