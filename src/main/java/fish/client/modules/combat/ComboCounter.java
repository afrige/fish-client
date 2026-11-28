package fish.client.modules.combat;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events; import fish.client.settings.BooleanSetting;
public final class ComboCounter extends Module {
  public static ComboCounter INSTANCE; public final BooleanSetting resetOnMiss = add(new BooleanSetting("Reset On Miss","Reset combo when swinging at air",false));
  private int combo; private long lastHitMs; private long lastAttackMs;
  public ComboCounter(){ super("Combo Counter","Tracks your hit combo (informational)",Category.COMBAT); INSTANCE=this; listen(Events.Tick.class,e->tick()); }
  public static void onHit(){ if(INSTANCE!=null) INSTANCE.hit(); } public static void onDamageTaken(){ if(INSTANCE!=null) INSTANCE.combo=0; }
  private void hit(){ long now=System.currentTimeMillis(); combo = (now-lastHitMs<3000)?combo+1:1; lastHitMs=now; lastAttackMs=now; }
  private void tick(){ if(System.currentTimeMillis()-lastHitMs>4000) combo=0; if(resetOnMiss.on() && mc.player!=null && mc.options!=null && mc.options.keyAttack.consumeClick() && mc.crosshairPickEntity==null){ if(System.currentTimeMillis()-lastAttackMs>300) combo=0; } }
  public int combo(){ return combo; }
}
