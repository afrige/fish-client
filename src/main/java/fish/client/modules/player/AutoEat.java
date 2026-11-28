package fish.client.modules.player;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events; import fish.client.settings.NumberSetting;
public final class AutoEat extends Module {
  private final NumberSetting food = add(new NumberSetting("Food","Eat at food level",14,1,20,1));
  private boolean eating;
  public AutoEat(){ super("Auto Eat","Automatically eats food when hungry",Category.PLAYER); listen(Events.Tick.class,e->tick()); }
  private void tick(){
    if(mc.player==null||mc.screen!=null) return;
    if(mc.player.getFoodData().getFoodLevel()<=food.get()){ int slot=findFood(); if(slot!=-1){ mc.player.getInventory().setSelectedSlot(slot); mc.options.keyUse.setDown(true); eating=true; return; } }
    if(eating){ mc.options.keyUse.setDown(false); eating=false; }
  }
  private int findFood(){ for(int i=0;i<9;i++){ var s=mc.player.getInventory().getItem(i); if(s.getItem().components().has(net.minecraft.core.component.DataComponents.FOOD)) return i; } return -1; }
  @Override protected void onDisable(){ if(mc.options!=null) mc.options.keyUse.setDown(false); }
}