package fish.client.modules.player;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events; import fish.client.settings.NumberSetting;
public final class AutoSwing extends Module {
  public final NumberSetting interval = add(new NumberSetting("Interval","Swing interval in ticks",10,2,40,1,"t"));
  public AutoSwing(){ super("Auto Swing","Periodically swings hand (visual)",Category.PLAYER); listen(Events.Tick.class,e->{ if(mc.player!=null && mc.level!=null && mc.player.tickCount % Math.max(1,interval.intValue())==0) mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND); }); }
}
