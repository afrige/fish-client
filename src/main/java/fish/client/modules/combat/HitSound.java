package fish.client.modules.combat;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events; import fish.client.settings.BooleanSetting;
public final class HitSound extends Module {
  public final BooleanSetting onHit = add(new BooleanSetting("On Hit","Play sound on hit",true));
  public HitSound(){ super("Hit Sound","Plays a click sound when you attack an entity",Category.COMBAT); }
  public static void play(){ /* hooked from attack callback via module lookup */ }
}
