package fish.client.hud.elements;

import fish.client.core.FishClient;
import fish.client.hud.HudAnchor;
import fish.client.performance.PerformanceMonitor;
import fish.client.hud.HudModule;
import fish.client.settings.BooleanSetting;
import fish.client.settings.ModeSetting;
import fish.client.utils.CpsTracker;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Small text HUD elements. Each is a separate module with its own settings. */
public final class SimpleHuds {
	private SimpleHuds() {
	}

	public static final class Ping extends TextHud {
		public Ping() {
			super("Ping", "Your latency to the server as reported by the server", true, HudAnchor.TOP_LEFT, 4, 42);
		}

		@Override
		protected String label() {
			return "Ping";
		}

		@Override
		protected String value() {
			if (mc.player == null || mc.getConnection() == null) {
				return "-";
			}
			if (mc.isLocalServer()) {
				return "Singleplayer";
			}
			PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
			return info == null ? "-" : info.getLatency() + " ms";
		}
	}

	public static final class Coordinates extends HudModule2 {
		public final BooleanSetting otherDimension = add(new BooleanSetting("Nether/Overworld", "Show converted coordinates for the other dimension", true));
		public final ModeSetting precision = add(new ModeSetting("Precision", "Decimal places", "Block", "Block", "1 decimal"));

		public Coordinates() {
			super("Coordinates", "Your current position", true, HudAnchor.TOP_RIGHT, 4, 4);
		}

		@Override
		protected String[] lines() {
			if (mc.player == null) {
				return new String[] {"XYZ 0 64 0"};
			}
			Vec3 p = mc.player.position();
			String main = "XYZ " + fmt(p.x) + " " + fmt(p.y) + " " + fmt(p.z);
			if (!otherDimension.on() || mc.level == null) {
				return new String[] {main};
			}
			boolean nether = mc.level.dimension() == net.minecraft.world.level.Level.NETHER;
			boolean over = mc.level.dimension() == net.minecraft.world.level.Level.OVERWORLD;
			if (!nether && !over) {
				return new String[] {main};
			}
			double f = nether ? 8 : 0.125;
			return new String[] {main, (nether ? "Overworld " : "Nether ") + fmt(p.x * f) + " " + fmt(p.z * f)};
		}

		private String fmt(double v) {
			return precision.is("Block") ? String.valueOf(Mth.floor(v)) : String.format(Locale.ROOT, "%.1f", v);
		}
	}

	public static final class Direction extends TextHud {
		public Direction() {
			super("Direction", "Facing direction and yaw", true, HudAnchor.TOP_RIGHT, 4, 34);
		}

		@Override
		protected String label() {
			return "Facing";
		}

		@Override
		protected String value() {
			if (mc.player == null) {
				return "North (-Z) 180.0";
			}
			net.minecraft.core.Direction d = mc.player.getDirection();
			String axis = switch (d) {
				case NORTH -> "-Z";
				case SOUTH -> "+Z";
				case EAST -> "+X";
				default -> "-X";
			};
			String n = d.getName();
			return Character.toUpperCase(n.charAt(0)) + n.substring(1) + " (" + axis + ") "
					+ String.format(Locale.ROOT, "%.1f", Mth.wrapDegrees(mc.player.getYRot()));
		}
	}

	public static final class Memory extends TextHud {
		public Memory() {
			super("Memory", "JVM heap usage", false, HudAnchor.TOP_LEFT, 4, 58);
		}

		@Override
		protected String label() {
			return "RAM";
		}

		@Override
		protected String value() {
			PerformanceMonitor p = FishClient.get().performance();
			return (p.usedMemory() * 100 / Math.max(1, p.maxMemory())) + "% " + (p.usedMemory() >> 20) + "/" + (p.maxMemory() >> 20) + " MB";
		}
	}

	public static final class Biome extends TextHud {
		public Biome() {
			super("Biome", "Biome at your position", false, HudAnchor.TOP_RIGHT, 4, 50);
		}

		@Override
		protected String label() {
			return "Biome";
		}

		@Override
		protected String value() {
			if (mc.player == null || mc.level == null) {
				return "Plains";
			}
			return mc.level.getBiome(BlockPos.containing(mc.player.position())).unwrapKey()
					.map(k -> pretty(k.identifier().getPath())).orElse("Unknown");
		}

		private static String pretty(String s) {
			StringBuilder b = new StringBuilder();
			for (String part : s.split("_")) {
				if (!part.isEmpty()) {
					b.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1)).append(' ');
				}
			}
			return b.toString().trim();
		}
	}

	public static final class Clock extends TextHud {
		public final ModeSetting source = add(new ModeSetting("Source", "Real time or in-game time", "Real", "Real", "In-game"));
		public final BooleanSetting twentyFour = add(new BooleanSetting("24 Hour", "Use 24-hour format", true));

		public Clock() {
			super("Clock", "Real-world or in-game time", false, HudAnchor.TOP_RIGHT, 4, 66);
		}

		@Override
		protected String label() {
			return "Time";
		}

		@Override
		protected String value() {
			DateTimeFormatter f = DateTimeFormatter.ofPattern(twentyFour.on() ? "HH:mm" : "h:mm a", Locale.ROOT);
			if (source.is("In-game") && mc.level != null) {
				long t = (mc.level.getDayTime() + 6000) % 24000;
				return LocalTime.of((int) (t / 1000), (int) (t % 1000 * 60 / 1000)).format(f);
			}
			return LocalTime.now().format(f);
		}
	}

	public static final class Speed extends TextHud {
		public final ModeSetting unit = add(new ModeSetting("Unit", "Speed unit", "m/s", "m/s", "km/h"));
		private double speed;

		public Speed() {
			super("Speed", "Horizontal movement speed", false, HudAnchor.TOP_RIGHT, 4, 82);
		}

		@Override
		protected String label() {
			return "Speed";
		}

		@Override
		protected String value() {
			if (mc.player != null) {
				Vec3 d = mc.player.position().subtract(mc.player.xo, mc.player.yo, mc.player.zo);
				speed = Math.sqrt(d.x * d.x + d.z * d.z) * 20;
			}
			double v = unit.is("km/h") ? speed * 3.6 : speed;
			return String.format(Locale.ROOT, "%.2f %s", v, unit.get());
		}
	}

	public static final class Cps extends TextHud {
		public final BooleanSetting showRight = add(new BooleanSetting("Right Click", "Also show right-click CPS", true));

		public Cps() {
			super("CPS", "Measured clicks per second", true, HudAnchor.BOTTOM_RIGHT, 4, 84);
		}

		@Override
		protected String label() {
			return "CPS";
		}

		@Override
		protected String value() {
			long now = System.currentTimeMillis();
			return showRight.on() ? CpsTracker.LEFT.cps(now) + " | " + CpsTracker.RIGHT.cps(now) : String.valueOf(CpsTracker.LEFT.cps(now));
		}
	}
}
