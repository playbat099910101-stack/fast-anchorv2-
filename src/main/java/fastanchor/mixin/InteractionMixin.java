package fastanchor.mixin;

import fastanchor.FastAnchor;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public class InteractionMixin {
    @Unique
    private boolean willExplode;

    // Decide before vanilla runs, because charging changes the block on the client.
    @Inject(method = "interactBlock", at = @At("HEAD"))
    private void check(ClientPlayerEntity player, ClientWorld world, Hand hand, BlockHitResult hit,
                       CallbackInfoReturnable<ActionResult> cir) {
        willExplode = false;
        if (!FastAnchor.enabled) return;
        BlockState state = world.getBlockState(hit.getBlockPos());
        if (!state.isOf(Blocks.RESPAWN_ANCHOR) || player.isSpectator()) return;
        if (world.getDimension().isRespawnAnchorWorking()) return;

        int charges = state.get(RespawnAnchorBlock.CHARGES);
        if (charges == 0) return;

        boolean handsFull = !player.getMainHandStack().isEmpty() || !player.getOffHandStack().isEmpty();
        if (player.shouldCancelInteraction() && handsFull) return;

        if (charges < 4) {
            if (player.getStackInHand(hand).getItem() == Items.GLOWSTONE) return;
            if (hand == Hand.MAIN_HAND && player.getOffHandStack().getItem() == Items.GLOWSTONE) return;
        }
        willExplode = true;
    }

    // The packet is already sent here, so the server's update replaces the ghost.
    @Inject(method = "interactBlock", at = @At("RETURN"))
    private void ghost(ClientPlayerEntity player, ClientWorld world, Hand hand, BlockHitResult hit,
                       CallbackInfoReturnable<ActionResult> cir) {
        if (willExplode && cir.getReturnValue().isAccepted()) {
            world.setBlockState(hit.getBlockPos(), FastAnchor.GHOST.getDefaultState(), 11);
        }
        willExplode = false;
    }
}
