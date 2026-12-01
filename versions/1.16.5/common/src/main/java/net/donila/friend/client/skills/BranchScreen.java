/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.skills;

import net.donila.friend.platform.ClientOnly;


import net.minecraft.text.LiteralText;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.client.skills.Branches;
import net.donila.friend.client.skills.FightScreen;
import net.donila.friend.client.skills.SkillSounds;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.Vec3f;

@ClientOnly
public class BranchScreen
extends Screen {
    private static final int ШИР = 370;
    private static final int ВЫС = 244;
    private static final int РАМКА = 9;
    private static final int ШАПКА = 40;
    private static final int КОЛ = 70;
    private static final int ШАГ = 46;
    private static final int КАРТ_Ш = 374;
    private static final int КАРТ_В = 253;
    private static final Identifier КРИТ = new Identifier((String)"textures/particle/critical_hit.png");
    private static final Identifier ВЗМАХ = new Identifier((String)"textures/particle/sweep_3.png");
    private static final Identifier ОПЫТ_ФОН = DrawableHelper.GUI_ICONS_TEXTURE;
    private static final Identifier ОПЫТ = DrawableHelper.GUI_ICONS_TEXTURE;
    private final Screen родитель;
    private final Branches.Ветка ветка;
    private static final int ВЫЕЗД = 160;
    private static final int ВОЗВРАТ = 120;
    private static final int ПОДСКАЗКА_МС = 160;
    private static final float РОСТ_ЗНАЧКА = 0.12f;
    private final Map<String, Ход> ход = new HashMap<String, Ход>();
    private Branches.Узел под;
    private long подсказкаС;

    public BranchScreen(Screen родитель, Branches.Ветка ветка) {
        super((Text)new LiteralText((String)ветка.название()));
        this.родитель = родитель;
        this.ветка = ветка;
    }

    public void onClose() {
        this.client.openScreen(this.родитель);
    }

    public boolean isPauseScreen() {
        return false;
    }

    private Branches.Вид вид(Branches.Узел n) {
        if (n.вид() == Branches.Вид.ПУСТО) {
            return Branches.Вид.ПУСТО;
        }
        return OpenSkills.открыт(this.ветка.id(), n.id()) ? Branches.Вид.ЕСТЬ : Branches.Вид.МОЖНО;
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && this.под != null && this.вид(this.под) == Branches.Вид.МОЖНО) {
            if (BoryaProgress.взять(this.под.id())) {
                this.client.getSoundManager().play((SoundInstance)PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, (float)1.0f));
                SkillSounds.звук(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.22, 1.1);
                SkillSounds.звук(SoundEvents.BLOCK_NOTE_BLOCK_CHIME, 0.5, 1.0);
            } else {
                SkillSounds.звук((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_BASS, 0.35, 0.7);
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private static int цх(Branches.Узел n) {
        return 10 + n.ст() * 70 - 35;
    }

    private static int цу(Branches.Узел n) {
        return 72 + n.ряд() * 46;
    }

    private float масштаб() {
        Window окно = this.client.getWindow();
        return (float)((double)FightScreen.пикселейНаТочку(окно, 370, 244) / окно.getScaleFactor());
    }

    private Ход ход(Branches.Узел n) {
        return this.ход.computeIfAbsent(n.id(), id -> new Ход());
    }

    private static double сПерелётом(double t) {
        double c1 = 1.70158;
        double c3 = c1 + 1.0;
        return 1.0 + c3 * Math.pow(t - 1.0, 3.0) + c1 * Math.pow(t - 1.0, 2.0);
    }

    private static double плавно(double t) {
        return t * t * (3.0 - 2.0 * t);
    }

    private static int рост(double v) {
        return v > 0.66 ? 2 : (v > 0.2 ? 1 : 0);
    }

    private void навести(Branches.Узел над, long now) {
        for (Branches.Узел n : this.ветка.узлы()) {
            Ход х = this.ход(n);
            int цель = n == над ? 1 : 0;
            if (х.цель == цель) continue;
            х.цель = цель;
            х.от = х.v;
            х.t0 = now;
            х.идёт = true;
        }
    }

    private void шаг(long now) {
        for (Ход х : this.ход.values()) {
            if (!х.идёт) continue;
            double t = Math.min(1.0, (double)(now - х.t0) / (double)(х.цель == 1 ? 160 : 120));
            х.v = х.цель == 1 ? х.от + (1.0 - х.от) * BranchScreen.сПерелётом(t) : х.от * (1.0 - BranchScreen.плавно(t));
            х.идёт = t < 1.0;
        }
    }

    private Branches.Узел найти(double x, double y) {
        if (this.под != null && Math.hypot(x + 0.5 - (double)BranchScreen.цх(this.под), y + 0.5 - (double)BranchScreen.цу(this.под)) <= 19.0) {
            return this.под;
        }
        for (Branches.Узел n : this.ветка.узлы()) {
            if (!(Math.hypot(x + 0.5 - (double)BranchScreen.цх(n), y + 0.5 - (double)BranchScreen.цу(n)) <= 16.0)) continue;
            return n;
        }
        return null;
    }

    public void render(MatrixStack context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        long now = Util.getMeasuringTimeMs();
        float k = this.масштаб();
        Window окно = this.client.getWindow();
        double gs = окно.getScaleFactor();
        double p = (double)k * gs;
        float x0 = (float)(Math.floor(((double)окно.getFramebufferWidth() - 370.0 * p) / 2.0) / gs);
        float y0 = (float)(Math.floor(((double)окно.getFramebufferHeight() - 244.0 * p) / 2.0 + 3.0 * p) / gs);
        Branches.Узел над = this.найти(((float)mouseX - x0) / k, ((float)mouseY - y0) / k);
        if (над != this.под) {
            this.под = над;
            this.навести(над, now);
            if (над != null) {
                SkillSounds.звук((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_HAT, 0.15, 1.6 * ((double)SkillSounds.разброс() * 0.05 + 1.0));
                this.подсказкаС = now;
            }
        }
        this.шаг(now);
        MatrixStack pose = context;
        pose.push();
        pose.translate(x0, y0, 0.0f);
        pose.scale(k, k, 1.0f);
        RenderSystem.enableBlend();
        RenderSystem.enableTexture();
        this.client.getTextureManager().bindTexture(this.ветка.окно());
        DrawableHelper.drawTexture(context, -2, -7, 0.0f, 0.0f, 374, 253, 374, 253);
        this.связи(context);
        for (Branches.Узел n : this.ветка.узлы()) {
            this.кружок(context, n, BranchScreen.рост(this.ход((Branches.Узел)n).v));
        }
        ArrayList<Branches.Узел> поПорядку = new ArrayList<Branches.Узел>(this.ветка.узлы());
        поПорядку.sort((a, b) -> Double.compare(this.ход((Branches.Узел)a).v, this.ход((Branches.Узел)b).v));
        for (Branches.Узел n : поПорядку) {
            this.значок(context, n, this.ход((Branches.Узел)n).v);
        }
        this.опыт(context);
        if (this.под != null) {
            this.подсказка(context, this.под, now, ((float)this.width - x0) / k);
        }
        pose.pop();
    }

    private void связи(MatrixStack g) {
        for (int r = 0; r < 4; ++r) {
            if (this.ветка.безСвязей().contains(r)) continue;
            Branches.Узел пред = null;
            for (int ст = 1; ст <= 5; ++ст) {
                Branches.Узел n = this.узел(r, ст);
                if (n == null) continue;
                if (пред != null) {
                    int x1 = BranchScreen.цх(пред);
                    int x2 = BranchScreen.цх(n);
                    int y = BranchScreen.цу(n);
                    boolean вкл = this.вид(пред) == Branches.Вид.ЕСТЬ && this.вид(n) == Branches.Вид.ЕСТЬ;
                    fill(g, x1 - 1, y - 1, x2 + 2, y + 2, -956301312);
                    fill(g, x1, y, x2 + 1, y + 1, вкл ? -1 : -8224120);
                }
                пред = n;
            }
        }
    }

    private Branches.Узел узел(int ряд, int ст) {
        for (Branches.Узел n : this.ветка.узлы()) {
            if (n.ряд() != ряд || n.ст() != ст) continue;
            return n;
        }
        return null;
    }

    private void кружок(MatrixStack g, Branches.Узел n, int рост) {
        int cx = BranchScreen.цх(n);
        int cy = BranchScreen.цу(n);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        SkillArt.спрайт(g, McFriend.id("skills/branch_shadow"), cx - 26, cy - 24, 52, 52);
        Branches.Вид в = this.вид(n);
        if (в == Branches.Вид.ЕСТЬ) {
            SkillArt.спрайт(g, McFriend.id("skills/branch_gold_" + рост), cx - 24, cy - 24, 48, 48);
        }
        SkillArt.спрайт(g, McFriend.id(в == Branches.Вид.ПУСТО ? "skills/branch_empty_" + рост : "skills/borya_3_" + рост), cx - 24, cy - 24, 48, 48);
    }

    private void значок(MatrixStack g, Branches.Узел n, double f) {
        boolean веер;
        if (n.вид() == Branches.Вид.ПУСТО) {
            drawStringWithShadow(g, this.textRenderer, "?", BranchScreen.цх(n) - 2, BranchScreen.цу(n) - 4, 0x9A9A9A);
            return;
        }
        float cx = (float)BranchScreen.цх(n) + n.sx();
        float cy = (float)BranchScreen.цу(n) + n.sy() - (float)Math.max(0.0, f);
        float к = 1.0f + 0.12f * (float)f;
        float кт = 1.0f + 0.04f * (float)f;
        float сдв = 2.0f + (float)Math.max(0.0, f);
        float ал = (float)Math.min(1.0, Math.max(0.0, f * 4.0));
        float тень = 0.6f - 0.1f * (float)Math.max(0.0, f);
        boolean bl = веер = !n.веер().isEmpty() && f > 0.001;
        if (веер) {
            for (Branches.Веер в : n.веер()) {
                this.предмет(g, в.что(), cx + сдв, cy + сдв, кт, в.угол() * (float)f, n.рукX(), n.рукY(), 0.0f, 0.0f, 0.0f, 0.0f, ал * тень);
            }
        }
        this.предмет(g, n.значок(), cx + сдв, cy + сдв, кт, 0.0f, n.рукX(), n.рукY(), 1.0f, 0.0f, 0.0f, 0.0f, тень);
        if (веер) {
            for (Branches.Веер в : n.веер()) {
                this.предмет(g, в.что(), cx, cy, к, в.угол() * (float)f, n.рукX(), n.рукY(), 2.0f, 1.0f, 1.0f, 1.0f, ал);
            }
        }
        if (n.знак() == Branches.Знак.ВЗМАХ) {
            this.поверх(g, ВЗМАХ, cx, cy, к, 0, 0, 16, 32, 3.0f, 0.75f);
        }
        this.предмет(g, n.значок(), cx, cy, к, 0.0f, n.рукX(), n.рукY(), 4.0f, 1.0f, 1.0f, 1.0f, 1.0f);
        if (n.знак() == Branches.Знак.КРИТ) {
            this.поверх(g, КРИТ, cx, cy, к, 8, 0, 8, 8, 400.0f, 1.0f);
        }
    }

    private void предмет(MatrixStack g, ItemStack s, float x, float y, float мас, float угол, float px, float py, float z, float r, float gg, float b, float a) {
        MatrixStack pose = g;
        pose.push();
        pose.translate(x + px * мас, y + py * мас, z);
        if (угол != 0.0f) {
            pose.multiply(Vec3f.POSITIVE_Z.getDegreesQuaternion(угол));
        }
        pose.translate(-16.0f * мас - px * мас, -16.0f * мас - py * мас, 0.0f);
        pose.scale(2.0f * мас, 2.0f * мас, 1.0f);
        RenderSystem.color4f((float)r, (float)gg, (float)b, (float)a);
        RenderSystem.pushMatrix();
        RenderSystem.multMatrix(pose.peek().getModel());
        this.itemRenderer.renderGuiItemIcon(s, 0, 0);
        this.itemRenderer.renderGuiItemOverlay(this.textRenderer, s, 0, 0, null);
        RenderSystem.popMatrix();
        RenderSystem.color4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        pose.pop();
    }

    private void поверх(MatrixStack g, Identifier tex, float x, float y, float мас, int u, int v, int размер, int текстура, float z, float a) {
        MatrixStack pose = g;
        pose.push();
        pose.translate(x - 16.0f * мас, y - 16.0f * мас, z);
        pose.scale(2.0f * мас, 2.0f * мас, 1.0f);
        RenderSystem.enableBlend();
        RenderSystem.enableTexture();
        this.client.getTextureManager().bindTexture(tex);
        RenderSystem.color4f((float)1.0f, (float)1.0f, (float)1.0f, (float)a);
        DrawableHelper.drawTexture(g, u, v, размер, размер, 0.0f, 0.0f, текстура, текстура, текстура, текстура);
        RenderSystem.color4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        pose.pop();
    }

    private void опыт(MatrixStack g) {
        int очки;
        int ox = 185;
        int oy = 40;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableTexture();
        this.client.getTextureManager().bindTexture(ОПЫТ_ФОН);
        this.drawTexture(g, ox - 91, oy, 0, 64, 182, 5);
        int пw = (int)Math.floor(182.0f * BoryaProgress.доля());
        if (пw > 0) {
            DrawableHelper.drawTexture(g, ox - 91, oy, 0, 0.0f, 69.0f, пw, 5, 256, 256);
        }
        if ((очки = BoryaProgress.очки()) > 0) {
            String тк = "Очки: " + очки;
            drawStringWithShadow(g, this.textRenderer, тк, 353 - this.textRenderer.getWidth(тк), oy - 2, 8453920);
        }
        String ур = String.valueOf(BoryaProgress.заработано());
        int ux = ox - this.textRenderer.getWidth(ур) / 2 + 1;
        int uy = oy - 9;
        this.textRenderer.draw(g,  ур, ux + 1, uy, 0);
        this.textRenderer.draw(g,  ур, ux - 1, uy, 0);
        this.textRenderer.draw(g,  ур, ux, uy + 1, 0);
        this.textRenderer.draw(g,  ур, ux, uy - 1, 0);
        this.textRenderer.draw(g,  ур, ux, uy, 8453920);
    }

    private String предыдущий(Branches.Узел n) {
        Branches.Узел пред = this.узел(n.ряд(), n.ст() - 1);
        return пред == null ? "" : пред.имя().toLowerCase(Locale.ROOT);
    }

    private List<FightScreen.Строка> строки(Branches.Узел n) {
        FightScreen.Строка как;
        if (n.вид() == Branches.Вид.ПУСТО) {
            return List.of(new FightScreen.Строка(this.ветка.ряды().get(n.ряд()) + " — ступень " + n.ст(), 0xFFFFFF), new FightScreen.Строка("Что здесь будет — решим.", 0xAAAAAA));
        }
        if (this.вид(n) == Branches.Вид.ЕСТЬ) {
            как = new FightScreen.Строка("Взято", 0x55FF55);
        } else if (!BoryaProgress.доступен(n.id())) {
            как = new FightScreen.Строка("Сначала: " + this.предыдущий(n), 0x8A8A8A);
        } else {
            как = new FightScreen.Строка("Можно взять — нужно очко", 0xFFAA00);
            как.хвост = "твое";
            как.хвост2 = ". Нагибайся";
        }
        ArrayList<FightScreen.Строка> стр = new ArrayList<FightScreen.Строка>(List.of(new FightScreen.Строка(n.имя(), 0xFFFFFF), new FightScreen.Строка(n.что(), 0xAAAAAA)));
        if (Branches.ЗАБАГОВАНЫ.contains(n.id())) {
            стр.add(new FightScreen.Строка("Пока очень забаговано", 0xFF5555));
        }
        if (!n.место()) {
            стр.add(new FightScreen.Строка("Место в древе — не решено", 0x8A8A8A));
        }
        стр.add(как);
        return стр;
    }

    private void подсказка(MatrixStack g, Branches.Узел n, long now, float справа) {
        List<FightScreen.Строка> строки = this.строки(n);
        double τ = (double)(now - this.подсказкаС) - 6000.0;
        for (FightScreen.Строка строка : строки) {
            if (строка.хвост == null) continue;
            строка.шире = FightScreen.зажать(τ / 300.0, 0.0, 1.0);
            строка.хвостА = BranchScreen.плавно(FightScreen.зажать((τ - 300.0) / 2500.0, 0.0, 1.0));
            double τ2 = τ - 7800.0;
            строка.шире2 = FightScreen.зажать(τ2 / 300.0, 0.0, 1.0);
            строка.хвост2А = BranchScreen.плавно(FightScreen.зажать((τ2 - 300.0) / 2500.0, 0.0, 1.0));
        }
        int w = 0;
        for (FightScreen.Строка s : строки) {
            w = Math.max(w, this.ширина(s));
        }
        int n2 = строки.size() == 1 ? 8 : строки.size() * 10;
        int cx = BranchScreen.цх(n);
        int cy = BranchScreen.цу(n);
        int ay = cy - 12;
        boolean вправо = (float)(cx + 12 + w + 8) <= справа;
        int ox = вправо ? cx + 12 : cx - 12;
        int x = вправо ? ox + 4 : ox - w - 4;
        int y = ay - n2 - 4;
        double p = Math.min(1.0, (double)(now - this.подсказкаС) / 160.0);
        double м = Math.max(0.0, BranchScreen.сПерелётом(p));
        if (м < 0.01) {
            return;
        }
        MatrixStack pose = g;
        pose.push();
        pose.translate((float)ox, (float)ay, 400.0f);
        pose.scale((float)м, (float)м, 1.0f);
        pose.translate((float)(-ox), (float)(-ay), 0.0f);
        FightScreen.фонПодсказки(g, x, y, w, n2);
        int yy = y;
        for (int i = 0; i < строки.size(); ++i) {
            FightScreen.Строка s = строки.get(i);
            int c = 0xFF000000 | s.c;
            drawStringWithShadow(g, this.textRenderer, s.t, x, yy, c);
            if (s.хвост != null) {
                this.текст(g, s.хвост, x + this.textRenderer.getWidth(s.t) + 4, yy, FightScreen.сАльфой(c, s.хвостА));
            }
            if (s.хвост2 != null && s.хвост2А > 0.0) {
                int x2 = x + this.textRenderer.getWidth(s.t) + 4 + this.textRenderer.getWidth(s.хвост);
                this.текст(g, s.хвост2, x2, yy, FightScreen.сАльфой(c, s.хвост2А));
                RenderSystem.color4f((float)1.0f, (float)1.0f, (float)1.0f, (float)((float)s.хвост2А));
                FightScreen.картинка(g, FightScreen.ТРОЛЛЬ, x2 + this.textRenderer.getWidth(s.хвост2) + 4, (double)(yy + 4) - 6.0, FightScreen.КАРТИНКА_Ш, 12.0, 0, 0, 68, 64, 68, 64);
                RenderSystem.color4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            }
            yy += 10 + (i == 0 ? 2 : 0);
        }
        pose.pop();
    }

    private int ширина(FightScreen.Строка s) {
        int w = this.textRenderer.getWidth(s.t);
        if (s.хвост != null && s.шире > 0.0) {
            w += (int)Math.round((double)(4 + this.textRenderer.getWidth(s.хвост)) * s.шире);
        }
        if (s.хвост2 != null && s.шире2 > 0.0) {
            w += (int)Math.round((double)(this.textRenderer.getWidth(s.хвост2) + 4 + FightScreen.КАРТИНКА_Ш) * s.шире2);
        }
        return w;
    }

    private void текст(MatrixStack g, String s, int x, int y, int argb) {
        if (argb >>> 24 >= 4) {
            drawStringWithShadow(g, this.textRenderer, s, x, y, argb);
        }
    }

    @ClientOnly
    private static final class Ход {
        int цель;
        double от;
        double v;
        long t0 = -1L;
        boolean идёт;

        private Ход() {
        }
    }
}

