package fish.client.cosmetic;

import fish.client.utils.ColorUtil;
import fish.client.utils.WorldRenderUtil;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Client-side 3D cosmetic renders. Visual only, no gameplay/network impact. */
public final class CosmeticRenderer {
	private CosmeticRenderer() {}

	public static void render(WorldRenderContext ctx, float pt) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null) return;
		CosmeticManager cm = CosmeticManager.get();
		if (cm == null) return;
		for (Player p : mc.level.players()) {
			if (!cm.shouldRenderFor(p)) continue;
			Vec3 pos = WorldRenderUtil.lerpPos(p, pt);
			float yaw = Mth.lerp(pt, p.yBodyRotO, p.yBodyRot);
			if (cm.hat() != HatStyle.NONE) renderHat(ctx, pos, yaw, p.getBbHeight(), cm.hat(), cm.hatColor(), cm.accentColor());
			if (cm.pet() != PetStyle.NONE && p == mc.player) renderPet(ctx, pos, yaw, cm.pet(), cm.petColor(), cm.accentColor(), pt);
		}
	}

	private static void renderHat(WorldRenderContext ctx, Vec3 base, float yaw, float height, HatStyle style, int color, int accent) {
		Vec3 top = base.add(0, height + 0.10, 0);
		double r = 0.34;
		switch (style) {
			case CHINESE_CONE -> {
				Vec3 tip = top.add(0, 0.46, 0);
				// layered brim/body rings for volume
				for (int i = 0; i < 5; i++) {
					double t = i / 4.0;
					double rr = Mth.lerp(t, r, 0.06);
					double yy = Mth.lerp(t, 0.01, 0.40);
					int c = i == 0 ? accent : ColorUtil.lerp(color, accent, (float)(t * 0.25f));
					WorldRenderUtil.circle(ctx, top.add(0, yy, 0), rr, 36, c, i == 0 ? 2.8f : 2.0f);
				}
				// spokes
				for (int i = 0; i < 12; i++) {
					double a = Math.toRadians(yaw + i * 30.0);
					Vec3 rim = top.add(Math.cos(a) * r, 0.01, Math.sin(a) * r);
					WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), rim, tip, ColorUtil.withAlpha(color, 220), 1.8f);
					if (i % 3 == 0) {
						Vec3 mid = top.add(Math.cos(a) * r * 0.55, 0.20, Math.sin(a) * r * 0.55);
						WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), rim, mid, accent, 2.2f);
					}
				}
				WorldRenderUtil.circle(ctx, tip, 0.025, 12, accent, 2.4f);
				WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), tip, tip.add(0, 0.06, 0), accent, 2.4f);
			}
			case CROWN -> {
				double y0 = 0.01, y1 = 0.24;
				// band
				for (int i = 0; i < 4; i++) {
					double yy = Mth.lerp(i / 3.0, y0, y1);
					WorldRenderUtil.circle(ctx, top.add(0, yy, 0), r * 0.78, 40, i == 0 || i == 3 ? accent : color, i == 0 || i == 3 ? 2.6f : 1.8f);
				}
				// points + jewels
				for (int i = 0; i < 6; i++) {
					double a = Math.toRadians(yaw + i * 60.0);
					Vec3 b1 = top.add(Math.cos(a) * r * 0.78, y0, Math.sin(a) * r * 0.78);
					Vec3 b2 = top.add(Math.cos(a) * r * 0.78, y1, Math.sin(a) * r * 0.78);
					Vec3 tip = top.add(Math.cos(a) * r * 0.78, y1 + (i % 2 == 0 ? 0.14 : 0.09), Math.sin(a) * r * 0.78);
					WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), b1, tip, color, 2.2f);
					WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), b2, tip, accent, 2.0f);
					WorldRenderUtil.circle(ctx, tip.add(0, 0.015, 0), 0.03, 10, i % 2 == 0 ? 0xFFFF5FA2 : 0xFF55D6FF, 2.2f);
				}
				// inner lattice
				for (int i = 0; i < 12; i++) {
					double a = Math.toRadians(yaw + i * 30.0);
					Vec3 p1 = top.add(Math.cos(a) * r * 0.78, y0, Math.sin(a) * r * 0.78);
					Vec3 p2 = top.add(Math.cos(a + Math.toRadians(15)) * r * 0.78, y1, Math.sin(a + Math.toRadians(15)) * r * 0.78);
					WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), p1, p2, ColorUtil.withAlpha(color, 120), 1.2f);
				}
			}
			case HALO -> {
				Vec3 c = top.add(0, 0.38, 0);
				for (int i = 0; i < 3; i++) {
					double rr = r * (0.74 - i * 0.07);
					int col = i == 0 ? accent : ColorUtil.withAlpha(color, 180 - i * 40);
					WorldRenderUtil.circle(ctx, c.add(0, i * 0.008, 0), rr, 48, col, 2.2f - i * 0.4f);
				}
				// glow spokes
				for (int i = 0; i < 8; i++) {
					double a = Math.toRadians(i * 45.0);
					Vec3 p1 = c.add(Math.cos(a) * r * 0.52, 0, Math.sin(a) * r * 0.52);
					Vec3 p2 = c.add(Math.cos(a) * r * 0.74, 0, Math.sin(a) * r * 0.74);
					WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), p1, p2, ColorUtil.withAlpha(accent, 90), 1.0f);
				}
			}
			case TOP_HAT -> {
				double brimY = 0.02, topY = 0.34;
				for (int i = 0; i < 3; i++) WorldRenderUtil.circle(ctx, top.add(0, brimY + i * 0.01, 0), r * (0.98 - i * 0.03), 40, i == 1 ? accent : color, 2.2f);
				for (int i = 0; i < 4; i++) {
					double yy = Mth.lerp(i / 3.0, brimY, topY);
					WorldRenderUtil.circle(ctx, top.add(0, yy, 0), r * 0.58, 36, i == 3 ? accent : color, i == 3 ? 2.4f : 1.8f);
				}
				WorldRenderUtil.circle(ctx, top.add(0, 0.10, 0), r * 0.60, 36, accent, 2.8f);
				for (int i = 0; i < 12; i++) {
					double a = Math.toRadians(yaw + i * 30.0);
					Vec3 b = top.add(Math.cos(a) * r * 0.58, brimY, Math.sin(a) * r * 0.58);
					Vec3 t = top.add(Math.cos(a) * r * 0.58, topY, Math.sin(a) * r * 0.58);
					WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), b, t, ColorUtil.withAlpha(color, 170), 1.4f);
				}
			}
			case HORNS -> {
				for (int side : new int[]{-1, 1}) {
					double baseA = Math.toRadians(yaw + side * 28);
					Vec3 hb = top.add(Math.cos(baseA) * 0.22, 0.02, Math.sin(baseA) * 0.22);
					Vec3 hm = top.add(Math.cos(baseA) * 0.30, 0.22, Math.sin(baseA) * 0.30);
					Vec3 ht = top.add(Math.cos(baseA) * 0.18, 0.40, Math.sin(baseA) * 0.18);
					WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), hb, hm, color, 2.8f);
					WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), hm, ht, accent, 2.6f);
					WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), hb, hb.add(side * 0.04, 0.08, 0), ColorUtil.withAlpha(color, 160), 1.6f);
					WorldRenderUtil.circle(ctx, ht, 0.02, 8, accent, 2.0f);
				}
			}
			case CAP -> {
				double brimY = 0.04;
				WorldRenderUtil.circle(ctx, top.add(0, brimY, 0), r * 0.72, 32, color, 2.4f);
				WorldRenderUtil.circle(ctx, top.add(0, brimY + 0.12, 0), r * 0.60, 28, color, 2.0f);
				for (int i = 0; i < 10; i++) {
					double a = Math.toRadians(yaw + i * 36.0);
					Vec3 b = top.add(Math.cos(a) * r * 0.60, brimY, Math.sin(a) * r * 0.60);
					Vec3 t = top.add(Math.cos(a) * r * 0.60, brimY + 0.12, Math.sin(a) * r * 0.60);
					WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), b, t, ColorUtil.withAlpha(color, 180), 1.4f);
				}
				// front brim
				for (int i = -3; i <= 3; i++) {
					double a = Math.toRadians(yaw + i * 12.0);
					Vec3 b = top.add(Math.cos(a) * r * 0.72, brimY, Math.sin(a) * r * 0.72);
					Vec3 f = top.add(Math.cos(a) * r * 1.05, brimY - 0.01, Math.sin(a) * r * 1.05);
					WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), b, f, accent, 2.2f);
				}
				WorldRenderUtil.circle(ctx, top.add(0, brimY + 0.13, 0), 0.04, 10, accent, 2.0f);
			}
			case ANTENNA -> {
				WorldRenderUtil.circle(ctx, top.add(0, 0.02, 0), r * 0.45, 20, ColorUtil.withAlpha(color, 120), 1.4f);
				Vec3 stemBase = top.add(0, 0.02, 0);
				Vec3 stemTip = top.add(0, 0.52, 0);
				WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), stemBase, stemTip, color, 2.0f);
				double pulse = 0.04 + (Math.sin(System.currentTimeMillis() / 180.0) * 0.5 + 0.5) * 0.03;
				WorldRenderUtil.circle(ctx, stemTip, pulse, 12, accent, 2.8f);
				WorldRenderUtil.circle(ctx, stemTip, pulse * 0.55, 10, 0xFFFFFFFF, 1.8f);
			}
			default -> {}
		}
	}

	private static void renderPet(WorldRenderContext ctx, Vec3 base, float yaw, PetStyle style, int color, int accent, float pt) {
		double time = (System.currentTimeMillis() % 100000L) / 1000.0;
		double bob = Math.sin(time * 2.4) * 0.07;
		double orbit = Math.toRadians(yaw + 145 + Math.sin(time * 0.8) * 18);
		Vec3 p = base.add(Math.cos(orbit) * 0.95, 0.9 + bob, Math.sin(orbit) * 0.95);
		switch (style) {
			case CRYPTO_ORB -> {
				// core sphere (latitudinal rings + meridians)
				for (int i = 0; i < 5; i++) {
					double yy = Mth.lerp(i / 4.0, -0.16, 0.16);
					double rr = Math.cos((i / 4.0 - 0.5) * Math.PI) * 0.18;
					WorldRenderUtil.circle(ctx, p.add(0, yy, 0), rr, 28, i == 2 ? accent : ColorUtil.withAlpha(color, 210), 1.8f);
				}
				for (int i = 0; i < 6; i++) {
					double a = Math.toRadians(i * 30.0 + time * 25);
					drawMeridian(ctx, p, 0.18, a, ColorUtil.withAlpha(accent, 160), 1.2f);
				}
				// orbit rings
				WorldRenderUtil.circle(ctx, p, 0.24, 36, ColorUtil.withAlpha(accent, 180), 1.8f);
				for (int i = 0; i < 3; i++) {
					double a = time * 2.2 + i * Math.PI * 2 / 3;
					Vec3 s = p.add(Math.cos(a) * 0.24, Math.sin(a * 1.3) * 0.08, Math.sin(a) * 0.24);
					WorldRenderUtil.circle(ctx, s, 0.025, 10, 0xFFFFFFFF, 1.8f);
				}
			}
			case CUBE_PET -> {
				drawWireBox(ctx, p, 0.2, color, accent);
				drawWireBox(ctx, p, 0.12, accent, ColorUtil.withAlpha(color, 180));
				// inner cross
				WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), p.add(-0.2, 0, 0), p.add(0.2, 0, 0), ColorUtil.withAlpha(accent, 120), 1.0f);
				WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), p.add(0, -0.2, 0), p.add(0, 0.2, 0), ColorUtil.withAlpha(accent, 120), 1.0f);
				WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), p.add(0, 0, -0.2), p.add(0, 0, 0.2), ColorUtil.withAlpha(accent, 120), 1.0f);
			}
			case MINI_GHOST -> {
				for (int i = 0; i < 6; i++) {
					double t = i / 5.0;
					double yy = Mth.lerp(t, 0.14, -0.16);
					double rr = Mth.lerp(t, 0.10, 0.17) * (1.0 - Math.max(0, t - 0.7) * 0.8);
					int c = i < 2 ? accent : ColorUtil.withAlpha(color, 220 - i * 15);
					WorldRenderUtil.circle(ctx, p.add(0, yy, 0), rr, 24, c, 1.8f);
				}
				for (int i = 0; i < 5; i++) {
					double a = Math.toRadians(yaw + i * 72.0);
					Vec3 topW = p.add(Math.cos(a) * 0.12, -0.12, Math.sin(a) * 0.12);
					Vec3 botW = p.add(Math.cos(a) * 0.07, -0.26 - (i % 2) * 0.03, Math.sin(a) * 0.07);
					WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), topW, botW, ColorUtil.withAlpha(color, 180), 1.6f);
				}
				Vec3 face = p.add(-Math.sin(Math.toRadians(yaw)) * 0.14, 0.05, Math.cos(Math.toRadians(yaw)) * 0.14);
				Vec3 right = new Vec3(Math.cos(Math.toRadians(yaw)), 0, Math.sin(Math.toRadians(yaw))).scale(0.045);
				WorldRenderUtil.circle(ctx, face.subtract(right), 0.02, 8, 0xFF101010, 2.0f);
				WorldRenderUtil.circle(ctx, face.add(right), 0.02, 8, 0xFF101010, 2.0f);
			}
			case CRYSTAL -> {
				Vec3 topC = p.add(0, 0.22, 0); Vec3 botC = p.add(0, -0.22, 0);
				for (int i = 0; i < 6; i++) {
					double a = Math.toRadians(yaw + i * 60.0);
					Vec3 m = p.add(Math.cos(a) * 0.14, 0, Math.sin(a) * 0.14);
					WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), topC, m, color, 2.0f);
					WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), botC, m, accent, 2.0f);
					Vec3 m2 = p.add(Math.cos(Math.toRadians(yaw + (i + 1) * 60.0)) * 0.14, 0, Math.sin(Math.toRadians(yaw + (i + 1) * 60.0)) * 0.14);
					WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), m, m2, ColorUtil.withAlpha(accent, 180), 1.6f);
				}
				WorldRenderUtil.circle(ctx, p, 0.14, 24, ColorUtil.withAlpha(color, 100), 1.2f);
			}
			case DRONE -> {
				drawWireBox(ctx, p, 0.10, color, accent);
				for (int i = 0; i < 4; i++) {
					double a = Math.toRadians(yaw + 45 + i * 90.0);
					Vec3 arm = p.add(Math.cos(a) * 0.20, 0.02, Math.sin(a) * 0.20);
					Vec3 hub = p.add(Math.cos(a) * 0.08, 0.02, Math.sin(a) * 0.08);
					WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), hub, arm, accent, 2.0f);
					WorldRenderUtil.circle(ctx, arm.add(0, 0.02, 0), 0.05, 14, ColorUtil.withAlpha(color, 200), 1.6f);
				}
				WorldRenderUtil.circle(ctx, p.add(0, -0.05, 0), 0.04, 10, 0xFFFF4444, 1.8f);
			}
			case SHARK -> {
				// simple 3D shark silhouette with lines
				Vec3 nose = p.add(-Math.sin(Math.toRadians(yaw)) * 0.28, 0, Math.cos(Math.toRadians(yaw)) * 0.28);
				Vec3 tail = p.add(Math.sin(Math.toRadians(yaw)) * 0.28, 0, -Math.cos(Math.toRadians(yaw)) * 0.28);
				Vec3 topF = p.add(0, 0.12, 0);
				Vec3 botF = p.add(0, -0.08, 0);
				Vec3 left = p.add(Math.cos(Math.toRadians(yaw)) * 0.12, 0, Math.sin(Math.toRadians(yaw)) * 0.12);
				Vec3 rightS = p.add(-Math.cos(Math.toRadians(yaw)) * 0.12, 0, -Math.sin(Math.toRadians(yaw)) * 0.12);
				for (Vec3 s : new Vec3[]{topF, botF, left, rightS}) {
					WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), nose, s, color, 1.8f);
					WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), tail, s, accent, 1.8f);
				}
				WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), topF, topF.add(Math.sin(Math.toRadians(yaw)) * 0.08, 0.1, -Math.cos(Math.toRadians(yaw)) * 0.08), accent, 2.0f);
				WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), tail, tail.add(Math.sin(Math.toRadians(yaw)) * 0.1, 0.08, -Math.cos(Math.toRadians(yaw)) * 0.1), color, 2.0f);
				WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), tail, tail.add(Math.sin(Math.toRadians(yaw)) * 0.1, -0.06, -Math.cos(Math.toRadians(yaw)) * 0.1), color, 2.0f);
			}
			default -> {}
		}
	}

	private static void drawWireBox(WorldRenderContext ctx, Vec3 c, double s, int color, int accent) {
		Vec3[] v = new Vec3[] {
			c.add(-s,-s,-s), c.add(s,-s,-s), c.add(s,-s,s), c.add(-s,-s,s),
			c.add(-s,s,-s), c.add(s,s,-s), c.add(s,s,s), c.add(-s,s,s)
		};
		int[][] e = {{0,1},{1,2},{2,3},{3,0},{4,5},{5,6},{6,7},{7,4},{0,4},{1,5},{2,6},{3,7}};
		for (int i = 0; i < e.length; i++) {
			WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), v[e[i][0]], v[e[i][1]], i < 4 ? accent : (i < 8 ? color : ColorUtil.withAlpha(accent, 180)), 1.8f);
		}
		// face diagonals for 3D feel
		WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), v[0], v[6], ColorUtil.withAlpha(accent, 60), 1.0f);
		WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), v[1], v[7], ColorUtil.withAlpha(accent, 60), 1.0f);
	}

	private static void drawMeridian(WorldRenderContext ctx, Vec3 c, double r, double yaw, int color, float lw) {
		Vec3 prev = null;
		for (int i = 0; i <= 18; i++) {
			double t = (i / 18.0) * Math.PI;
			double y = Math.cos(t) * r;
			double rr = Math.sin(t) * r;
			Vec3 p = c.add(Math.cos(yaw) * rr, y, Math.sin(yaw) * rr);
			if (prev != null) WorldRenderUtil.line(ctx, WorldRenderUtil.lines(ctx), prev, p, color, lw);
			prev = p;
		}
	}
}
