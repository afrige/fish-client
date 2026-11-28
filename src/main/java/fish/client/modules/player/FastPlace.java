package fish.client.modules.player;
import fish.client.core.Category; import fish.client.core.Module;
public final class FastPlace extends Module {
  public static FastPlace INSTANCE;
  public final fish.client.settings.NumberSetting delay = add(new fish.client.settings.NumberSetting("Delay","Right-click delay ticks (client-side)",0,0,4,1,"t"));
  public FastPlace(){ super("Fast Place","Reduces right-click use delay",Category.PLAYER); INSTANCE=this; }
  public static int delayTicks(){ return INSTANCE!=null && INSTANCE.isEnabled() ? INSTANCE.delay.intValue() : -1; }
}
