package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class WorldSeedHud extends TextHud {
  public WorldSeedHud(){ super("World Seed","Singleplayer world seed",false,HudAnchor.TOP_RIGHT,4,322);} 
  @Override protected String label(){return "Seed";} 
  @Override protected String value(){ try{ if(mc.hasSingleplayerServer()&&mc.getSingleplayerServer()!=null) return String.valueOf(mc.getSingleplayerServer().getWorldData().worldGenOptions().seed()); }catch(Throwable ignored){} return "-"; }
}