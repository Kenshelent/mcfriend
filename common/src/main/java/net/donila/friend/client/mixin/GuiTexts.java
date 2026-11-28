package net.donila.friend.client.mixin;

import net.donila.friend.platform.ClientOnly;

import net.minecraft.client.gui.Gui;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@ClientOnly
@Mixin(Gui.class)
public interface GuiTexts {
    @Accessor("toolHighlightTimer")
    int mcfriend$таймерИмени();

    @Accessor("lastToolHighlight")
    ItemStack mcfriend$предметИмени();

    @Accessor("overlayMessageTime")
    int mcfriend$таймерСтроки();
}
