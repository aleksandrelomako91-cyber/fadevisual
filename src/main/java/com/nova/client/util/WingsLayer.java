package com.nova.client.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.nova.client.module.ModuleManager;
import com.nova.client.module.Wings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class WingsLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("fadevisual", "textures/wing.png");

    public WingsLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) { super(parent); }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector out, int light, AvatarRenderState state, float yRot, float xRot) {
        Wings w = ModuleManager.wings;
        var me = Minecraft.getInstance().player;
        if (!w.enabled || me == null || state.id != me.getId() || state.isInvisible) return;

        float flap = (float) Math.sin(state.ageInTicks * 0.09f) * 10f;
        float open = state.isFallFlying ? 8f : 28f + flap;
        float size = (float) w.size.value;
        int color = w.argb();

        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            getParentModel().body.translateAndRotate(pose);
            pose.translate(side * 0.07f, 0.2f, 0.16f);
            pose.mulPose(Axis.YP.rotationDegrees(-side * open));
            float x = side * 1.15f * size, top = -0.45f * size, bottom = 0.6f * size;
            out.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(TEXTURE), (p, v) -> {
                vertex(p, v, 0, top, 0, 0, color, light);
                vertex(p, v, 0, bottom, 0, 1, color, light);
                vertex(p, v, x, bottom, 1, 1, color, light);
                vertex(p, v, x, top, 1, 0, color, light);
            });
            pose.popPose();
        }
    }

    private static void vertex(PoseStack.Pose p, VertexConsumer v, float x, float y, float u, float t, int color, int light) {
        v.addVertex(p, x, y, 0).setColor(color).setUv(u, t).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(p, 0, 0, 1);
    }
}
