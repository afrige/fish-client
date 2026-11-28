package fish.client.modules.misc;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events;
public final class ChatClearOnJoin extends Module {
  private boolean inWorld;
  public ChatClearOnJoin(){ super("Clear Chat On Join","Clears chat when entering a world",Category.MISC); listen(Events.Tick.class,e->{ boolean now=mc.level!=null && mc.player!=null; if(now && !inWorld && mc.gui!=null) mc.gui.getChat().clearMessages(false); inWorld=now; }); }
}
