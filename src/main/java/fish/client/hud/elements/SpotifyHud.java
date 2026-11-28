package fish.client.hud.elements;

import fish.client.gui.render.RenderUtil;
import fish.client.hud.HudAnchor;
import fish.client.hud.HudModule;
import fish.client.settings.BooleanSetting;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.client.gui.GuiGraphics;

public final class SpotifyHud extends HudModule {
	private static final ScheduledExecutorService EXEC = Executors.newSingleThreadScheduledExecutor(r -> {
		Thread t = new Thread(r, "FishClient-Spotify"); t.setDaemon(true); return t;
	});
	private static final AtomicReference<String> TRACK = new AtomicReference<>("");
	private static final AtomicReference<String> ARTIST = new AtomicReference<>("");
	private static final AtomicReference<String> STATUS = new AtomicReference<>("No Spotify");
	private static volatile long lastPoll;

	public final BooleanSetting showArtist = add(new BooleanSetting("Show Artist", "Show artist name", true));

	public SpotifyHud() {
		super("Spotify", "Shows current Spotify track (Windows Spotify desktop)", false, HudAnchor.BOTTOM_LEFT, 4, 120);
	}

	private String[] lines() {
		poll();
		String track = TRACK.get();
		String artist = ARTIST.get();
		String status = STATUS.get();
		if (track == null || track.isBlank()) return new String[] {"Spotify: " + (status == null || status.isBlank() ? "Not playing" : status)};
		if (showArtist.on() && artist != null && !artist.isBlank()) return new String[] {"♪ " + track, artist};
		return new String[] {"♪ " + track};
	}

	@Override public int width() { int w = 0; for (String l : lines()) w = Math.max(w, RenderUtil.width(l)); return w + 8; }
	@Override public int height() { return Math.max(14, lines().length * 10 + 4); }

	@Override
	public void draw(GuiGraphics g, float partialTick, boolean editor) {
		String[] ls = lines();
		panel(g, width(), height());
		for (int i = 0; i < ls.length; i++) {
			int y = 3 + i * 10;
			String line = ls[i];
			if (i == 0 && line.startsWith("Spotify:")) {
				text(g, "Spotify:", 4, y, accent());
				text(g, line.substring("Spotify:".length()), 4 + RenderUtil.width("Spotify:"), y, textColor.argb());
			} else {
				text(g, line, 4, y, i == 0 ? accent() : textColor.argb());
			}
		}
	}

	private static void poll() {
		long now = System.currentTimeMillis();
		if (now - lastPoll < 3000) return;
		lastPoll = now;
		EXEC.execute(SpotifyHud::readWindowsSpotify);
	}

	private static void readWindowsSpotify() {
		try {
			// Windows-only, reads Spotify window title via PowerShell. No credentials, no injection.
			String cmd = "$p = Get-Process Spotify -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowTitle } | Select-Object -First 1 -ExpandProperty MainWindowTitle; if ($p) { Write-Output $p }";
			ProcessBuilder pb = new ProcessBuilder("powershell.exe", "-NoProfile", "-Command", cmd);
			pb.redirectErrorStream(true);
			Process p = pb.start();
			String out;
			try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
				StringBuilder sb = new StringBuilder();
				String line; while ((line = br.readLine()) != null) { if (sb.length() > 0) sb.append('\n'); sb.append(line.trim()); }
				out = sb.toString().trim();
			}
			p.waitFor(2, TimeUnit.SECONDS);
			p.destroyForcibly();
			if (out.isEmpty() || out.equalsIgnoreCase("Spotify") || out.equalsIgnoreCase("Spotify Premium") || out.equalsIgnoreCase("Spotify Free")) {
				TRACK.set(""); ARTIST.set(""); STATUS.set("Paused / Not playing"); return;
			}
			// Common format: "Artist - Title"
			int sep = out.indexOf(" - ");
			if (sep > 0 && sep < out.length() - 3) {
				ARTIST.set(out.substring(0, sep).trim());
				TRACK.set(out.substring(sep + 3).trim());
			} else {
				ARTIST.set("");
				TRACK.set(out);
			}
			STATUS.set("Playing");
		} catch (Throwable t) {
			STATUS.set("Unavailable");
		}
	}
}
