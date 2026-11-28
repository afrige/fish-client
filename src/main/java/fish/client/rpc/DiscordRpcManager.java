package fish.client.rpc;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fish.client.core.FishClient;
import fish.client.modules.misc.DiscordRpcModule;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Discord Rich Presence bridge using a Node.js script.
 * Best-effort and non-blocking: if Node/Discord is unavailable, game continues normally.
 */
public final class DiscordRpcManager {
    private static final String SCRIPT_NAME = "discord-rpc.js";
    private static final String RESOURCE_PATH = "/assets/fishclient/" + SCRIPT_NAME;

    private volatile boolean enabled = true;
    private volatile boolean autoUpdate = true;
    private volatile String appId = "1575962689144881403";
    private volatile String details = "Playing Fish Client 2.4.1";
    private volatile String state = "Custom Minecraft Client";
    private volatile String largeImage = "";
    private volatile String largeText = "Fish Client 2.4.1";
    private volatile String smallImage = "";
    private volatile String smallText = "2.4.1";
    private volatile boolean showElapsed = true;

    private final ScheduledExecutorService exec = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "FishClient-DiscordRPC-JS");
        t.setDaemon(true);
        return t;
    });
    private final Object lock = new Object();
    private final AtomicLong startTimestamp = new AtomicLong(System.currentTimeMillis() / 1000L);

    private volatile Process process;
    private volatile BufferedWriter stdin;
    private volatile Thread stdoutThread;
    private volatile Thread stderrThread;
    private volatile String lastError = "";
    private volatile String status = "Disabled";
    private volatile long lastNotifyMs = 0;
    private volatile String lastConfigPayload = "";

    public void init() {
        extractScript();
        exec.scheduleWithFixedDelay(this::tickSafe, 2, 15, TimeUnit.SECONDS);
        if (enabled) ensureStarted();
        else status = "Disabled";
    }

    public void syncFrom(DiscordRpcModule m) {
        enabled = m.rpcEnabled.on();
        autoUpdate = m.autoUpdate.on();
        appId = sanitizeId(m.appId.get());
        details = m.details.get();
        state = m.state.get();
        largeImage = m.largeImage.get();
        largeText = m.largeText.get();
        smallImage = m.smallImage.get();
        smallText = m.smallText.get();
        showElapsed = m.showElapsed.on();
        if (enabled) {
            ensureStarted();
            sendConfig();
        } else {
            status = "Disabled";
            stopProcess();
        }
    }

    public void onEnabledChanged(boolean on) {
        enabled = on;
        if (on) { ensureStarted(); sendConfig(); }
        else { status = "Disabled"; stopProcess(); }
    }

    public String status() {
        return status == null || status.isBlank() ? (enabled ? "Connecting..." : "Disabled") : status;
    }

    private void tickSafe() {
        try { tick(); } catch (Throwable t) { FishClient.LOGGER.debug("Discord RPC JS tick failed", t); }
    }

    private void tick() {
        if (!enabled) { status = "Disabled"; return; }
        if (process == null || !process.isAlive()) { ensureStarted(); return; }
        sendConfig();
    }

    private void ensureStarted() {
        if (!enabled) return;
        synchronized (lock) {
            if (process != null && process.isAlive()) return;
            startProcess();
        }
    }

    private void startProcess() {
        if (!enabled) return;
        Path script = scriptPath();
        if (!Files.exists(script)) extractScript();
        if (!Files.exists(script)) {
            lastError = "RPC script missing";
            status = "Error: " + lastError;
            notifyOnce("Discord RPC: script missing");
            return;
        }
        ProcessBuilder pb = new ProcessBuilder("node", script.toAbsolutePath().toString());
        pb.directory(FishClient.get().config().dir().toFile());
        pb.redirectErrorStream(false);
        try {
            Process p = pb.start();
            process = p;
            stdin = new BufferedWriter(new OutputStreamWriter(p.getOutputStream(), StandardCharsets.UTF_8));
            lastError = "";
            status = "Connecting...";
            lastConfigPayload = "";
            stdoutThread = startReader(p.getInputStream(), false);
            stderrThread = startReader(p.getErrorStream(), true);
            sendConfig();
            FishClient.LOGGER.info("Discord RPC JS started (node, appId={})", sanitizeId(appId));
        } catch (Throwable t) {
            lastError = simplifyError(t);
            status = nodeMissing(t) ? "Error: Node.js not found" : "Error: " + lastError;
            notifyOnce(nodeMissing(t)
                    ? "Discord RPC: Node.js not found. Install Node.js for JS RPC."
                    : "Discord RPC: " + lastError);
            stopProcess();
        }
    }

    private Thread startReader(InputStream in, boolean err) {
        Thread t = new Thread(() -> {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) handleLine(line, err);
            } catch (IOException ignored) {
            } finally {
                Process p = process;
                if (p != null) {
                    try { if (!p.isAlive()) onProcessExit(p); } catch (Throwable ignored) {}
                }
            }
        }, err ? "FishClient-DiscordRPC-JS-stderr" : "FishClient-DiscordRPC-JS-stdout");
        t.setDaemon(true);
        t.start();
        return t;
    }

    private void handleLine(String line, boolean err) {
        if (line == null || line.isBlank()) return;
        if (err) {
            FishClient.LOGGER.warn("Discord RPC JS stderr: {}", compact(line));
            return;
        }
        try {
            JsonObject o = JsonParser.parseString(line).getAsJsonObject();
            String type = getString(o, "type");
            if ("status".equals(type)) {
                String s = getString(o, "status");
                String error = getString(o, "error");
                if (!error.isBlank()) lastError = error;
                switch (s) {
                    case "connected" -> { status = "Connected"; lastError = ""; }
                    case "connecting" -> status = "Connecting...";
                    case "disabled" -> status = "Disabled";
                    case "error" -> status = "Error: " + (error.isBlank() ? "RPC error" : error);
                    case "disconnected" -> status = "Connecting...";
                    default -> { if (!s.isBlank()) status = s; }
                }
                syncModuleStatus();
            } else if ("log".equals(type)) {
                String level = getString(o, "level");
                String msg = getString(o, "msg");
                if ("error".equalsIgnoreCase(level) || "warn".equalsIgnoreCase(level)) FishClient.LOGGER.warn("Discord RPC JS: {}", msg);
                else FishClient.LOGGER.debug("Discord RPC JS: {}", msg);
            }
        } catch (Throwable ignored) {
            FishClient.LOGGER.debug("Discord RPC JS: {}", compact(line));
        }
    }

    private void onProcessExit(Process p) {
        synchronized (lock) {
            if (process != p) return;
            process = null;
            stdin = null;
        }
        if (enabled) {
            int code = -1;
            try { code = p.exitValue(); } catch (Throwable ignored) {}
            status = "Error: process exited (" + code + ")";
            FishClient.LOGGER.warn("Discord RPC JS process exited with code {}", code);
            syncModuleStatus();
        }
    }

    private void sendConfig() {
        if (!enabled) return;
        Process p = process;
        BufferedWriter w = stdin;
        if (p == null || !p.isAlive() || w == null) return;
        JsonObject config = new JsonObject();
        config.addProperty("enabled", enabled);
        config.addProperty("appId", sanitizeId(appId));
        config.addProperty("details", autoUpdate ? autoDetails() : details);
        config.addProperty("state", autoUpdate ? autoState() : state);
        config.addProperty("largeImage", largeImage == null ? "" : largeImage.trim());
        config.addProperty("largeText", (largeText == null || largeText.isBlank()) ? "Fish Client" : largeText.trim());
        config.addProperty("smallImage", smallImage == null ? "" : smallImage.trim());
        config.addProperty("smallText", smallText == null ? "" : smallText.trim());
        config.addProperty("showElapsed", showElapsed);
        config.addProperty("startTimestamp", startTimestamp.get());
        JsonObject btn = new JsonObject();
        btn.addProperty("label", "Visit website");
        btn.addProperty("url", "https://fish-client-mc.pages.dev");
        com.google.gson.JsonArray buttons = new com.google.gson.JsonArray();
        buttons.add(btn);
        config.add("buttons", buttons);

        JsonObject msg = new JsonObject();
        msg.addProperty("type", "config");
        msg.add("config", config);
        String payload = msg.toString();
        if (payload.equals(lastConfigPayload)) return;
        try {
            synchronized (lock) {
                if (process != p || stdin == null) return;
                stdin.write(payload);
                stdin.write("\n");
                stdin.flush();
                lastConfigPayload = payload;
            }
        } catch (Throwable t) {
            lastError = simplifyError(t);
            status = "Error: " + lastError;
            FishClient.LOGGER.warn("Discord RPC JS send failed: {}", lastError);
            stopProcess();
        }
    }

    private String autoDetails() {
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.getCurrentServer() != null) return "Playing Multiplayer";
        if (mc.hasSingleplayerServer()) return "Playing Singleplayer";
        if (mc.level != null) return "In Game";
        return details.isBlank() ? "In Fish Client" : details;
    }

    private String autoState() {
        var mc = net.minecraft.client.Minecraft.getInstance();
        String base = state.isBlank() ? "Fish Client " + FishClient.DISPLAY_VERSION : state;
        if (mc.getCurrentServer() != null && mc.getCurrentServer().ip != null) return base + " - " + sanitizeServer(mc.getCurrentServer().ip);
        if (mc.hasSingleplayerServer()) return base + " - Singleplayer";
        return base;
    }

    private static String sanitizeServer(String ip) {
        String s = ip == null ? "" : ip.trim();
        return s.length() > 64 ? s.substring(0, 64) : s;
    }

    private void syncModuleStatus() {
        try {
            DiscordRpcModule m = FishClient.get().modules().get(DiscordRpcModule.class);
            if (m != null) m.status.set(status());
        } catch (Throwable ignored) {}
    }

    private void extractScript() {
        try {
            Path out = scriptPath();
            Files.createDirectories(out.getParent());
            try (InputStream in = DiscordRpcManager.class.getResourceAsStream(RESOURCE_PATH)) {
                if (in == null) {
                    FishClient.LOGGER.warn("Discord RPC JS resource missing: {}", RESOURCE_PATH);
                    return;
                }
                Files.copy(in, out, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Throwable t) {
            FishClient.LOGGER.warn("Failed to extract Discord RPC JS script", t);
        }
    }

    private Path scriptPath() {
        return FishClient.get().config().dir().resolve(SCRIPT_NAME);
    }

    private void notifyOnce(String msg) {
        long now = System.currentTimeMillis();
        if (now - lastNotifyMs < 60000) return;
        lastNotifyMs = now;
        try { FishClient.get().notifications().info("Discord RPC", msg); } catch (Throwable ignored) {}
    }

    private static boolean nodeMissing(Throwable t) {
        String m = t.getMessage();
        return m != null && m.toLowerCase().contains("cannot run program \"node\"");
    }

    private static String sanitizeId(String id) {
        if (id == null) return "0";
        String s = id.trim().replaceAll("[^0-9]", "");
        return s.isEmpty() ? "0" : s;
    }

    private static String compact(String s) {
        if (s == null) return "";
        String c = s.replaceAll("\\s+", " ").trim();
        return c.length() > 180 ? c.substring(0, 180) + "..." : c;
    }

    private static String simplifyError(Throwable t) {
        String m = t.getMessage();
        return m == null || m.isBlank() ? t.getClass().getSimpleName() : m;
    }

    private static String getString(JsonObject o, String k) {
        try { return o.has(k) && !o.get(k).isJsonNull() ? o.get(k).getAsString() : ""; } catch (Throwable ignored) { return ""; }
    }

    private void stopProcess() {
        Process p;
        BufferedWriter w;
        synchronized (lock) {
            p = process;
            w = stdin;
            process = null;
            stdin = null;
            lastConfigPayload = "";
        }
        if (w != null) {
            try { w.write("{\"type\":\"shutdown\"}\n"); w.flush(); } catch (Throwable ignored) {}
            try { w.close(); } catch (Throwable ignored) {}
        }
        if (p != null) {
            p.destroy();
            try { p.waitFor(1, TimeUnit.SECONDS); } catch (Throwable ignored) {}
            if (p.isAlive()) p.destroyForcibly();
        }
        Thread st = stdoutThread; stdoutThread = null;
        Thread et = stderrThread; stderrThread = null;
        if (st != null && st != Thread.currentThread()) st.interrupt();
        if (et != null && et != Thread.currentThread()) et.interrupt();
    }

    public synchronized void disconnect() { stopProcess(); }

    public void shutdown() { disconnect(); exec.shutdownNow(); }

    public JsonObject write() {
        JsonObject o = new JsonObject();
        o.addProperty("enabled", enabled);
        o.addProperty("autoUpdate", autoUpdate);
        o.addProperty("appId", appId);
        o.addProperty("details", details);
        o.addProperty("state", state);
        o.addProperty("largeImage", largeImage);
        o.addProperty("largeText", largeText);
        o.addProperty("smallImage", smallImage);
        o.addProperty("smallText", smallText);
        o.addProperty("showElapsed", showElapsed);
        return o;
    }

    public void read(JsonObject o) {
        if (o == null) return;
        if (o.has("enabled")) enabled = o.get("enabled").getAsBoolean();
        if (o.has("autoUpdate")) autoUpdate = o.get("autoUpdate").getAsBoolean();
        if (o.has("appId")) appId = o.get("appId").getAsString();
        if (o.has("details")) details = o.get("details").getAsString();
        if (o.has("state")) state = o.get("state").getAsString();
        if (o.has("largeImage")) largeImage = o.get("largeImage").getAsString();
        if (o.has("largeText")) largeText = o.get("largeText").getAsString();
        if (o.has("smallImage")) smallImage = o.get("smallImage").getAsString();
        if (o.has("smallText")) smallText = o.get("smallText").getAsString();
        if (o.has("showElapsed")) showElapsed = o.get("showElapsed").getAsBoolean();
    }
}
