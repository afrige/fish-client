package fish.client.modules.movement;
import fish.client.core.Category; import fish.client.core.Module;
public final class SafeWalk extends Module { public static SafeWalk INSTANCE; public SafeWalk(){super("Safe Walk","Prevents walking off block edges (client-side)",Category.MOVEMENT); INSTANCE=this;} public static boolean active(){return INSTANCE!=null&&INSTANCE.isEnabled();} }