package fish.client.modules.render;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.settings.BooleanSetting;
public final class ShowOwnName extends Module {
  public static ShowOwnName INSTANCE;
  public final BooleanSetting always = add(new BooleanSetting("Always","Show your name tag in third-person",true));
  public ShowOwnName(){ super("Show Own Name","Shows your own name tag in third-person",Category.RENDER); INSTANCE=this; }
  public static boolean active(){ return INSTANCE!=null && INSTANCE.isEnabled(); }
}
