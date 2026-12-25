package com.stevekung.fishofthieves.fabric.gametest.core;

import net.minecraft.gametest.framework.GameTestInfo;
import net.minecraft.gametest.framework.GameTestListener;
import net.minecraft.gametest.framework.GameTestRunner;

import java.util.Collection;

/**
 * Replaces each finished attempt of a flaky test with its retry, so only the last attempt is counted.
 */
public record RetryTracker(Collection<GameTestInfo> tests) implements GameTestListener
{
    @Override
    public void testStructureLoaded(GameTestInfo test) {}

    @Override
    public void testPassed(GameTestInfo test, GameTestRunner runner) {}

    @Override
    public void testFailed(GameTestInfo test, GameTestRunner runner) {}

    @Override
    public void testAddedForRerun(GameTestInfo oldTest, GameTestInfo newTest, GameTestRunner runner)
    {
        this.tests.remove(oldTest);
        this.tests.add(newTest);
        newTest.addListener(this);
    }
}