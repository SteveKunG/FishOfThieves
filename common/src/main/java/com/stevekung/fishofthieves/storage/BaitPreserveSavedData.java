package com.stevekung.fishofthieves.storage;

import com.stevekung.fishofthieves.registry.FOTDataFixTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class BaitPreserveSavedData extends SavedData
{
    public static final String FILE_ID = "fishofthieves_bait_preserve";
    private static final String TAG_BAIT_PRESERVES = "bait_preserves";
    private static final String TAG_HOOK = "hook";
    private final Map<UUID, SavedBait> baitStorage;

    private BaitPreserveSavedData(Map<UUID, SavedBait> baitStorage)
    {
        this.baitStorage = baitStorage;
    }

    public BaitPreserveSavedData()
    {
        this(new ConcurrentHashMap<>());
    }

    public static SavedData.Factory<BaitPreserveSavedData> factory()
    {
        return new SavedData.Factory<>(BaitPreserveSavedData::new, BaitPreserveSavedData::load, FOTDataFixTypes.SAVED_BAIT_PRESERVE);
    }

    public static BaitPreserveSavedData load(CompoundTag tag, HolderLookup.Provider provider)
    {
        var baitStorage = new ConcurrentHashMap<UUID, SavedBait>();
        var listTag = tag.getList(TAG_BAIT_PRESERVES, Tag.TAG_COMPOUND);

        for (var i = 0; i < listTag.size(); i++)
        {
            var compoundTag = listTag.getCompound(i);
            // Data from older versions doesn't have the fishing hook UUID
            var hookId = compoundTag.hasUUID(TAG_HOOK) ? compoundTag.getUUID(TAG_HOOK) : UUID.randomUUID();
            var itemStack = ItemStack.parseOptional(provider, compoundTag.getCompound("item"));

            if (!itemStack.isEmpty())
            {
                baitStorage.put(hookId, new SavedBait(new Vec3(compoundTag.getDouble("x"), compoundTag.getDouble("y"), compoundTag.getDouble("z")), itemStack));
            }
        }
        return new BaitPreserveSavedData(baitStorage);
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
                var vec3 = Vec3.atLowerCornerWithOffset(blockPos, 0.5, 0.25, 0.5).offsetRandom(level.random, 0.3F);
                var itemEntity = new ItemEntity(level, vec3.x(), vec3.y(), vec3.z(), savedBait.itemStack());
                itemEntity.setDefaultPickUpDelay();
                level.addFreshEntity(itemEntity);
                iterator.remove();
                this.setDirty();
            }
        }
    }

    @Override
    public CompoundTag save(CompoundTag compoundTag, HolderLookup.Provider provider)
    {
        if (!this.baitStorage.isEmpty())
        {
            var listTag = new ListTag();

            this.baitStorage.forEach((hookId, savedBait) ->
            {
                var baitStorageTag = new CompoundTag();
                var pos = savedBait.pos();
                baitStorageTag.putUUID(TAG_HOOK, hookId);
                baitStorageTag.put("item", savedBait.itemStack().save(provider));
                baitStorageTag.putDouble("x", pos.x);
                baitStorageTag.putDouble("y", pos.y);
                baitStorageTag.putDouble("z", pos.z);
                listTag.add(baitStorageTag);
            });
            compoundTag.put(TAG_BAIT_PRESERVES, listTag);
        }
        return compoundTag;
    }

    private record SavedBait(Vec3 pos, ItemStack itemStack) {}
}