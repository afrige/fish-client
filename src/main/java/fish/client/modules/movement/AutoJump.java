package fish.client.modules.movement;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events;
public final class AutoJump extends Module {
	public AutoJump(){super("Auto Jump","Automatically jumps while moving on ground",Category.MOVEMENT); listen(Events.Tick.class,e->tick());}
	private void tick(){ if(mc.player==null||mc.screen!=null) return; if(mc.player.onGround() && (mc.options.keyUp.isDown()||mc.options.keyLeft.isDown()||mc.options.keyRight.isDown()||mc.options.keyDown.isDown())) mc.player.jumpFromGround(); }
}