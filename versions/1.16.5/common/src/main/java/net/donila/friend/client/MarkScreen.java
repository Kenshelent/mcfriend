/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import net.minecraft.text.TranslatableText;
import net.minecraft.text.LiteralText;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.debug.Отметка;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;

@ClientOnly
public final class MarkScreen
extends Screen {
    private static final int ШИРИНА = 360;
    private static final int ВЫСОТА = 80;
    private final int номер;
    private TextFieldWidget поле;
    private String набрано = "";

    private MarkScreen(int номер) {
        super((Text)new TranslatableText((String)"mcfriend.mark.title"));
        this.номер = номер;
    }

    public static void открыть(MinecraftClient игра) {
        int номер = Отметка.следующая();
        McFriend.LOGGER.info("ОТМЕТКА {} | ==== нажал клавишу, {} ====", номер, игра.fpsDebugString);
        IntegratedServer сервер = игра.getServer();
        if (сервер != null) {
            сервер.execute(() -> Отметка.снимок((MinecraftServer)сервер, номер));
        }
        игра.openScreen((Screen)new MarkScreen(номер));
    }

    protected void init() {
        if (this.поле != null) {
            this.набрано = this.поле.getText();
        }
        int ширина = Math.min(360, this.width - 40);
        int слева = (this.width - ширина) / 2;
        int сверху = this.height / 2 - 40;
        this.поле = new TextFieldWidget(this.textRenderer, слева, сверху, ширина, 80, (Text)new LiteralText(""));
        this.поле.setMaxLength(2000);
        this.поле.setText(this.набрано);
        this.addButton(this.поле);
        this.setFocused(this.поле);
        this.поле.setTextFieldFocused(true);
        this.addButton(new ButtonWidget(this.width / 2 - 60, сверху + 80 + 8, 120, 20, (Text)new TranslatableText((String)"mcfriend.mark.save"), кнопка -> this.onClose()));
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!(keyCode != 257 && keyCode != 335 || Screen.hasShiftDown())) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    public void onClose() {
        Отметка.текст(this.номер, this.поле.getText());
        if (this.client != null && this.client.player != null) {
            this.client.player.sendMessage((Text)new TranslatableText((String)"mcfriend.mark.saved", (Object[])new Object[]{this.номер}), false);
        }
        super.onClose();
    }

    public void render(MatrixStack g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int сверху = this.поле.y;
        List<OrderedText> строки = this.textRenderer.wrapLines((StringVisitable)new TranslatableText((String)"mcfriend.mark.hint"), Math.min(360, this.width - 40));
        int n = строки.size();
        int где = сверху - 8 - n * (9 + 1);
        int n2 = this.width / 2;
        MarkScreen.drawCenteredText(g, this.textRenderer, this.title, n2, где - 9 - 6, 0xFFFFFF);
        for (OrderedText строка : строки) {
            this.textRenderer.drawWithShadow(g, строка, (float)(this.width / 2 - this.textRenderer.getWidth(строка) / 2), (float)где, 0xC0C0C0);
            где += 9 + 1;
        }
    }
}