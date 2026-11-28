package fish.client.modules.misc;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events; import fish.client.settings.TextSetting;
public final class AutoMessage extends Module {
  public final TextSetting message = add(new TextSetting("Message","Message to send with keybind/use", "Hello from Fish Client!", 128));
  public AutoMessage(){ super("Quick Message","Sends your configured chat message when enabled",Category.MISC); }
  @Override protected void onEnable(){ if(mc.getConnection()!=null && message.get()!=null && !message.get().isBlank()) mc.getConnection().sendChat(message.get()); setEnabled(false,false); }
}
