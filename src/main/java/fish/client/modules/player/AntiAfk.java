package fish.client.modules.player;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events; import fish.client.settings.NumberSetting;
public final class AntiAfk extends Module {
	private final NumberSetting interval = add(new NumberSetting("Interval","Seconds between small jumps",30,5,120,5,"s"));
	private long next;
	public AntiAfk(){super("Anti AFK","Performs small jump to avoid AFK kick",Category.PLAYER); listen(Events.Tick.class,e->tick());}
	private void tick(){ if(mc.player==null||mc.screen!=null||!mc.player.onGround()) return; long now=System.currentTimeMillis(); if(now>=next){ mc.player.jumpFromGround(); next=now + (long)(interval.floatValue()*1000); } }
	@Override protected void onEnable(){ next=System.currentTimeMillis()+5000; }
}