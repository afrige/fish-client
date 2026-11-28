package fish.client.mixin;
import fish.client.modules.combat.HitColor;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "getOverlayCoords", at = @At("RETURN"), cancellable = true, require = 0)
    private static void fishclient$hitColor(LivingEntity entity, float u, CallbackInfoReturnable<Integer> cir){
        int v = cir.getReturnValueI();
        if(v != 0){ int c = HitColor.overlay(v); if(c != v) cir.setReturnValue(c); }
    }
}
