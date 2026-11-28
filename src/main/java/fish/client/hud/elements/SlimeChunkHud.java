package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class SlimeChunkHud extends TextHud {
  public SlimeChunkHud(){ super("Slime Chunk","Slime chunk estimate (singleplayer)",false,HudAnchor.TOP_RIGHT,4,338);} 
  @Override protected String label(){return "Slime";} 
  @Override protected String value(){ try{ if(mc.player==null||!mc.hasSingleplayerServer()||mc.getSingleplayerServer()==null) return "-"; long seed=mc.getSingleplayerServer().getWorldData().worldGenOptions().seed(); int cx=mc.player.blockPosition().getX()>>4; int cz=mc.player.blockPosition().getZ()>>4; boolean slime = net.minecraft.world.level.levelgen.WorldgenRandom.seedSlimeChunk(cx,cz,seed,987234911L).nextInt(10)==0; return slime?"Yes":"No"; }catch(Throwable t){ return "-"; } }
}