package pl.duelfocus.mixin;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.duelfocus.FocusState;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
    // Encja, która nie przejdzie tego testu, nie jest rysowana wcale:
    // skin, zbroja, przedmioty, nick i cień.
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void duelfocus$hide(E entity, Frustum frustum, double x, double y, double z,
                                                  CallbackInfoReturnable<Boolean> cir) {
        if (FocusState.shouldHide(entity)) {
            cir.setReturnValue(false);
        }
    }
}
