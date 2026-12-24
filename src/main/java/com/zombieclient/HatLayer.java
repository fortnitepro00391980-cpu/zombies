package com.zombieclient;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/** A stepped, square straw hat with a chin strap, drawn on your own head. */
public class HatLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier STRAW =
            Identifier.fromNamespaceAndPath("zombieclient", "textures/straw.png");
    // {half width, top, bottom} in skin pixels. Up is negative; the top of the head is -8.
    private static final float[][] TIERS = {
            {9F, -7.6F, -7F}, {7.2F, -8.4F, -7.6F}, {5.4F, -9.2F, -8.4F},
            {3.6F, -10F, -9.2F}, {1.9F, -10.7F, -10F}, {0.8F, -11.8F, -10.7F}};
    private static final int STRAP = 0xFF6B3A26;

    public HatLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState state,
                       float yRot, float xRot) {
        var player = Minecraft.getInstance().player;
        if (!Module.HAT.enabled || player == null || state.id != player.getId() || state.isInvisible) return;
        pose.pushPose();
        getParentModel().head.translateAndRotate(pose);
        collector.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(STRAW), (last, buffer) -> {
            for (float[] t : TIERS) box(last, buffer, t[0], t[1], t[2], light);
            for (float side : new float[]{-4.7F, 4.7F}) {
                // Down each side of the face, then in to a knot under the chin.
                strip(last, buffer, side, -7F, -1.5F, side, 0F, -3F, light);
                strip(last, buffer, side, 0F, -3F, 0F, 0.6F, -4.7F, light);
            }
            strip(last, buffer, 0F, 0.6F, -4.7F, 0F, 3F, -3F, light);
        });
        pose.popPose();
    }

    private static void box(PoseStack.Pose p, VertexConsumer b, float h, float y0, float y1, int light) {
        int top = 0xFFFFFFFF, side = 0xFFD8D8D8, under = 0xFFA8A8A8;
        quad(p, b, top, light, 0, -1, 0, -h, y0, -h, h, y0, -h, h, y0, h, -h, y0, h);
        quad(p, b, under, light, 0, 1, 0, -h, y1, h, h, y1, h, h, y1, -h, -h, y1, -h);
        quad(p, b, side, light, 0, 0, -1, -h, y0, -h, -h, y1, -h, h, y1, -h, h, y0, -h);
        quad(p, b, side, light, 0, 0, 1, h, y0, h, h, y1, h, -h, y1, h, -h, y0, h);
        quad(p, b, side, light, -1, 0, 0, -h, y0, h, -h, y1, h, -h, y1, -h, -h, y0, -h);
        quad(p, b, side, light, 1, 0, 0, h, y0, -h, h, y1, -h, h, y1, h, h, y0, h);
    }

    private static void strip(PoseStack.Pose p, VertexConsumer b, float x0, float y0, float z0,
                              float x1, float y1, float z1, int light) {
        float w = 0.35F;
        quad(p, b, STRAP, light, 0, 0, -1, x0 - w, y0, z0, x1 - w, y1, z1, x1 + w, y1, z1, x0 + w, y0, z0);
        quad(p, b, STRAP, light, 1, 0, 0, x0, y0, z0 - w, x1, y1, z1 - w, x1, y1, z1 + w, x0, y0, z0 + w);
    }

    private static void quad(PoseStack.Pose p, VertexConsumer b, int color, int light,
                             float nx, float ny, float nz, float... v) {
        float[] uv = {0, 0, 0, 1, 1, 1, 1, 0};
        for (int i = 0; i < 4; i++) {
            b.addVertex(p, v[i * 3] / 16F, v[i * 3 + 1] / 16F, v[i * 3 + 2] / 16F)
                    .setColor(color)
                    .setUv(uv[i * 2], uv[i * 2 + 1])
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light)
                    .setNormal(p, nx, ny, nz);
        }
    }
}
