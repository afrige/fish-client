package fish.client.modules.misc;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events;
public final class CopyFps extends Module {
  public CopyFps(){ super("Copy FPS","Copies current FPS to clipboard when enabled",Category.MISC); }
  @Override protected void onEnable(){ try{ int fps=fish.client.core.FishClient.get().performance().currentFps(); mc.keyboardHandler.setClipboard(String.valueOf(fps)); fish.client.core.FishClient.get().notifications().success("FPS","Copied "+fps); } catch(Throwable ignored){} setEnabled(false,false); }
}
