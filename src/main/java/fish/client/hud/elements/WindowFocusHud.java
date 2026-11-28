package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class WindowFocusHud extends TextHud { public WindowFocusHud(){ super("Window Focus","Window focused state",false,HudAnchor.TOP_LEFT,4,154);} @Override protected String label(){return "Focus";} @Override protected String value(){ return mc.isWindowActive()?"Yes":"No"; } }