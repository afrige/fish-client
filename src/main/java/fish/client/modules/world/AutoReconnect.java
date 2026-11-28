package fish.client.modules.world;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events; import fish.client.settings.NumberSetting;
public final class AutoReconnect extends Module {
	public static AutoReconnect INSTANCE; public final NumberSetting delay = add(new NumberSetting("Delay","Seconds before reconnect",5,1,30,1,"s"));
	public AutoReconnect(){super("Auto Reconnect","Reconnects to last server after disconnect",Category.WORLD); INSTANCE=this;}
}