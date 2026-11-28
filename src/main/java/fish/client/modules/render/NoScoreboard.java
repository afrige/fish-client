package fish.client.modules.render;
import fish.client.core.Category; import fish.client.core.Module;
public final class NoScoreboard extends Module { public static NoScoreboard INSTANCE; public NoScoreboard(){super("No Scoreboard","Hides sidebar scoreboard",Category.RENDER); INSTANCE=this;} public static boolean active(){return INSTANCE!=null&&INSTANCE.isEnabled();} }