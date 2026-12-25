package com.stevekung.fishofthieves.storage;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stevekung.fishofthieves.FishOfThieves;
import com.stevekung.fishofthieves.registry.FOTDataFixTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;

public class BaitPreserveSavedData extends SavedData
{
    public static final Identifier FILE_ID = FishOfThieves.id("fishofthieves_bait_preserve");
    private static final String TAG_BAIT_PRESERVES = "bait_preserves";
    public static final Codec<BaitPreserveSavedData> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                            BaitPreserve.CODEC.listOf().optionalFieldOf(TAG_BAIT_PRESERVES, List.of())
                                    .forGetter(data -> data.baitStorage.entrySet().stream().map(BaitPreserve::from).toList())
                    )
                    .apply(instance, BaitPreserveSavedData::new));

    public static final SavedDataType<BaitPreserveSavedData> TYPE = new SavedDataType<>(FILE_ID,
            BaitPreserveSavedData::new, CODEC, FOTDataFixTypes.SAVED_BAIT_PRESERVE);

    private final Map<UUID, SavedBait> baitStorage = new ConcurrentHashMap<>();

    public BaitPreserveSavedData(List<BaitPreserve> list)
    {
        for (var baitPreserve : list)
        {
            // Data from older versions doesn't have the fishing hook UUID
            this.baitStorage.put(baitPreserve.hookId().orElseGet(UUID::randomUUID), new SavedBait(baitPreserve.toVec(), baitPreserve.itemStack()));
        }
    }

    public BaitPreserveSavedData()
    {
        this.setDirty();
    }

    public void saveBait(FishingHook fishingHook, ItemStack itemStack)
    {
        if (itemStack.isEmpty())
        {
            this.removeBait(fishingHook);
            return;
        }
        this.baitStorage.put(fishingHook.getUUID(), new SavedBait(fishingHook.position(), itemStack.copy()));
        this.setDirty();
    }

    public void removeBait(FishingHook fishingHook)
    {
        if (this.baitStorage.remove(fishingHook.getUUID()) != null)
        {
            this.setDirty();
        }
    }

    public void spawnBaitOnLoad(ServerLevel level)
    {
        var iterator = this.baitStorage.entrySet().iterator();

        while (iterator.hasNext())
        {
            var entry = iterator.next();
            var savedBait = entry.getValue();
            var blockPos = BlockPos.containing(savedBait.pos());

            // The bait is still on the hook if someone is using it
            if (level.isLoaded(blockPos) && level.getEntity(entry.getKey()) == null)
            {
                var vec3 = Vec3.atLowerCornerWithOffset(blockPos, 0.5, 0.25, 0.5).offsetRandom(level.getRandom(), 0.3F);
                var itemEntity = new ItemEntity(level, vec3.x(), vec3.y(), vec3.z(), savedBait.itemStack());
                itemEntity.setDefaultPickUpDelay();
                level.addFreshEntity(itemEntity);
                iterator.remove();
                this.setDirty();
            }
        }
    }

    private record SavedBait(Vec3 pos, ItemStack itemStack) {}

    public record BaitPreserve(Optional<UUID> hookId, ItemStack itemStack, double x, double y, double z)
    {
        public static final Codec<BaitPreserve> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                        UUIDUtil.CODEC.optionalFieldOf("hook").forGetter(BaitPreserve::hookId),
                        ItemStack.CODEC.fieldOf("item").forGetter(BaitPreserve::itemStack),
                        Codec.DOUBLE.fieldOf("x").forGetter(BaitPreserve::x),
                        Codec.DOUBLE.fieldOf("y").forGetter(BaitPreserve::y),
                        Codec.DOUBLE.fieldOf("z").forGetter(BaitPreserve::z)
                )
                .apply(instance, BaitPreserve::new));

        private static BaitPreserve from(Map.Entry<UUID, SavedBait> entry)
        {
            var savedBait = entry.getValue();
            var pos = savedBait.pos();
            return new BaitPreserve(Optional.of(entry.getKey()), savedBait.itemStack(), pos.x(), pos.y(), pos.z());
        }

        public Vec3 toVec()
        {
            return new Vec3(this.x, this.y, this.z);
        }
    }
}