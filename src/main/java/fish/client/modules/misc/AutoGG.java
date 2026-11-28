package fish.client.modules.misc;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events; import fish.client.settings.TextSetting;
public final class AutoGG extends Module {
	public final TextSetting msg = add(new TextSetting("Message","Message sent on death screen","gg",64));
	private boolean sent;
	public AutoGG(){super("Auto GG","Sends a message after you die (client chat)",Category.MISC); listen(Events.Tick.class,e->tick());}
	private void tick(){ if(mc.player==null) return; boolean dead = mc.screen instanceof net.minecraft.client.gui.screens.DeathScreen; if(dead && !sent){ sent=true; if(mc.getConnection()!=null) mc.getConnection().sendChat(msg.get()); } if(!dead) sent=false; }
}