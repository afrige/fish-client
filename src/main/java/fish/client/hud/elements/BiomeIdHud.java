package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class BiomeIdHud extends TextHud {
  public BiomeIdHud(){ super("Biome ID","Biome identifier",false,HudAnchor.TOP_RIGHT,4,306); }
  @Override protected String label(){ return "BiomeID"; }
  @Override protected String value(){ try{ if(mc.level==null||mc.player==null) return "-"; return mc.level.getBiome(mc.player.blockPosition()).unwrapKey().map(k->String.valueOf(k)).orElse("-"); }catch(Throwable t){ return "-"; } }
}