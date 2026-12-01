/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.mixin;

import net.donila.friend.platform.ClientOnly;

import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@ClientOnly
@Mixin(value={InGameHud.class})
public interface GuiTexts {
    @Accessor(value="heldItemTooltipFade")
    public int mcfriend$таймерИмени();

    @Accessor(value="currentStack")
    public ItemStack mcfriend$предметИмени();

    @Accessor(value="overlayRemaining")
    public int mcfriend$таймерСтроки();
}

