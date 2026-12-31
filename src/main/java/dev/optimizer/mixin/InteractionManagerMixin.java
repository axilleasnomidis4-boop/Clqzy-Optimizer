package dev.optimizer.mixin;

import dev.optimizer.CrystalTracker;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.attribute.EnvironmentAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public class InteractionManagerMixin {
    @Unique
    private BlockPos optimizer$explodingAnchor;

    // TAIL: the attack packet has already been sent to the server.
    @Inject(method = "attackEntity", at = @At("TAIL"))
    private void optimizer$onAttack(PlayerEntity player, Entity target, CallbackInfo ci) {
        ClientWorld world = MinecraftClient.getInstance().world;
        if (world == null || player.isSpectator()) return;
        if (target instanceof EndCrystalEntity crystal && optimizer$canBreak(player)) {
            CrystalTracker.remove(world, crystal);
        }
    }

    // With Weakness, a hit only breaks a crystal if the damage is still above zero.
    @Unique
    private static boolean optimizer$canBreak(PlayerEntity player) {
        StatusEffectInstance weakness = player.getStatusEffect(StatusEffects.WEAKNESS);
        if (weakness == null) return true;

        ItemStack stack = player.getMainHandStack();
        double damage = stack
                .getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT)
                .applyOperations(EntityAttributes.ATTACK_DAMAGE, 1.0, EquipmentSlot.MAINHAND);

        StatusEffectInstance strength = player.getStatusEffect(StatusEffects.STRENGTH);
        if (strength != null) damage += 3.0 * (strength.getAmplifier() + 1);
        damage -= 4.0 * (weakness.getAmplifier() + 1);
        return damage > 0;
    }

    // Decide before the click is processed, using the anchor's current charge.
    @Inject(method = "interactBlockInternal", at = @At("HEAD"))
    private void optimizer$beforeUse(ClientPlayerEntity player, Hand hand, BlockHitResult hit,
                                     CallbackInfoReturnable<ActionResult> cir) {
        optimizer$explodingAnchor = null;
        ClientWorld world = MinecraftClient.getInstance().world;
        if (world == null || hand != Hand.MAIN_HAND || player.isSpectator()) return;

        BlockPos pos = hit.getBlockPos();
        BlockState state = world.getBlockState(pos);
        if (!state.isOf(Blocks.RESPAWN_ANCHOR)) return;

        int charges = state.get(RespawnAnchorBlock.CHARGES);
        if (charges == 0) return;

        ItemStack main = player.getMainHandStack();
        ItemStack off = player.getOffHandStack();

        // Sneaking with an item places the item instead of using the anchor.
        if (player.shouldCancelInteraction() && (!main.isEmpty() || !off.isEmpty())) return;

        // Glowstone in either hand charges the anchor instead of exploding it.
        if (charges < 4 && (main.isOf(Items.GLOWSTONE)
                || off.isOf(Items.GLOWSTONE))) return;

        // In dimensions where anchors work (the Nether) they set spawn and stay.
        if (world.getEnvironmentAttributes()
                .getAttributeValue(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS_GAMEPLAY, pos)) return;

        optimizer$explodingAnchor = pos.toImmutable();
    }

    // This runs inside the client's block prediction, so the game automatically
    // restores the anchor if the server says it is still there.
    @Inject(method = "interactBlockInternal", at = @At("RETURN"))
    private void optimizer$afterUse(ClientPlayerEntity player, Hand hand, BlockHitResult hit,
                                    CallbackInfoReturnable<ActionResult> cir) {
        BlockPos pos = optimizer$explodingAnchor;
        optimizer$explodingAnchor = null;
        ClientWorld world = MinecraftClient.getInstance().world;
        if (pos == null || world == null) return;
        world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
    }
}
