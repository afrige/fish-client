package fish.client.modules.misc;
import fish.client.core.Category; import fish.client.core.Module;
public final class PackReload extends Module {
  public PackReload(){ super("Reload Resources","Reloads resource packs",Category.MISC); }
  @Override protected void onEnable(){ mc.execute(mc::reloadResourcePacks); setEnabled(false,false); }
}