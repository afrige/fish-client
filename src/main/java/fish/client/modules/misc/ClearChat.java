package fish.client.modules.misc;
import fish.client.core.Category;
import fish.client.core.Module;
public final class ClearChat extends Module { public ClearChat(){super("Clear Chat","Clears local chat",Category.MISC);} @Override protected void onEnable(){ if(mc.gui!=null) mc.gui.getChat().clearMessages(true); setEnabled(false,false); } }