package com.stevekung.fishofthieves.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;
import net.minecraft.world.level.Level;

import java.util.stream.Stream;

public abstract class AbstractFlockFish extends AbstractSchoolingFish
{
    protected AbstractFlockFish(EntityType<? extends AbstractSchoolingFish> entityType, Level level)
    {
        super(entityType, level);
    }

    public abstract int getSchoolSize();

    public abstract void addThievesFishFollowers(Stream<AbstractFlockFish> followers);

    public abstract void startFollowingThievesFish(AbstractFlockFish leader);

    public abstract boolean isSameType(AbstractFlockFish other);

    @Override
    public abstract boolean isFollower();

    public abstract void addFollower(AbstractFlockFish follower);

    public abstract void removeFollower(AbstractFlockFish follower);

    @Override
    public abstract boolean canBeFollowed();

    public abstract boolean hasFollowCooldown();

    public abstract boolean isLeader();

    public abstract boolean hasLeader();

    public abstract AbstractFlockFish getLeader();

    public abstract boolean isTrophy();
}