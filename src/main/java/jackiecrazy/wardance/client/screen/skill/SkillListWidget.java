package jackiecrazy.wardance.client.screen.skill;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import jackiecrazy.wardance.skill.Skill;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;

public class SkillListWidget extends ObjectSelectionList<SkillListWidget.CategoryEntry> {
    private final int listWidth;
    private final SkillSelectionScreen parent;

    public SkillListWidget(SkillSelectionScreen parent, int listWidth, int top, int bottom) {
        super(parent.getMinecraftInstance(), listWidth, bottom - top, top, parent.getFontRenderer().lineHeight + 8);
        this.parent = parent;
        this.listWidth = listWidth;
    }

    private static String stripControlCodes(String value) {
        return net.minecraft.util.StringUtil.stripColor(value);
    }

    @Override
    public int getRowWidth() {
        return this.listWidth;
    }

    @Override
    protected void renderListBackground(GuiGraphics mStack) {
        mStack.fill(getX(), getY(), getRight(), getBottom(), -16777216);
    }

    @Override
    protected void renderDecorations(GuiGraphics matrixStack, int mouseX, int mouseY) {
    }

    @Override
    public void renderWidget(GuiGraphics matrixStack, int mouseX, int mouseY, float partialTicks) {
        int color = this.isFocused() ? 255 : 160;
        BufferBuilder bufferbuilder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        bufferbuilder.addVertex((float) this.getX() + 1, (float) this.getBottom() + 1, 0.0F).setColor(color, color, color, 255);
        bufferbuilder.addVertex((float) this.getRight(), (float) this.getBottom() + 1, 0.0F).setColor(color, color, color, 255);
        bufferbuilder.addVertex((float) this.getRight(), (float) this.getY() + 3, 0.0F).setColor(color, color, color, 255);
        bufferbuilder.addVertex((float) this.getX() + 1, (float) this.getY() + 3, 0.0F).setColor(color, color, color, 255);
        BufferUploader.drawWithShader(bufferbuilder.buildOrThrow());
        RenderSystem.disableBlend();
        double d0 = this.minecraft.getWindow().getGuiScale();
        RenderSystem.enableScissor((int) ((double) (this.getRowLeft()) * d0), (int) ((double) (this.minecraft.getWindow().getGuiScaledHeight() - this.getBottom()) * d0), (int) ((double) (this.getScrollbarPosition() - 10) * d0), (int) ((double) (this.getBottom() - this.getY() - 4) * d0));
        super.renderWidget(matrixStack, mouseX, mouseY, partialTicks);
        RenderSystem.disableScissor();
    }

    @Override
    protected int getScrollbarPosition() {
        return this.getX() + this.listWidth - 6;
    }

    public void refreshList() {
        this.clearEntries();
        setScrollAmount(0);
        parent.buildSkillList(this::addEntry, mod -> new CategoryEntry(mod, this.parent));
    }

    public class CategoryEntry extends ObjectSelectionList.Entry<CategoryEntry> {
        private final Skill s;
        private final SkillSelectionScreen parent;

        public CategoryEntry(Skill skill, SkillSelectionScreen sss) {
            s = skill;
            parent = sss;
        }

        public Skill getSkill() {
            return s;
        }

        @Override
        public void render(GuiGraphics ms, int entryIdx, int top, int left, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean something, float partialTicks) {
            Component name = s.getDisplayName(null);
            Font font = this.parent.getFontRenderer();
            ms.drawString(font, Language.getInstance().getVisualOrder(FormattedText.composite(font.substrByWidth(name, listWidth))), left + 3, top + 2, 0xffffff);
            RenderSystem.setShaderTexture(0, s.icon());
            float r = s.getColor().getRed() / 255f;
            float g = s.getColor().getGreen() / 255f;
            float b = s.getColor().getBlue() / 255f;
            RenderSystem.setShaderColor(r, g, b, 1);
            ms.blit(s.icon(), left + listWidth - 18, top + 1, 0, 0, 14, 14, 14, 14);
            RenderSystem.setShaderColor(1, 1, 1, 1);
        }

        @Override
        public boolean mouseClicked(double p_mouseClicked_1_, double p_mouseClicked_3_, int p_mouseClicked_5_) {
            parent.setSelectedSkill(this);
            SkillListWidget.this.setSelected(this);
            return false;
        }

        @Override
        public Component getNarration() {
            return s.getDisplayName(null);
        }
    }
}
