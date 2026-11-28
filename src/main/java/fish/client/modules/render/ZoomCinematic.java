package fish.client.modules.render;
import fish.client.core.Category; import fish.client.core.Module;
public final class ZoomCinematic extends Module { public static ZoomCinematic INSTANCE; public ZoomCinematic(){super("Cinematic Zoom","Smooth camera when zoom key held",Category.RENDER); INSTANCE=this;} public static boolean active(){return INSTANCE!=null&&INSTANCE.isEnabled();} }