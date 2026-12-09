package eu.pb4.farmersdelightpatch.mixin;


import net.minecraft.network.protocol.game.ClientboundAddEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vectorwing.farmersdelight.common.registry.ModBlocks;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "restituteMovementAfterCollisions", at = @At("TAIL"))
    private void handleServerSideBounce(BlockState effectState, boolean xCollision, boolean zCollision, Vec3 movement, CallbackInfo ci) {
        if (!effectState.is(ModBlocks.SAFETY_NET.get())) {
            return;
        }

        if (((Object) this) instanceof ServerPlayer player) {
            player.connection.send(new ClientboundAddEntityMotionPacket(player.getId(), new Vec3(0, (player.connection.latency() > 50 || player.onGround() ? 0 : -player.getKnownMovement().y) + player.getDeltaMovement().y, 0)));
        }
    }
}
