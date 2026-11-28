package fish.client.modules.misc;
import fish.client.core.Category; import fish.client.core.Module;
public final class LowFire extends Module { public static LowFire INSTANCE; public LowFire(){super("Low Fire","Lowers fire overlay height",Category.MISC); INSTANCE=this;} public static boolean active(){return INSTANCE!=null&&INSTANCE.isEnabled();} }