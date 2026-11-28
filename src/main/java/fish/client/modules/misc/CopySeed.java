package fish.client.modules.misc;
import fish.client.core.Category; import fish.client.core.Module;
public final class CopySeed extends Module {
  public CopySeed(){ super("Copy Seed","Copies world seed (singleplayer/integrated only) when available",Category.MISC); }
  @Override protected void onEnable(){ try{ if(mc.hasSingleplayerServer() && mc.getSingleplayerServer()!=null){ long seed=mc.getSingleplayerServer().getWorldData().worldGenOptions().seed(); mc.keyboardHandler.setClipboard(String.valueOf(seed)); fish.client.core.FishClient.get().notifications().success("Seed","Copied "+seed); } else fish.client.core.FishClient.get().notifications().warning("Seed","Seed unavailable"); } catch(Throwable t){ fish.client.core.FishClient.get().notifications().warning("Seed","Unavailable"); } setEnabled(false,false); }
}
