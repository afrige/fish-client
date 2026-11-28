package fish.client.modules.render;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.settings.NumberSetting;
public final class BrightnessBoost extends Module {
  public static BrightnessBoost INSTANCE;
  public final NumberSetting amount = add(new NumberSetting("Amount","Extra gamma while enabled",1.0,0.1,10.0,0.1));
  public BrightnessBoost(){ super("Brightness Boost","Extra brightness boost",Category.RENDER); INSTANCE=this; }
  public static double extra(){ return INSTANCE!=null && INSTANCE.isEnabled() ? INSTANCE.amount.get() : 0; }
}
