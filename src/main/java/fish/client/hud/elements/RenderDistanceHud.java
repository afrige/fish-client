package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class RenderDistanceHud extends TextHud { public RenderDistanceHud(){ super("Render Dist","Render distance",false,HudAnchor.TOP_LEFT,4,202);} @Override protected String label(){return "RD";} @Override protected String value(){ return mc.options.renderDistance().get()+" chunks"; } }