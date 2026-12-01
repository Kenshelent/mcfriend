/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import net.donila.friend.entity.BoryaBag;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

@ClientOnly
public final class BoryaBagScreen
extends HandledScreen<BoryaBag> {
    private static final Identifier СУНДУК = new Identifier((String)"textures/gui/container/generic_54.png");
    private static final String ПОДПИСЬ = "в руке";
    private static final String БРОНЯ = "броня";
    private static final int ВЛЕВО = 12;
    private static final int ВВЕРХ = 18;
    private static final int ВПРАВО = 28;
    private static final int ВНИЗ = 107;

    public BoryaBagScreen(BoryaBag menu, PlayerInventory твой, Text title) {
        super(menu, твой, title);
        this.backgroundHeight = 204;
        this.playerInventoryTitleY = this.backgroundHeight - 94;
    }

    public void render(MatrixStack g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        this.drawMouseoverTooltip(g, mouseX, mouseY);
    }

    protected void drawBackground(MatrixStack g, float delta, int mouseX, int mouseY) {
        int x = (this.width - this.backgroundWidth) / 2;
        int y = (this.height - this.backgroundHeight) / 2;
        int рядов = 5;
        this.drawTexture(g, x, y, 0, 0, this.backgroundWidth, рядов * 18 + 17);
        this.drawTexture(g, x, y + рядов * 18 + 17, 0, 126, this.backgroundWidth, 96);
        BoryaBagScreen.fill(g, x + 7 + 144, y + 17 + 54, x + 7 + 162, y + 17 + 72, -3750202);
        int sx = x + -30;
        int sy = y + 18;
        int л = sx - 12;
        int в = sy - 18;
        int п = sx + 28;
        int н = sy + 107;
        BoryaBagScreen.fill(g, л, в, п, н, -16777216);
        BoryaBagScreen.fill(g, л + 1, в + 1, п - 1, н - 1, -3750202);
        BoryaBagScreen.fill(g, л + 1, в + 1, п - 2, в + 2, -1);
        BoryaBagScreen.fill(g, л + 1, в + 1, л + 2, н - 2, -1);
        BoryaBagScreen.fill(g, л + 2, н - 2, п - 1, н - 1, -11184811);
        BoryaBagScreen.fill(g, п - 2, в + 2, п - 1, н - 1, -11184811);
        this.drawTexture(g, sx - 1, sy - 1, 7, 17, 18, 18);
        for (int i = 0; i < 4; ++i) {
            this.drawTexture(g, sx - 1, y + 48 + i * 18 - 1, 7, 17, 18, 18);
        }
    }

    protected void drawForeground(MatrixStack g, int mouseX, int mouseY) {
        super.drawForeground(g, mouseX, mouseY);
        int ширина = this.textRenderer.getWidth(ПОДПИСЬ);
        this.textRenderer.draw(g, ПОДПИСЬ, (float)(-22 - ширина / 2), 7.0f, -12566464);
        ширина = this.textRenderer.getWidth(БРОНЯ);
        this.textRenderer.draw(g, БРОНЯ, (float)(-22 - ширина / 2), 38.0f, -12566464);
    }

    protected boolean isClickOutsideBounds(double mouseX, double mouseY, int left, int top, int button) {
        int sx = left + -30;
        int sy = top + 18;
        boolean наПлашке = mouseX >= (double)(sx - 12) && mouseX < (double)(sx + 28) && mouseY >= (double)(sy - 18) && mouseY < (double)(sy + 107);
        return !наПлашке && super.isClickOutsideBounds(mouseX, mouseY, left, top, button);
    }
}