package fish.client.modules.render;
import fish.client.core.Category; import fish.client.core.Module;
public final class NoHurtBob extends Module {
  public static NoHurtBob INSTANCE;
  public NoHurtBob(){ super("No Hurt Bob","Disables damage view bobbing",Category.RENDER); INSTANCE=this; }
  public static boolean active(){ return INSTANCE!=null && INSTANCE.isEnabled(); }
}
