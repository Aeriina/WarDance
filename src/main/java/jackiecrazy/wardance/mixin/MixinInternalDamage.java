package jackiecrazy.wardance.mixin;

import jackiecrazy.footwork.capability.resources.CombatData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(Gui.class)
public abstract class MixinInternalDamage {

    @Unique
    private int tempHP;

    @Shadow
    protected abstract void renderHeart(GuiGraphics guiGraphics,
                                        Gui.HeartType heartType,
                                        int x,
                                        int y,
                                        boolean hardcore,
                                        boolean halfHeart,
                                        boolean blinking);

    @Inject(method = "renderHearts", at = @At(value = "INVOKE", ordinal = 3, target = "Lnet/minecraft/client/gui/Gui;renderHeart(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Gui$HeartType;IIZZZ)V"), locals = LocalCapture.CAPTURE_FAILSOFT, require = 0)
    private void wherearewe(GuiGraphics guiGraphics,
                            Player player,
                            int x,
                            int y,
                            int height,
                            int offsetHeartIndex,
                            float maxHealth,
                            int currentHealth,
                            int displayHealth,
                            int absorptionAmount,
                            boolean renderHighlight,
                            CallbackInfo ci,
                            Gui.HeartType gui$hearttype,
                            boolean flag,
                            int i,
                            int j,
                            int k,
                            int l,
                            int i1,
                            int j1,
                            int k1,
                            int l1,
                            int i2,
                            boolean flag1) {
        tempHP = i2;
    }

    @Redirect(method = "renderHearts",
            at = @At(value = "INVOKE", ordinal = 3, target = "Lnet/minecraft/client/gui/Gui;renderHeart(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Gui$HeartType;IIZZZ)V"), require = 0)
    private void internalDamage(Gui instance,
                                GuiGraphics graphics,
                                Gui.HeartType heart,
                                int x,
                                int y,
                                boolean hardcore,
                                boolean halfHeart,
                                boolean blinking) {
        final LocalPlayer p = Minecraft.getInstance().player;
        if (p != null && tempHP > p.getHealth() - CombatData.getCap(p).getRecordedDamage())
            renderHeart(graphics, Gui.HeartType.WITHERED, x, y, hardcore, halfHeart, blinking);
        else renderHeart(graphics, heart, x, y, hardcore, halfHeart, blinking);
    }

}
