package fish.client.modules.misc;
import fish.client.core.Category; import fish.client.core.Module;
public final class CopyCoords extends Module {
	public CopyCoords(){super("Copy Coords","Copies current coordinates to clipboard when enabled",Category.MISC);}
	@Override protected void onEnable(){ if(mc.player!=null){ String s = Math.round(mc.player.getX())+" "+Math.round(mc.player.getY())+" "+Math.round(mc.player.getZ()); mc.keyboardHandler.setClipboard(s); fish.client.core.FishClient.get().notifications().success("Copy Coords", s); } setEnabled(false,false); }
}