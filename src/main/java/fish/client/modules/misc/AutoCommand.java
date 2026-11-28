package fish.client.modules.misc;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events; import fish.client.settings.TextSetting;
public final class AutoCommand extends Module {
  public final TextSetting command = add(new TextSetting("Command","Command to run when enabled (without /)","fish",64));
  public AutoCommand(){ super("Quick Command","Runs configured command once when enabled",Category.MISC); }
  @Override protected void onEnable(){ if(mc.getConnection()!=null){ String c=command.get(); if(c!=null && !c.isBlank()){ if(c.startsWith("/")) c=c.substring(1); mc.getConnection().sendCommand(c); } } setEnabled(false,false); }
}
