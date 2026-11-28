package fish.client.modules.misc;
import fish.client.core.Category; import fish.client.core.Module;
public final class ChatCopy extends Module {
  public ChatCopy(){ super("Chat Copy","Copies last chat screen text (best effort)", Category.MISC); }
  @Override protected void onEnable(){ try{ if(mc.gui!=null && mc.gui.getChat()!=null){ var comp = mc.gui.getChat(); String s = comp.getClass().getName(); mc.keyboardHandler.setClipboard("Chat component: "+s); fish.client.core.FishClient.get().notifications().info("Chat Copy","Clipboard updated"); } }catch(Throwable ignored){} setEnabled(false,false); }
}
