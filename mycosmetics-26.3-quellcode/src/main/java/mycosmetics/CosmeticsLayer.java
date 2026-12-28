package mycosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/** Alle Maße in Pixeln (16 = 1 Block). y zeigt nach unten, +z nach hinten. */
public class CosmeticsLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final int RED = 0xD32F2F, CYAN = 0x4DD9D5, BLUE = 0x7EC8E3, WHITE = 0xEEF6FA;
    private static final int CANE = 0x8BC34A, GREEN = 0x4E7D24, ORANGE = 0xD9772B, BLACK = 0x1A1A1A;

    public CosmeticsLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack ps, SubmitNodeCollector nodes, int light, AvatarRenderState state,
                       float yRot, float xRot) {
        // Nur an der eigenen, sichtbaren Figur
        var self = Minecraft.getInstance().player;
        if (self == null || state.id != self.getId() || state.isInvisible) return;

        if (CosmeticsMod.isOn("hat")) {
            ps.pushPose();
            getParentModel().head.translateAndRotate(ps);
            box(ps, nodes, 0, -9, 0, 12, 2, 12, RED);
            box(ps, nodes, 0, -11, 0, 8, 2, 8, RED);
            box(ps, nodes, 0, -12.5f, 0, 3, 1, 3, CYAN);
            for (int s = -1; s <= 1; s += 2) {
                box(ps, nodes, s * 6, -9, 0, 1, 1, 3, CYAN);
                box(ps, nodes, 0, -9, s * 6, 3, 1, 1, CYAN);
            }
            ps.popPose();
        }

        ps.pushPose();
        getParentModel().body.translateAndRotate(ps);

        if (CosmeticsMod.isOn("wings")) {
            float flap = 25 + (float) Math.sin(state.ageInTicks * 0.12f) * 12;
            for (int s = -1; s <= 1; s += 2) {
                ps.pushPose();
                ps.translate(s / 16f, 2 / 16f, 3.5f / 16f);
                ps.rotate(Axis.YP, (float) Math.toRadians(-s * flap));
                for (int i = 0; i < 6; i++) {
                    float x = s * (1.5f + i * 2.5f);
                    float top = i < 3 ? -i * 2 : -6 + i;
                    float height = 11 - Math.abs(i - 2);
                    box(ps, nodes, x, top + 1, 0, 2.5f, 2, 1.4f, BLUE);
                    box(ps, nodes, x, top + 2 + height / 2, 0, 2.3f, height, 0.8f, WHITE);
                }
                ps.popPose();
            }
        }

        if (CosmeticsMod.isOn("bamboo")) {
            ps.pushPose();
            ps.translate(0, 6 / 16f, 4.8f / 16f);
            ps.rotate(Axis.ZP, (float) Math.toRadians(40));
            box(ps, nodes, 0, 0, 0, 1.2f, 22, 1.2f, CANE);
            for (int y = -8; y <= 8; y += 8) {
                box(ps, nodes, 0, y, 0, 1.8f, 0.8f, 1.8f, GREEN);
            }
            ps.popPose();
        }

        if (CosmeticsMod.isOn("fox")) {
            // rechte Schulter (aus Sicht der Figur)
            box(ps, nodes, -6, -2, 1, 4, 4, 5, ORANGE);
            box(ps, nodes, -6, -5, -1, 5, 4, 4, ORANGE);
            box(ps, nodes, -6, -4, -3.5f, 3, 2, 1, WHITE);
            box(ps, nodes, -6, -4.6f, -4.1f, 1, 1, 0.4f, BLACK);
            for (int s = -1; s <= 1; s += 2) {
                box(ps, nodes, -6 + s * 1.3f, -5.8f, -3.1f, 0.8f, 0.8f, 0.3f, BLACK);
                box(ps, nodes, -6 + s * 1.8f, -7.8f, -0.5f, 1.4f, 1.8f, 1, ORANGE);
            }
            box(ps, nodes, -6, -1, 5, 2, 2, 3, ORANGE);
            box(ps, nodes, -6, -1, 7, 2, 2, 1, WHITE);
        }
        ps.popPose();
    }

    /** Einfarbiger Quader mit Mittelpunkt (x,y,z); Seiten werden leicht abgedunkelt. */
    private void box(PoseStack ps, SubmitNodeCollector nodes, float x, float y, float z,
                     float w, float h, float d, int rgb) {
        float a = (x - w / 2) / 16f, b = (y - h / 2) / 16f, c = (z - d / 2) / 16f;
        float e = (x + w / 2) / 16f, f = (y + h / 2) / 16f, g = (z + d / 2) / 16f;
        nodes.submitCustomGeometry(ps, RenderTypes.debugFilledBox(), (pose, buf) -> {
            quad(pose, buf, shade(rgb, 0.9f), a, b, c, e, b, c, e, f, c, a, f, c);
            quad(pose, buf, shade(rgb, 0.85f), e, b, g, a, b, g, a, f, g, e, f, g);
            quad(pose, buf, shade(rgb, 0.7f), a, b, g, a, b, c, a, f, c, a, f, g);
            quad(pose, buf, shade(rgb, 0.7f), e, b, c, e, b, g, e, f, g, e, f, c);
            quad(pose, buf, shade(rgb, 0.55f), a, f, c, e, f, c, e, f, g, a, f, g);
            quad(pose, buf, shade(rgb, 1f), a, b, g, e, b, g, e, b, c, a, b, c);
        });
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer buf, int color, float... v) {
        for (int i = 0; i < 12; i += 3) {
            buf.addVertex(pose, v[i], v[i + 1], v[i + 2]).setColor(color);
        }
    }

    private static int shade(int rgb, float k) {
        int r = (int) (((rgb >> 16) & 255) * k), g = (int) (((rgb >> 8) & 255) * k), b = (int) ((rgb & 255) * k);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }
}
