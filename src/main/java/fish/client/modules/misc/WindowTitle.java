package fish.client.modules.misc;
import fish.client.core.Category; import fish.client.core.Module;
public final class WindowTitle extends Module { public static WindowTitle INSTANCE; public WindowTitle(){super("Custom Window Title","Shows Fish Client in window title",Category.MISC); INSTANCE=this;} public static boolean active(){return INSTANCE!=null&&INSTANCE.isEnabled();} }