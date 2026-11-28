package fish.client.modules.render;

import fish.client.core.Category;
import fish.client.core.FishClient;
import fish.client.core.Module;
import fish.client.event.Events;
import fish.client.settings.BooleanSetting;
import fish.client.settings.ColorSetting;
import fish.client.settings.NumberSetting;
import fish.client.utils.WorldRenderUtil;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public final class BlockOutlines extends Module {
	public final ColorSetting color = add(new ColorSetting("Color", "Outline color", 0xFF00D4FF));
	public final BooleanSetting themeColor = add(new BooleanSetting("Use Theme", "Use the theme accent color", true));
	public final NumberSetting width = add(new NumberSetting("Line Width", "Outline thickness", 2, 0.5, 6, 0.5, ""));

	public BlockOutlines() {
		super("Block Outlines", "Custom block selection outline color and thickness", Category.RENDER);
		listen(Events.BlockOutline.class, e -> {
			Vec3 c = WorldRenderUtil.camera(e.context);
			BlockPos p = e.state.pos();
			int col = themeColor.on() ? FishClient.get().theme().accent() : color.argb();
			ShapeRenderer.renderShape(e.context.matrices(), WorldRenderUtil.lines(e.context), e.state.shape(),
					p.getX() - c.x, p.getY() - c.y, p.getZ() - c.z, col, WorldRenderUtil.lineWidth(width.floatValue()));
			e.cancelVanilla = true;
		});
	}
}
