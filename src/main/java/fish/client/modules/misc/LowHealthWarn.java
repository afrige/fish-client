package fish.client.modules.misc;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events; import fish.client.settings.NumberSetting;
public final class LowHealthWarn extends Module {
  private final NumberSetting hp = add(new NumberSetting("Health","Warn below health",6,1,20,1));
  private long last;
  public LowHealthWarn(){ super("Low Health Warn","Warns when health is low",Category.MISC); listen(Events.Tick.class,e->tick()); }
  private void tick(){ if(mc.player==null) return; float h=mc.player.getHealth(); long now=System.currentTimeMillis(); if(h<=hp.floatValue() && h>0 && now-last>8000){ last=now; fish.client.core.FishClient.get().notifications().warning("Low Health", String.format(java.util.Locale.ROOT,"%.1f HP",h)); } }
}