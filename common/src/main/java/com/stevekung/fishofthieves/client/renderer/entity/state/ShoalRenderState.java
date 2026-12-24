package com.stevekung.fishofthieves.client.renderer.entity.state;

import net.minecraft.client.renderer.entity.state.EntityRenderState;

import java.util.ArrayList;
import java.util.List;

public class ShoalRenderState extends EntityRenderState
{
    public List<? extends EntityRenderState> shoalFishClient = new ArrayList<>();
}