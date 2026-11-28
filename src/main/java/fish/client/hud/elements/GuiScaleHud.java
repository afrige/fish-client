package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class GuiScaleHud extends TextHud { public GuiScaleHud(){ super("GUI Scale","Current GUI scale",false,HudAnchor.TOP_LEFT,4,170);} @Override protected String label(){return "Scale";} @Override protected String value(){ return String.valueOf(mc.options.guiScale().get()); } }