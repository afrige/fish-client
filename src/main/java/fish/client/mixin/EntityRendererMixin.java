package fish.client.mixin;

import fish.client.modules.render.Esp;
import fish.client.modules.render.Nametags;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity, S extends EntityRenderState> {
	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void fishclient$visuals(T entity, S state, float partialTick, CallbackInfo ci) {
		Esp esp = Esp.INSTANCE;
		if (esp != null && esp.isEnabled() && esp.glow(entity)) {
			state.outlineColor = ARGB.opaque(esp.outlineColor(entity));
		}
		Nametags tags = Nametags.INSTANCE;
		if (tags != null && tags.isEnabled()) {
			if (state.nameTag == null && tags.forceShow(entity, state.distanceToCameraSq)) {
				state.nameTag = entity.getDisplayName();
				state.nameTagAttachment = entity.getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, entity.getYRot(partialTick));
			}
			if (state.nameTag != null) {
				state.nameTag = tags.decorate(entity, state.nameTag);
			}
		}
	}
}
