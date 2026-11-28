package fish.client.modules.misc;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events; import fish.client.settings.NumberSetting;
public final class PingSound extends Module {
  private final NumberSetting threshold = add(new NumberSetting("Threshold","Ping spike threshold",200,50,2000,10,"ms"));
  private long last;
  public PingSound(){ super("Ping Alert","Notifies on high ping",Category.MISC); listen(Events.Tick.class,e->tick()); }
  private void tick(){ if(mc.player==null||mc.getConnection()==null) return; var info=mc.getConnection().getPlayerInfo(mc.player.getUUID()); if(info==null) return; int p=info.getLatency(); long now=System.currentTimeMillis(); if(p>=threshold.get() && now-last>15000){ last=now; fish.client.core.FishClient.get().notifications().warning("Ping Alert","Ping: "+p+"ms"); } }
}