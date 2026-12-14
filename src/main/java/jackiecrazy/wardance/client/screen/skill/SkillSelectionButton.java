package jackiecrazy.wardance.client.screen.skill;

import com.mojang.blaze3d.systems.RenderSystem;
import jackiecrazy.wardance.skill.Skill;
import jackiecrazy.wardance.skill.styles.SkillStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public abstract class SkillSelectionButton extends Button {
    protected SkillSelectionScreen parent;
    protected int index;
    protected boolean isPassive = false;
    protected Skill s;
    protected final ResourceLocation resourceLocation;
    protected final int xTexStart;
    protected final int yTexStart;
    protected final int yDiffTex;
    protected final int textureWidth;
    protected final int textureHeight;

    public SkillSelectionButton(int xIn, int yIn, int widthIn, int heightIn, int xTexStartIn, int yTexStartIn, int yDiffTextIn, ResourceLocation resourceLocationIn, OnPress onPressIn) {
        this(xIn, yIn, widthIn, heightIn, xTexStartIn, yTexStartIn, yDiffTextIn, resourceLocationIn, 256, 256, onPressIn);
    }

    public SkillSelectionButton(int xIn, int yIn, int widthIn, int heightIn, int xTexStartIn, int yTexStartIn, int yDiffTextIn, ResourceLocation resourceLocationIn, int textureWidth, int textureHeight, OnPress onPressIn) {
        super(xIn, yIn, widthIn, heightIn, Component.empty(), onPressIn, DEFAULT_NARRATION);
        this.resourceLocation = resourceLocationIn;
        this.xTexStart = xTexStartIn;
        this.yTexStart = yTexStartIn;
        this.yDiffTex = yDiffTextIn;
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
    }

    public SkillSelectionButton(int xIn, int yIn, int widthIn, int heightIn, int xTexStartIn, int yTexStartIn, int yDiffTextIn, ResourceLocation resourceLocationIn, int textureWidth, int textureHeight, OnPress onPressIn, Tooltip p_94253_, Component p_94254_) {
        super(xIn, yIn, widthIn, heightIn, p_94254_, onPressIn, DEFAULT_NARRATION);
        this.resourceLocation = resourceLocationIn;
        this.xTexStart = xTexStartIn;
        this.yTexStart = yTexStartIn;
        this.yDiffTex = yDiffTextIn;
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
        setTooltip(p_94253_);
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        int yTex = this.yTexStart;
        if (!this.isActive()) {
            yTex += this.yDiffTex * 2;
        } else if (this.isHoveredOrFocused()) {
            yTex += this.yDiffTex;
        }
        RenderSystem.enableDepthTest();
        graphics.blit(this.resourceLocation, this.getX(), this.getY(), (float) this.xTexStart, (float) yTex, this.width, this.height, this.textureWidth, this.textureHeight);
    }

    protected void applySlotTint() {
        if (getParentSelection() != null) {
            if (getParentSelection() == getSkill())//is the skill, highlight
                RenderSystem.setShaderColor(173 / 255f, 216 / 255f, 230 / 255f, 1);
            else {
                final LocalPlayer player = Minecraft.getInstance().player;
                if (!getParentSelection().isEquippableWith(s, player))//hard incompatibility
                    RenderSystem.setShaderColor(220 / 255f, 20 / 255f, 60 / 255f, 1);
                else if (parent.style.getStyle() != null && !parent.style.getStyle().isEquippableWith(s, parent.collectSkills()))
                    RenderSystem.setShaderColor(220 / 255f, 20 / 255f, 60 / 255f, 1);
                else if (!getParentSelection().isCompatibleWith(s, player))//soft incompatibility
                    RenderSystem.setShaderColor(200 / 255f, 160 / 255f, 0 / 255f, 1);
                else if (!isValidSelection())//just can't stick it in for some reason, generally passive/active mixup
                    RenderSystem.setShaderColor(230 / 255f, 110 / 255f, 0 / 255f, 1);
            }
        }
    }


    public Skill getSkill() {
        return s;
    }

    public void setSkill(Skill skill) {
        s = skill;
    }

    Skill getParentSelection() {
        return parent.selectedSkill == null ? null : parent.selectedSkill.getSkill();
    }

    public SkillStyle getStyle() {
        return getSkill() instanceof SkillStyle sss ? sss : null;
    }

    boolean isValidSelection() {
        Skill s = getParentSelection();
        if (s == null) return false;
        if (s.isPassive(Minecraft.getInstance().player) != isPassive) return false;
        if (!parent.isValidInsertion(s))
            return false;
        return true;
    }
}
