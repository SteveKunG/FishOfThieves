package com.stevekung.fishofthieves.fabric.gametest;

import com.stevekung.fishofthieves.fabric.gametest.core.FOTGameTest;
import com.stevekung.fishofthieves.registry.FOTBlocks;
import com.stevekung.fishofthieves.registry.FOTEntities;
import com.stevekung.fishofthieves.registry.FOTMapDecorationTypes;
import com.stevekung.fishofthieves.shoal.ShoalSpawner;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public class ShoalTestSuite implements FOTGameTest
{
    @GameTest(template = SHOAL)
    public void shoalLifetimeExpired(GameTestHelper helper)
    {
        var blockPos = new BlockPos(2, 4, 2);
        helper.setBlock(blockPos, FOTBlocks.SHOAL);
        var shoal = helper.spawn(FOTEntities.SHOAL, blockPos.getX() + 0.5f, blockPos.getY() + 0.5f, blockPos.getZ() + 0.5f);
        shoal.createNaturalSpawn(true);
        shoal.setExpiredAt(helper.getLevel().getGameTime() + 50);
        helper.succeedWhenEntityNotPresent(FOTEntities.SHOAL, blockPos);
    }

    @GameTest(template = SHOAL)
    public void shoalTreasuredLifetimeNotExpired(GameTestHelper helper)
    {
        var blockPos = new BlockPos(2, 4, 2);
        helper.setBlock(blockPos, FOTBlocks.SHOAL);
        var shoal = helper.spawn(FOTEntities.SHOAL, blockPos.getX() + 0.5f, blockPos.getY() + 0.5f, blockPos.getZ() + 0.5f);
        shoal.createNaturalSpawn(true);
        shoal.createTreasuredSpawn(1);
        shoal.setTreasured(true);
        shoal.setExpiredAt(helper.getLevel().getGameTime() + 20);
        helper.runAtTickTime(50, () -> helper.succeedWhenEntityPresent(FOTEntities.SHOAL, blockPos));
    }

    @GameTest(template = SHOAL)
    public void shoalRemoveWaterBelow(GameTestHelper helper)
    {
        var blockPos = new BlockPos(2, 4, 2);
        helper.setBlock(blockPos, FOTBlocks.SHOAL);
        var shoal = helper.spawn(FOTEntities.SHOAL, blockPos.getX() + 0.5f, blockPos.getY() + 0.5f, blockPos.getZ() + 0.5f);
        shoal.createNaturalSpawn(true);
        shoal.createTreasuredSpawn(2);
        shoal.setTreasured(true);
        helper.runAtTickTime(50, () -> helper.setBlock(blockPos, Blocks.STONE));
        helper.succeedWhenEntityNotPresent(FOTEntities.SHOAL, blockPos);
    }

    @GameTest(template = SHOAL)
    public void shoalRemoveShoalBlockBelow(GameTestHelper helper)
    {
        var blockPos = new BlockPos(2, 4, 2);
        helper.setBlock(blockPos, FOTBlocks.SHOAL);
        var shoal = helper.spawn(FOTEntities.SHOAL, blockPos.getX() + 0.5f, blockPos.getY() + 0.5f, blockPos.getZ() + 0.5f);
        shoal.createNaturalSpawn(true);
        shoal.setTreasured(true);
        shoal.createTreasuredSpawn(2);
        helper.runAtTickTime(50, () -> helper.setBlock(blockPos, Blocks.WATER));
        helper.succeedWhenEntityNotPresent(FOTEntities.SHOAL, blockPos);
    }

    @GameTest(template = SHOAL)
    public void shoalInvulnerableNotDestroy(GameTestHelper helper)
    {
        var blockPos = new BlockPos(2, 4, 2);
        helper.setBlock(blockPos, Blocks.STONE);
        var shoal = helper.spawn(FOTEntities.SHOAL, blockPos.getX() + 0.5f, blockPos.getY() + 0.5f, blockPos.getZ() + 0.5f);
        shoal.createNaturalSpawn(true);
        shoal.createTreasuredSpawn(2);
        shoal.setInvulnerable(true);
        helper.runAtTickTime(50, () -> helper.succeedWhenEntityPresent(FOTEntities.SHOAL, blockPos));
    }

    @GameTest(template = SHOAL)
    public void shoalExplosionDamage(GameTestHelper helper)
    {
        var blockPos = new BlockPos(2, 4, 2);
        helper.setBlock(blockPos, FOTBlocks.SHOAL);
        var shoal = helper.spawn(FOTEntities.SHOAL, blockPos.getX() + 0.5f, blockPos.getY() + 0.5f, blockPos.getZ() + 0.5f);
        shoal.createNaturalSpawn(true);
        shoal.createTreasuredSpawn(2);
        shoal.setTreasured(true);
        helper.runAtTickTime(20, () ->
        {
            var tnt = helper.spawn(EntityType.TNT, blockPos);
            tnt.setFuse(10);
        });
        helper.succeedWhenEntityNotPresent(FOTEntities.SHOAL, blockPos);
    }

    @GameTest(template = EMPTY_5X5)
    public void shoalDestroyByPiston(GameTestHelper helper)
    {
        var blockPos = new BlockPos(2, 3, 2);
        var shoal = helper.spawn(FOTEntities.SHOAL, blockPos.getX() + 0.5f, blockPos.getY() + 0.5f, blockPos.getZ() + 0.5f);
        shoal.createNaturalSpawn(true);
        shoal.createTreasuredSpawn(2);
        shoal.setInvulnerable(true);
        helper.setBlock(blockPos.north(), Blocks.PISTON.defaultBlockState().setValue(DirectionalBlock.FACING, Direction.SOUTH));
        helper.runAtTickTime(50, () -> helper.setBlock(blockPos.north().above(), Blocks.REDSTONE_BLOCK));
        helper.succeedWhenEntityNotPresent(FOTEntities.SHOAL, blockPos);
    }

    @GameTest(template = EMPTY_3X3)
    public void shoalVisibleOnMapMatchesVanilla(GameTestHelper helper)
    {
        var player = helper.makeMockPlayer(GameType.CREATIVE);

        for (byte zoom = 0; zoom <= 4; zoom++)
        {
            var mapSize = 128 << zoom;

            // Covers a whole map on both sides of the origin
            for (var coordinate = -64 - mapSize; coordinate < -64 + mapSize; coordinate++)
            {
                this.assertVisibleOnMap(helper, player, new BlockPos(coordinate, 63, 0), zoom);
                this.assertVisibleOnMap(helper, player, new BlockPos(0, 63, coordinate), zoom);
            }
        }
        helper.succeed();
    }

    private void assertVisibleOnMap(GameTestHelper helper, Player player, BlockPos blockPos, byte zoom)
    {
        var itemStack = new ItemStack(Items.FILLED_MAP);
        var mapData = MapItemSavedData.createFresh(blockPos.getX(), blockPos.getZ(), zoom, true, true, helper.getLevel().dimension());
        MapItemSavedData.addTargetDecoration(itemStack, blockPos, "+", FOTMapDecorationTypes.TREASURED_FISH);
        mapData.tickCarriedBy(player, itemStack);

        var hasIcon = false;

        for (var mapDecoration : mapData.getDecorations())
        {
            hasIcon |= mapDecoration.type() == FOTMapDecorationTypes.TREASURED_FISH;
        }

        if (hasIcon != ShoalSpawner.isVisibleOnMap(blockPos, zoom))
        {
            helper.fail("Expected treasured fish icon visibility to be " + hasIcon + " at " + blockPos.toShortString() + " with zoom " + zoom);
        }
    }
}