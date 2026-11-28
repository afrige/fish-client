package fish.client.modules.misc;

import fish.client.core.Category;
import fish.client.core.FishClient;
import fish.client.core.Module;
import fish.client.core.ModuleManager;
import fish.client.settings.BooleanSetting;
import fish.client.settings.Setting;
import fish.client.settings.TextSetting;
import com.google.gson.JsonObject;
import java.util.List;

/** Automatic Discord Rich Presence settings exposed in ClickGUI. */
public final class DiscordRpcModule extends Module implements ModuleManager.Persistable {
    public final BooleanSetting rpcEnabled = add(new BooleanSetting("Enabled", "Show Fish Client status in Discord automatically", true));
    public final BooleanSetting autoUpdate = add(new BooleanSetting("Auto Update", "Automatically update presence from current game state", true));
    public final TextSetting appId = add(new TextSetting("Application ID", "Discord application ID used by Fish Client RPC", "1575962689144881403", 32));
    public final TextSetting details = add(new TextSetting("Details", "First line in Discord presence", "Playing Fish Client 2.4.1", 128));
    public final TextSetting state = add(new TextSetting("State", "Second line in Discord presence", "Custom Minecraft Client", 128));
    public final TextSetting largeImage = add(new TextSetting("Large Image", "Large image asset key (optional, from Discord app)", "", 64));
    public final TextSetting largeText = add(new TextSetting("Large Image Text", "Large image hover text", "Fish Client 2.4.1", 128));
    public final TextSetting smallImage = add(new TextSetting("Small Image", "Small image asset key (optional)", "", 64));
    public final TextSetting smallText = add(new TextSetting("Small Image Text", "Small image hover text", "2.4.1", 128));
    public final BooleanSetting showElapsed = add(new BooleanSetting("Show Elapsed Time", "Show session elapsed time", true));
    public final TextSetting status = add(new TextSetting("Status", "Discord RPC connection status (read-only info)", "Connecting...", 128));

    public DiscordRpcModule() {
        super("Discord RPC", "Discord Application ID and Rich Presence for Fish Client 2.4.1", Category.MISC, true);
        Runnable sync = () -> {
            if (FishClient.get() != null && FishClient.get().discordRpc() != null) { FishClient.get().discordRpc().syncFrom(this); status.set(FishClient.get().discordRpc().status()); }
        };
        for (Setting<?> s : getSettings()) s.onChange(sync);
        rpcEnabled.onChange(() -> {
            sync.run();
        if (status != null) status.set(FishClient.get() != null && FishClient.get().discordRpc() != null ? FishClient.get().discordRpc().status() : "Unknown");
            if (FishClient.get() != null && FishClient.get().discordRpc() != null) FishClient.get().discordRpc().onEnabledChanged(rpcEnabled.on());
        });
        sync.run();
        if (status != null) status.set(FishClient.get() != null && FishClient.get().discordRpc() != null ? FishClient.get().discordRpc().status() : "Unknown");
    }

    @Override
    public String configFile() {
        return "modules";
    }

    @Override
    public void writeExtra(JsonObject o) {
    }

    @Override
    public void readExtra(JsonObject o) {
        if (FishClient.get() != null && FishClient.get().discordRpc() != null) { FishClient.get().discordRpc().syncFrom(this); status.set(FishClient.get().discordRpc().status()); }
    }
}
