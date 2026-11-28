package fish.client.event;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.state.BlockOutlineRenderState;

/** Event types posted by Fish Client. Instances are reused to avoid per-frame allocations. */
public final class Events {
	private Events() {
	}

	public static final class Tick {
		public static final Tick INSTANCE = new Tick();
	}

	public static final class HudRender {
		public static final HudRender INSTANCE = new HudRender();
		public GuiGraphics graphics;
		public float partialTick;
	}

	public static final class WorldRender {
		public static final WorldRender INSTANCE = new WorldRender();
		public WorldRenderContext context;
		public float partialTick;
	}

	public static final class BlockOutline {
		public static final BlockOutline INSTANCE = new BlockOutline();
		public WorldRenderContext context;
		public BlockOutlineRenderState state;
		public boolean cancelVanilla;
	}

	public static final class MouseClick {
		public static final MouseClick INSTANCE = new MouseClick();
		public int button;
		public boolean inGame;
	}
}
