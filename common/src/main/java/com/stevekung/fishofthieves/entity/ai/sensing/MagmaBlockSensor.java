package com.stevekung.fishofthieves.entity.ai.sensing;

import com.stevekung.fishofthieves.registry.FOTTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;
import java.util.Set;

public class MagmaBlockSensor extends Sensor<LivingEntity>
{
    private static final int SEARCH_RADIUS = 10;

    @Override
    public Set<MemoryModuleType<?>> requires()
    {
        return Set.of(MemoryModuleType.NEAREST_REPELLENT);
    }

    @Override
    protected void doTick(ServerLevel level, LivingEntity entity)
    {
        var brain = entity.getBrain();
        brain.setMemory(MemoryModuleType.NEAREST_REPELLENT, findNearestRepellent(level, entity));
    }

    private static Optional<BlockPos> findNearestRepellent(ServerLevel level, LivingEntity livingEntity)
    {
        var blockPos = livingEntity.blockPosition();

        if (!hasRepellentInNearbySections(level, blockPos))
        {
            return Optional.empty();
        }
        return BlockPos.findClosestMatch(blockPos, SEARCH_RADIUS, SEARCH_RADIUS, blockPos1 -> isValidRepellent(level, blockPos1));
    }

    /**
     * Each chunk section keeps a small list (palette) of the block states inside it. Checking these lists first is much faster than checking every block in range.
     */
    private static boolean hasRepellentInNearbySections(ServerLevel level, BlockPos blockPos)
    {
        var min = SectionPos.of(blockPos.offset(-SEARCH_RADIUS, -SEARCH_RADIUS, -SEARCH_RADIUS));
        var max = SectionPos.of(blockPos.offset(SEARCH_RADIUS, SEARCH_RADIUS, SEARCH_RADIUS));
        var minY = Math.max(min.y(), level.getMinSection());
        var maxY = Math.min(max.y(), level.getMaxSection() - 1);

        for (var x = min.x(); x <= max.x(); x++)
        {
            for (var z = min.z(); z <= max.z(); z++)
            {
                var chunk = level.getChunk(x, z);

                for (var y = minY; y <= maxY; y++)
                {
                    if (chunk.getSection(chunk.getSectionIndexFromSectionY(y)).maybeHas(MagmaBlockSensor::isRepellentState))
                    {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean isValidRepellent(ServerLevel level, BlockPos blockPos)
    {
        return isRepellentState(level.getBlockState(blockPos));
    }

    private static boolean isRepellentState(BlockState blockState)
    {
        var isRepellent = blockState.is(FOTTags.Blocks.FISH_REPELLENTS);
        return isRepellent && blockState.is(Blocks.BUBBLE_COLUMN) ? blockState.getValue(BubbleColumnBlock.DRAG_DOWN) : isRepellent;
    }
}