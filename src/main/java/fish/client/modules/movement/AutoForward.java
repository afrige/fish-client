package fish.client.modules.misc;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events; import fish.client.settings.BooleanSetting;
public final class AutoForward extends Module {
    public final BooleanSetting jump = add(new BooleanSetting("Jump in Water","Jump when in water",true));
    public AutoForward(){ super("Auto Forward","Automatically walks forward",Category.MISC); listen(Events.Tick.class,e->tick()); }
    @Override protected void onDisable(){ if(mc.options!=null) mc.options.keyUp.setDown(false); }
    private void tick(){ if(mc.player==null||mc.options==null){ if(mc.options!=null) mc.options.keyUp.setDown(false); return; } mc.options.keyUp.setDown(true); if(jump.on() && mc.player.isInWater()) mc.options.keyJump.setDown(true); }
}
