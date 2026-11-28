package fish.client.core;

import fish.client.config.ConfigManager;
import fish.client.config.ProfileManager;
import fish.client.event.EventManager;
import fish.client.event.Events;
import fish.client.gui.theme.ThemeManager;
import fish.client.hud.HudManager;
import fish.client.notifications.NotificationManager;
import fish.client.performance.ModCompat;
import fish.client.performance.OptimizationManager;
import fish.client.performance.PerformanceMonitor;
import fish.client.rpc.DiscordRpcManager;
import com.google.gson.JsonObject;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FishClient implements ClientModInitializer {
	public static final String MOD_ID = "fishclient";
	public static final String NAME = "Fish Client";
	public static final String SLOGAN = "SWIM FASTER. PLAY BETTER.";
	public static final String DISPLAY_VERSION = "2.4.1";
	public static final Logger LOGGER = LoggerFactory.getLogger(NAME);
	public static String VERSION = "dev";

	private static FishClient instance;

	private final EventManager events = new EventManager();
	private final ModuleManager modules = new ModuleManager();
	private final KeybindManager keybinds = new KeybindManager();
	private final NotificationManager notifications = new NotificationManager();
	private final ThemeManager theme = new ThemeManager();
	private final PerformanceMonitor performance = new PerformanceMonitor();
	private final ModCompat compat = new ModCompat();
	private HudManager hud;
	private OptimizationManager optimizations;
	private DiscordRpcManager discordRpc;
	private ConfigManager config;
	private ProfileManager profiles;

	public static FishClient get() {
		return instance;
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitializeClient() {
		instance = this;
		long start = System.nanoTime();
		VERSION = FabricLoader.getInstance().getModContainer(MOD_ID)
				.map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("dev");
		compat.detect();
		config = new ConfigManager(FabricLoader.getInstance().getConfigDir().resolve(MOD_ID));
		profiles = new ProfileManager(config);
		hud = new HudManager(modules);
		optimizations = new OptimizationManager();
	discordRpc = new DiscordRpcManager();

		ModuleRegistry.registerAll(modules);
		modules.applyDefaults();
		registerConfigSections();
		config.loadAll();
		keybinds.init();
		syncDiscordRpc();
		discordRpc.init();
		registerFabricEvents();
		LOGGER.info("{} {} initialized {} modules in {} ms", NAME, VERSION, modules.all().size(), (System.nanoTime() - start) / 1_000_000);
	}

	private void registerConfigSections() {
		config.register("config", () -> {
			JsonObject o = new JsonObject();
			o.addProperty("client", NAME);
			o.addProperty("version", VERSION);
			o.addProperty("activeProfile", profiles.active());
			return o;
		}, o -> {
			if (o.has("activeProfile") && o.get("activeProfile").isJsonPrimitive()) {
				profiles.setActiveName(o.get("activeProfile").getAsString());
			}
		});
		config.register("modules", () -> modules.write("modules"), o -> modules.read(o, "modules"));
		config.register("hud", () -> modules.write("hud"), o -> modules.read(o, "hud"));
		config.register("keybinds", modules::writeKeybinds, modules::readKeybinds);
		config.register("themes", () -> modules.write("themes"), o -> modules.read(o, "themes"));
		config.register("performance", () -> {
			JsonObject o = modules.write("performance");
			o.add("fishBoost", optimizations.write());
			return o;
		}, o -> {
			modules.read(o, "performance");
			if (o.has("fishBoost") && o.get("fishBoost").isJsonObject()) {
				optimizations.read(o.getAsJsonObject("fishBoost"));
			}
		});
	}

	private void registerFabricEvents() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			keybinds.tick(client);
			fish.client.utils.TargetTracker.tick(client);
			events.post(Events.Tick.INSTANCE);
			performance.tick();
			config.tick();
		});
		HudElementRegistry.addLast(id("hud"), (graphics, delta) -> hud.render(graphics, delta));
		WorldRenderEvents.AFTER_ENTITIES.register(context -> {
			if (events.hasListeners(Events.WorldRender.class)) {
				Events.WorldRender e = Events.WorldRender.INSTANCE;
				e.context = context;
				e.partialTick = net.minecraft.client.Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
				events.post(e);
				e.context = null;
			}
			try {
				fish.client.cosmetic.CosmeticRenderer.render(context, net.minecraft.client.Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false));
			} catch (Throwable t) { /* cosmetic rendering must never crash */ }
		});
		WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, state) -> {
			if (!events.hasListeners(Events.BlockOutline.class)) {
				return true;
			}
			Events.BlockOutline e = Events.BlockOutline.INSTANCE;
			e.context = context;
			e.state = state;
			e.cancelVanilla = false;
			events.post(e);
			e.context = null;
			return !e.cancelVanilla;
		});
		net.fabricmc.fabric.api.event.player.AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			if (level.isClientSide()) {
				fish.client.utils.TargetTracker.onAttack(entity);
				fish.client.modules.combat.ComboCounter.onHit();
				try { fish.client.hud.elements.ComboHud.onAttack(); } catch (Throwable ignored) {}
				var mc = net.minecraft.client.Minecraft.getInstance(); try { if (mc.player != null) fish.client.hud.elements.ReachHud.record(mc.player.distanceTo(entity)); } catch (Throwable ignored) {}
				fish.client.modules.combat.HitSound hs = modules.get(fish.client.modules.combat.HitSound.class);
				if (hs != null && hs.isEnabled() && hs.onHit.on()) mc.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.NOTE_BLOCK_HAT, 1.4f));
			}
			return net.minecraft.world.InteractionResult.PASS;
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
			fish.client.utils.TargetTracker.clear();
			modules.onWorldLeave();
		}));
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
			if (discordRpc != null) discordRpc.shutdown();
			config.shutdown();
		});
	}

	/** Restores every module, keybind, HUD position and theme value to defaults. */
	public void resetAll() {
		for (Module m : modules.all()) {
			m.resetSettings();
			m.getKeybind().reset();
			m.setEnabled(m.isEnabledByDefault() || m.isSettingsOnly(), false);
		}
		hud.resetPositions();
		config.saveAll();
		notifications.success("Fish Client", "Restored defaults");
	}

	public EventManager events() {
		return events;
	}

	public ModuleManager modules() {
		return modules;
	}

	public KeybindManager keybinds() {
		return keybinds;
	}

	public NotificationManager notifications() {
		return notifications;
	}

	public ThemeManager theme() {
		return theme;
	}

	public HudManager hud() {
		return hud;
	}

	public PerformanceMonitor performance() {
		return performance;
	}

	public OptimizationManager optimizations() {
		return optimizations;
	}

	public DiscordRpcManager discordRpc() {
		return discordRpc;
	}

	public ModCompat compat() {
		return compat;
	}

	public ConfigManager config() {
		return config;
	}

	public ProfileManager profiles() {
		return profiles;
	}

	private void syncDiscordRpc() {
		fish.client.modules.misc.DiscordRpcModule m = modules.get(fish.client.modules.misc.DiscordRpcModule.class);
		if (m != null && discordRpc != null) discordRpc.syncFrom(m);
	}
}







