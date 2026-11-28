package net.donila.friend.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.donila.friend.McFriend;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;

/**
 * Blur of the picture behind the mod's own screens.
 *
 * <p>1.21 keeps a ready blur chain inside {@code GameRenderer} and the screen just asks for it.
 * 1.20.1 has no such chain, but it does have the post-processing machinery itself, so the chain
 * ships with the mod (two-direction box blur, three passes each way) and is driven from here.
 * The chain is built once and re-sized together with the window.
 *
 * <p>If the chain cannot be built at all, the blur is simply skipped: a missing cosmetic must
 * never take a screen down.
 */
public final class Размытие {

    private static final ResourceLocation ЦЕПЬ = new ResourceLocation("mcfriend", "shaders/post/blur.json");

    private static PostChain цепь;
    private static int ширина = -1;
    private static int высота = -1;
    private static boolean не_вышло;

    private Размытие() {
    }

    public static void применить(float частичные) {
        Minecraft игра = Minecraft.getInstance();
        RenderTarget цель = игра.getMainRenderTarget();
        if (не_вышло || цель == null) {
            return;
        }

        try {
            if (цепь == null) {
                цепь = new PostChain(игра.getTextureManager(), игра.getResourceManager(), цель, ЦЕПЬ);
                цепь.resize(цель.width, цель.height);
                ширина = цель.width;
                высота = цель.height;
            } else if (ширина != цель.width || высота != цель.height) {
                цепь.resize(цель.width, цель.height);
                ширина = цель.width;
                высота = цель.height;
            }

            цепь.process(частичные);
        } catch (Exception не_смогла) {
            не_вышло = true;
            if (цепь != null) {
                цепь.close();
                цепь = null;
            }

            McFriend.LOGGER.warn("Размытие фона недоступно, экран рисуется без него", не_смогла);
        }
    }
}
