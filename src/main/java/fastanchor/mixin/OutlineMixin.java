package fastanchor.mixin;

import fastanchor.FastAnchor;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class OutlineMixin {
    @Inject(method = "drawBlockOutline", at = @At("HEAD"), cancellable = true)
    private void hideGhostOutline(MatrixStack matrices, VertexConsumer consumer, Entity entity,
                                  double x, double y, double z, BlockPos pos, BlockState state, CallbackInfo ci) {
        if (state.isOf(FastAnchor.GHOST)) ci.cancel();
    }
}
