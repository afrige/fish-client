package fish.client.modules.misc;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events; import fish.client.settings.NumberSetting;
public final class AutoQuit extends Module {
  public final NumberSetting health = add(new NumberSetting("Health","Quit when health <= value",4,1,20,1,"hp"));
  private boolean triggered;
  public AutoQuit(){ super("Auto Quit","Leaves world at low health (safety)",Category.MISC); listen(Events.Tick.class,e->tick()); }
  @Override protected void onDisable(){ triggered=false; }
  private void tick(){ if(mc.player==null || mc.level==null) return; if(!triggered && mc.player.getHealth()<=health.floatValue()){ triggered=true; if(mc.getConnection()!=null) mc.getConnection().getConnection().disconnect(net.minecraft.network.chat.Component.literal("Auto Quit: low health")); setEnabled(false,false); } }
}
