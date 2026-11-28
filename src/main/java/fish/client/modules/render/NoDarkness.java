package fish.client.modules.render;
import fish.client.core.Category; import fish.client.core.Module;
public final class NoDarkness extends Module { public static NoDarkness INSTANCE; public NoDarkness(){ super("No Darkness","Reduces darkness effect visuals (client-side)",Category.RENDER); INSTANCE=this; } public static boolean active(){ return INSTANCE!=null && INSTANCE.isEnabled(); } }
