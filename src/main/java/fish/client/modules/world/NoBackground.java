package fish.client.modules.world;
import fish.client.core.Category; import fish.client.core.Module;
public final class NoBackground extends Module { public static NoBackground INSTANCE; public NoBackground(){super("No Menu Background","Reduces dark background in menus while in world",Category.WORLD); INSTANCE=this;} public static boolean active(){return INSTANCE!=null&&INSTANCE.isEnabled();} }