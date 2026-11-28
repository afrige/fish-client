package fish.client.utils;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;

/** Helpers for drawing lines in world space relative to the camera. */
public final class WorldRenderUtil {
	private WorldRenderUtil() {
	}

	public static Vec3 camera(WorldRenderContext ctx) {
		return ctx.worldState().cameraRenderState.pos;
	}

	public static VertexConsumer lines(WorldRenderContext ctx) {
		return ctx.consumers().getBuffer(RenderTypes.lines());
	}

	public static float lineWidth(float scale) {
		return Minecraft.getInstance().getWindow().getAppropriateLineWidth() * scale;
	}

	public static Vec3 lerpPos(Entity e, float pt) {
		return new Vec3(Mth.lerp(pt, e.xo, e.getX()), Mth.lerp(pt, e.yo, e.getY()), Mth.lerp(pt, e.zo, e.getZ()));
	}

	/** Bounding box of the entity at its interpolated render position. */
	public static AABB renderBox(Entity e, float pt) {
		Vec3 p = lerpPos(e, pt);
		return e.getBoundingBox().move(p.x - e.getX(), p.y - e.getY(), p.z - e.getZ());
	}

	public static void box(WorldRenderContext ctx, AABB box, int argb, float width) {
		Vec3 c = camera(ctx);
		ShapeRenderer.renderShape(ctx.matrices(), lines(ctx), Shapes.create(box), -c.x, -c.y, -c.z, argb, width);
	}

	public static void line(WorldRenderContext ctx, VertexConsumer vc, Vec3 a, Vec3 b, int argb, float width) {
		Vec3 c = camera(ctx);
		PoseStack.Pose pose = ctx.matrices().last();
		Vec3 d = b.subtract(a);
		double len = d.length();
		float nx = len == 0 ? 0 : (float) (d.x / len);
		float ny = len == 0 ? 1 : (float) (d.y / len);
		float nz = len == 0 ? 0 : (float) (d.z / len);
		vc.addVertex(pose, (float) (a.x - c.x), (float) (a.y - c.y), (float) (a.z - c.z)).setColor(argb).setNormal(pose, nx, ny, nz).setLineWidth(width);
		vc.addVertex(pose, (float) (b.x - c.x), (float) (b.y - c.y), (float) (b.z - c.z)).setColor(argb).setNormal(pose, nx, ny, nz).setLineWidth(width);
	}

	public static void circle(WorldRenderContext ctx, Vec3 center, double radius, int segments, int argb, float width) {
		VertexConsumer vc = lines(ctx);
		Vec3 prev = null;
		for (int i = 0; i <= segments; i++) {
			double a = Math.PI * 2 * i / segments;
			Vec3 p = center.add(Math.cos(a) * radius, 0, Math.sin(a) * radius);
			if (prev != null) {
				line(ctx, vc, prev, p, argb, width);
			}
			prev = p;
		}
	}
}
