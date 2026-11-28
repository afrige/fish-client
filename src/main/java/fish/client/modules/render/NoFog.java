package fish.client.modules.render;
import fish.client.core.Category; import fish.client.core.Module;
public final class NoFog extends Module { public static NoFog INSTANCE; public NoFog(){super("No Fog","Disables fog rendering (client-side)",Category.RENDER); INSTANCE=this;} public static boolean active(){return INSTANCE!=null&&INSTANCE.isEnabled();} }
