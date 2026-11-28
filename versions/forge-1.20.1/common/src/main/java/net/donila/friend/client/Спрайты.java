package net.donila.friend.client;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

/**
 * Drawing of the mod's own UI pictures.
 *
 * <p>1.20.1 has no GUI sprite atlas and no per-sprite metadata: a picture is a plain texture
 * file. So the size comes from the texture itself, and drawing the whole picture into a
 * rectangle is a normal blit with that size. The lookup is cached, it happens once per picture.
 *
 * <p><b>Sprite ids vs texture ids.</b> The 1.21 code drew most pictures by <i>sprite id</i>
 * ({@code mcfriend:skills/glow}), and vanilla resolved it into the GUI atlas, i.e. into the file
 * {@code textures/gui/sprites/skills/glow.png}. 1.20.1 has no such atlas, so the same id handed
 * to {@code blit} points at {@code textures/skills/glow.png} — a file that does not exist, which
 * is exactly the magenta picture. {@link #текстура} restores the 1.21 resolution rule.
 */
public final class Спрайты {

    /** Where the GUI sprite atlas of 1.21 kept every sprite. */
    private static final String СПРАЙТЫ = "gui/sprites/";

    private static final Map<ResourceLocation, int[]> РАЗМЕРЫ = new HashMap<>();
    private static final Map<ResourceLocation, ResourceLocation> ТЕКСТУРЫ = new HashMap<>();

    private Спрайты() {
    }

    /**
     * The texture a picture id actually lives in.
     *
     * <p>Order: a real texture first ({@code textures/<path>.png}), then the 1.21 sprite location
     * ({@code textures/gui/sprites/<path>.png}), otherwise the id is returned untouched so a
     * missing picture still shows as missing instead of silently drawing something else.
     */
    public static ResourceLocation текстура(ResourceLocation id) {
        ResourceLocation был = ТЕКСТУРЫ.get(id);
        if (был != null) {
            return был;
        }

        // В 1.20.1 идентификатор для blit/getTexture — это полный путь файла внутри assets:
        // SimpleTexture отдаёт его провайдеру как есть, префикс "textures/" не подставляется.
        ResourceLocation прямое = new ResourceLocation(id.getNamespace(), "textures/" + id.getPath() + ".png");
        ResourceLocation найден;
        if (есть(прямое)) {
            найден = прямое;
        } else if (есть(спрайт(id.getNamespace(), id.getPath()))) {
            найден = спрайт(id.getNamespace(), id.getPath());
        } else if (есть(спрайт("mcfriend", id.getPath()))) {
            // Ванильные спрайты 1.21 (сердца, еда, полоска опыта, кнопки, замок) в 1.20.1
            // отдельными файлами не лежат — их копии едут вместе с модом.
            найден = спрайт("mcfriend", id.getPath());
        } else {
            найден = id;
        }

        ТЕКСТУРЫ.put(id, найден);
        return найден;
    }

    private static ResourceLocation спрайт(String namespace, String path) {
        return new ResourceLocation(namespace, "textures/" + СПРАЙТЫ + path + ".png");
    }

    private static boolean есть(ResourceLocation файл) {
        return Minecraft.getInstance().getResourceManager().getResource(файл).isPresent();
    }

    /** Width and height of the picture file, or {@code null} when it cannot be read. */
    public static int[] размер(ResourceLocation id) {
        int[] был = РАЗМЕРЫ.get(id);
        if (был != null) {
            return был;
        }

        int[] найден = прочитать(текстура(id));
        РАЗМЕРЫ.put(id, найден);
        return найден;
    }

    private static int[] прочитать(ResourceLocation файл) {
        try {
            Resource ресурс = Minecraft.getInstance().getResourceManager().getResource(файл).orElse(null);
            if (ресурс == null) {
                return null;
            }

            try (InputStream поток = ресурс.open(); NativeImage картинка = NativeImage.read(поток)) {
                return new int[]{картинка.getWidth(), картинка.getHeight()};
            }
        } catch (Exception не_вышло) {
            return null;
        }
    }

    /** Draw the whole picture into the rectangle, stretching it to fit. */
    public static void блит(GuiGraphics g, ResourceLocation id, int x, int y, int w, int h) {
        int[] размер = размер(id);
        int ширина = размер == null || размер[0] <= 0 ? w : размер[0];
        int высота = размер == null || размер[1] <= 0 ? h : размер[1];
        g.blit(текстура(id), x, y, w, h, 0.0F, 0.0F, ширина, высота, ширина, высота);
    }

    /** Draw the part {@code (u, v, w, h)} of a {@code tw} × {@code th} picture into the rectangle. */
    public static void блит(GuiGraphics g, ResourceLocation id, int tw, int th, int x, int y, int u, int v, int w, int h) {
        g.blit(текстура(id), x, y, w, h, (float) u, (float) v, w, h, tw <= 0 ? w : tw, th <= 0 ? h : th);
    }
}
