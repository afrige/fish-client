package fish.client.modules.misc;
import fish.client.core.Category; import fish.client.core.Module;
public final class ChatTimestamps extends Module { public static ChatTimestamps INSTANCE; public ChatTimestamps(){super("Chat Timestamps","Adds timestamps to chat messages",Category.MISC); INSTANCE=this;} public static boolean active(){return INSTANCE!=null&&INSTANCE.isEnabled();} }