package jackiecrazy.wardance.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.items.DummyItem;
import jackiecrazy.wardance.registries.WarItems;
import jackiecrazy.wardance.skill.Skill;
import jackiecrazy.wardance.skill.SkillCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.model.renderable.BakedModelRenderable;

import java.awt.*;

public class WarCustomItemRender extends BlockEntityWithoutLevelRenderer {
    public static final ResourceLocation BASE_SCROLL = ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "item/scroll");
    public static final WarCustomItemRender INSTANCE = new WarCustomItemRender(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    private static BakedModelRenderable base = null;

    public WarCustomItemRender(BlockEntityRenderDispatcher p_172550_, EntityModelSet p_172551_) {
        super(p_172550_, p_172551_);
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext p_270899_, PoseStack pose, MultiBufferSource bufferSource, int light, int overlay) {
        if (!stack.isEmpty()) {
            if(stack.is(WarItems.DUMMY.get())) {
                pose.pushPose();
                ResourceLocation loc;
                TextureAtlasSprite tas;
                Color col;
                net.minecraft.world.item.component.CustomData cd = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
                if (cd != null && cd.copyTag().contains("style")) {
                    String styleName = cd.copyTag().getString("style");
                    loc = ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "skill/categories/" + styleName);
                    col = SkillCategory.fromString(styleName).getColor();
                } else {
                    loc = ResourceLocation.parse(DummyItem.getSkill(stack).icon().toString().replace("textures/", "").replace(".png", ""));
                    col = DummyItem.getSkill(stack).getColor();
                }
                tas = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(loc);
                VertexConsumer consumer = bufferSource.getBuffer(Sheets.translucentItemSheet());
                final float u0 = tas.getU0();
                final float u1 = tas.getU1();
                final float v1 = tas.getV0();
                final float v0 = tas.getV1();
                consumer.addVertex(pose.last().pose(), 0, 1, 0).setColor(col.getRed(), col.getGreen(), col.getBlue(), col.getAlpha()).setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose.last(), 0, 0, 1);
                consumer.addVertex(pose.last().pose(), 0, 0, 0).setColor(col.getRed(), col.getGreen(), col.getBlue(), col.getAlpha()).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose.last(), 0, 0, 1);
                consumer.addVertex(pose.last().pose(), 1, 0, 0).setColor(col.getRed(), col.getGreen(), col.getBlue(), col.getAlpha()).setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose.last(), 0, 0, 1);
                consumer.addVertex(pose.last().pose(), 1, 1, 0).setColor(col.getRed(), col.getGreen(), col.getBlue(), col.getAlpha()).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose.last(), 0, 0, 1);
                pose.popPose();
            }
//            if(stack.is(WarItems.SCROLL.get())){
//                //render the base scroll, but also layer the available skills on top
//            }
        }
    }

    private void drawSkill(BufferBuilder builder, int x, int y, Skill s) {
        RenderSystem.setShaderTexture(0, s.icon());
        fillRect(builder, x, y, 256, 256, s.getColor().getRGB());
    }

    private void fillRect(BufferBuilder builder, int x, int y, int width, int height, int color) {
        int r = color >> 16 & 255, g = color >> 8 & 255, b = color & 255, a = 255;
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        bb.addVertex((float) x, (float) y, 0.0F).setColor(r, g, b, a);
        bb.addVertex((float) x, (float) (y + height), 0.0F).setColor(r, g, b, a);
        bb.addVertex((float) (x + width), (float) (y + height), 0.0F).setColor(r, g, b, a);
        bb.addVertex((float) (x + width), (float) y, 0.0F).setColor(r, g, b, a);
        BufferUploader.drawWithShader(bb.buildOrThrow());
    }
}
