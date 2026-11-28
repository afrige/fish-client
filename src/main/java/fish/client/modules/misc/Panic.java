package fish.client.modules.misc;
import fish.client.core.Category; import fish.client.core.Module;
public final class Panic extends Module {
  public Panic(){ super("Panic","Disables all non-HUD modules",Category.MISC); }
  @Override protected void onEnable(){ var m=fish.client.core.FishClient.get().modules(); for(var mod: m.all()){ if(mod==this) continue; if(mod.getCategory()==Category.HUD) continue; if(mod.isSettingsOnly()) continue; if(mod.isEnabled()) mod.setEnabled(false,false); } setEnabled(false,false); fish.client.core.FishClient.get().notifications().warning("Panic","All modules disabled"); }
}
