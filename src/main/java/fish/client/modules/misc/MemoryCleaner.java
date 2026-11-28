package fish.client.modules.misc;
import fish.client.core.Category; import fish.client.core.Module;
public final class MemoryCleaner extends Module {
  public MemoryCleaner(){ super("Memory Clean","Runs GC when enabled (manual)",Category.MISC); }
  @Override protected void onEnable(){ System.gc(); fish.client.core.FishClient.get().notifications().info("Memory","GC requested"); setEnabled(false,false); }
}