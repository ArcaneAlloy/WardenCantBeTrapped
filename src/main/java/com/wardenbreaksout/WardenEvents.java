package com.wardenbreaksout;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

public class WardenEvents {

    @SubscribeEvent
    public void onWardenHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Warden warden)) return;
        if (!(warden.level instanceof ServerLevel serverLevel)) return;
        if (!event.getSource().getMsgId().equals("inWall")) return;

        findAndBreakSurroundingBlocks(warden, serverLevel);
    }

    private List<BlockPos> findAndBreakSurroundingBlocks(Warden warden, ServerLevel serverLevel) {
        List<BlockPos> broken = new ArrayList<>();
        BlockPos feetPos = warden.blockPosition();

        for (int dy = 0; dy <= 2; dy++) {
            BlockPos bodyPos = feetPos.above(dy);

            for (Direction direction : Direction.values()) {
                BlockPos neighbor = bodyPos.relative(direction);
                if (tryBreakBlock(serverLevel, neighbor)) {
                    broken.add(neighbor);
                }
            }

            if (tryBreakBlock(serverLevel, bodyPos)) {
                broken.add(bodyPos);
            }
        }

        return broken;
    }

    private boolean tryBreakBlock(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);

        if (state.isAir()) return false;
        if (state.is(Blocks.BEDROCK)) return false;
        if (state.is(Blocks.BARRIER)) return false;
        if (state.is(Blocks.COMMAND_BLOCK)) return false;
        if (state.is(Blocks.CHAIN_COMMAND_BLOCK)) return false;
        if (state.is(Blocks.REPEATING_COMMAND_BLOCK)) return false;
        if (state.is(Blocks.STRUCTURE_BLOCK)) return false;
        if (state.is(Blocks.STRUCTURE_VOID)) return false;
        if (state.is(Blocks.JIGSAW)) return false;

        boolean hasSolidCollision = !state.getCollisionShape(
            net.minecraft.world.level.EmptyBlockGetter.INSTANCE,
            BlockPos.ZERO
        ).isEmpty();
        if (!hasSolidCollision) return false;

        level.destroyBlock(pos, true);
        return true;
    }
}
