package fish.client.modules.render;
import fish.client.core.Category; import fish.client.core.Module;
public final class NoVignette extends Module { public static NoVignette INSTANCE; public NoVignette(){super("No Vignette","Hides vignette darkening",Category.RENDER); INSTANCE=this;} public static boolean active(){return INSTANCE!=null&&INSTANCE.isEnabled();} }