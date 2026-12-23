package com.stevekung.fishofthieves.fabric.gametest.core;

import net.minecraft.gametest.framework.GameTestInfo;

/**
 * Links the first attempt of a flaky test to its newest retry.
 */
public interface RetriedGameTest
{
    /**
     * @return the newest retry, or the test itself if it was never retried
     */
    GameTestInfo fishofthieves$getLatestAttempt();

    void fishofthieves$setLatestAttempt(GameTestInfo latestAttempt);
}