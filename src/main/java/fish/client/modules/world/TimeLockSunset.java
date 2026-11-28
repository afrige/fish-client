package fish.client.modules.world;
import fish.client.core.Category; import fish.client.core.Module;
public final class TimeLockSunset extends Module { public static TimeLockSunset INSTANCE; public TimeLockSunset(){super("Lock Sunset","Locks client time to sunset",Category.WORLD); INSTANCE=this;} public static boolean active(){return INSTANCE!=null&&INSTANCE.isEnabled();} }