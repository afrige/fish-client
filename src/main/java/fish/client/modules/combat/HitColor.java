package fish.client.modules.combat;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events; import fish.client.settings.NumberSetting;
public final class HitColor extends Module {
  public static HitColor INSTANCE;
  public final fish.client.settings.ColorSetting color = add(new fish.client.settings.ColorSetting("Color","Hit overlay color",0x80FF3A3A));
  public HitColor(){ super("Hit Color","Custom damage flash color hook (visual)",Category.COMBAT); INSTANCE=this; }
  public static int overlay(int original){ return INSTANCE!=null && INSTANCE.isEnabled() ? INSTANCE.color.argb() : original; }
}
