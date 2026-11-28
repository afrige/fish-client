package fish.client.modules.render;
import fish.client.core.Category; import fish.client.core.Module;
public final class NoBossBar extends Module { public static NoBossBar INSTANCE; public NoBossBar(){super("No Boss Bar","Hides boss bars",Category.RENDER); INSTANCE=this;} public static boolean active(){return INSTANCE!=null&&INSTANCE.isEnabled();} }