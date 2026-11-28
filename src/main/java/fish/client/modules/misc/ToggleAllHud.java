package fish.client.modules.misc;
import fish.client.core.Category; import fish.client.core.Module;
public final class ToggleAllHud extends Module {
  public ToggleAllHud(){ super("Toggle All HUD","Toggles all HUD modules",Category.MISC); }
  @Override protected void onEnable(){ boolean any=false; for(var m: fish.client.core.FishClient.get().modules().all()) if(m.getCategory()==Category.HUD && m.isEnabled()) any=true; for(var m: fish.client.core.FishClient.get().modules().all()) if(m.getCategory()==Category.HUD) m.setEnabled(!any); setEnabled(false,false); }
}