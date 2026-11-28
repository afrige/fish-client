package fish.client.modules.world;
import fish.client.core.Category; import fish.client.core.Module;
public final class TimeLockSunrise extends Module { public static TimeLockSunrise INSTANCE; public TimeLockSunrise(){super("Lock Sunrise","Locks client time to sunrise",Category.WORLD); INSTANCE=this;} public static boolean active(){return INSTANCE!=null&&INSTANCE.isEnabled();} }