package fish.client.mixin;
import fish.client.modules.render.ShowOwnName;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Entity.class)
public abstract class EntityNameMixin {
    @Inject(method = "shouldShowName", at = @At("HEAD"), cancellable = true, require = 0)
    private void fishclient$ownName(CallbackInfoReturnable<Boolean> cir){
        if(ShowOwnName.active() && (Object)this instanceof LocalPlayer) cir.setReturnValue(true);
    }
}
