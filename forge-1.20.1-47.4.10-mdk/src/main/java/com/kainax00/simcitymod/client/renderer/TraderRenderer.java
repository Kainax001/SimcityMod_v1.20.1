package com.kainax00.simcitymod.client.renderer;

import com.kainax00.simcitymod.entity.TraderEntity;
import com.kainax00.simcitymod.util.IdentifierUtil;

import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class TraderRenderer extends MobRenderer<TraderEntity, VillagerModel<TraderEntity>> {

    public TraderRenderer(EntityRendererProvider.Context context) {
        super(context, new VillagerModel<>(context.bakeLayer(ModelLayers.VILLAGER)), 0.5f);
    }

    @Override
    public ResourceLocation getTextureLocation(TraderEntity entity) {
        // [수정됨] 엔티티가 제공하는 경로를 사용
        return IdentifierUtil.parse(entity.getTexturePath());
    }
}