/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.face;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import net.donila.friend.McFriend;

public final class Trick {
    public static final int НЕТ = 0;
    public static final int СТРЕЛЬНУТЬ = 1;
    public static final int ОПУСТИТЬ = 2;
    public static final int ПРИЩУР = 3;
    public static final int КОШАЧИЙ = 4;
    public static final int УДАР = 5;
    public static final int УДИВЛЕНИЕ = 6;
    public static final int СИЛЬНЫЙ_ПРИЩУР = 7;
    public static final int ВОПРОС = 8;
    public static final int РАДОСТЬ = 9;
    public static final int НЕ_ИСПУГАЛСЯ = 10;
    public static final int ЗЛОСТЬ = 11;
    public static final int ГРУСТЬ = 12;
    public static final int ОБИДА = 13;
    public static final int НЕДОВОЛЬНЫЙ = 14;
    public static final int НАСТОРОЖЕННЫЙ = 15;
    public static final int СТРАХ = 16;
    public static final int ОХОТА = 17;
    public static final int СЛУЧАЙНЫХ = 4;
    public static final int ВСЕГО = 17;
    public static final int СВОИ_С = 18;
    private static final float СВОЁ_ВЫЕЗД = 0.15f;
    private static final float СВОЁ_ВОЗВРАТ = 0.45f;
    public static final String[] ИМЕНА = new String[]{"—", "стрельнуть глазами", "опустить взгляд", "прищуриться", "кошачий взгляд", "испуг от удара", "удивление", "сильный прищур", "вопрос", "радость", "не испугался", "злость", "грусть", "обида", "недовольный", "настороженный", "страх", "охотничий"};
    private static final float[] ВЫЕЗД = new float[]{0.0f, 0.09f, 0.15f, 0.12f, 0.2f, 0.0f, 0.12f, 0.25f, 0.12f, 0.2f, 0.25f, 0.15f, 0.25f, 0.15f, 0.3f, 0.15f, 0.12f, 0.15f};
    private static final float[] ВОЗВРАТ = new float[]{0.0f, 0.13f, 0.22f, 0.18f, 0.3f, 0.0f, 0.45f, 0.35f, 0.35f, 0.45f, 0.45f, 0.45f, 0.45f, 0.45f, 5.0f, 0.45f, 0.45f, 0.45f};
    private static final float[] ДЕРЖ_ДОЛЯ = new float[]{0.0f, 0.45f, 1.2f, 1.0f, 1.6f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f};
    private static final float[][] ЛИЦО = new float[][]{{8.7f, 0.0f, 14.0f, -1.1f, 22.0f, -10.0f, 12.0f, 4.0f, 1.0f, 0.0f}, {4.0f, 0.0f, 29.0f, -1.0f, 4.0f, 0.0f, 29.0f, 1.0f, 0.917f, 6.0f}, {12.0f, 0.0f, 18.0f, 0.0f, 12.0f, 0.0f, 18.0f, 0.0f, 1.0f, 0.0f}, {44.0f, 24.0f, 12.0f, -6.0f, 44.0f, -24.0f, 12.0f, 6.0f, 0.74242425f, -17.0f}, {18.8f, -8.2f, 10.0f, 0.0f, 18.8f, 8.2f, 10.0f, 0.0f, 0.945f, -35.0f}, {34.0f, 14.0f, 28.0f, -6.0f, 34.0f, -14.0f, 28.0f, 6.0f, 0.84f, -10.0f}, {44.3f, 8.4f, 14.0f, -2.0f, 44.3f, -8.4f, 14.0f, 2.0f, 0.93f, 0.0f}, {13.0f, 9.0f, 11.0f, -1.5f, 13.0f, -9.0f, 11.0f, 1.5f, 0.9f, 0.0f}, {-2.0f, 1.2f, -2.0f, 0.0f, -2.0f, -1.2f, -2.0f, 0.0f, 0.759f, -1.1f}, {-10.0f, 0.0f, -2.0f, 0.0f, -10.0f, 0.0f, -2.0f, 0.0f, 1.3f, 1.0f}};
    private static final float СТРАХ_ЩЕЛЬ = 0.781f;
    private static final float ОХОТА_ЩЕЛЬ = 1.025f;
    private static final float ОХОТА_ВЕРХ_ОТ = -10.0f;
    private static final float ОХОТА_ВЕРХ_ДО = 20.0f;
    private static final float ИСПУГ_НАКЛОН = 1.2f;
    private static final float ИСПУГ_ЗРАЧОК = 0.628f;
    private static final float ИСПУГ_ВВЕРХ = -1.1f;
    private static final float РАЗМАХ = 1.5f;
    public static final int ЧИСЕЛ = 12;
    public static final float ШИРЕ = 0.35f;
    private static final float У_ЗАКРЫТЬ = 0.05f;
    private static final float У_ЗАКРЫТО = 0.03f;
    private static final float У_РАСПАХНУТЬ = 0.09f;
    private static final float У_ВЕРНУТЬ_ПО_УМОЛЧАНИЮ = 3.0f;
    private static final float У_ВЕРНУТЬ_ПОЛ = 0.05f;
    private static final float У_РАСПАХ = -2.0f;
    private static final float ПРИЩУР_ДОЛЯ = 0.6f;
    private static final float СИЛЬНЫЙ_ПРИЩУР_ДОЛЯ = 0.2f;
    private static final float ПРИЩУР_ВЕРХУ = 0.6f;
    public static final float ЩЕЛЬ_Ш = 28.0f;
    public static final float ЩЕЛЬ_В = 293.0f;
    static final float ЩЕЛЬ_НЕ_УЖЕ = 20.0f;

    private Trick() {
    }

    public static int всего() {
        return 17 + Свои.ВСЕ.size();
    }

    public static Integer свой(String имя) {
        String и = имя == null ? "" : имя.trim().toLowerCase(Locale.ROOT);
        for (int к = 0; к < Свои.ВСЕ.size(); ++к) {
            if (!Свои.ВСЕ.get(к).имя().equals(и)) continue;
            return 18 + к;
        }
        return null;
    }

    public static String имя(int какая) {
        int i = Math.abs(какая);
        if (i < ИМЕНА.length) {
            return ИМЕНА[i];
        }
        return i <= Trick.всего() ? Свои.ВСЕ.get(i - 18).имя() : "выходка " + какая;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static List<Своё> прочитатьСвои() {
        ArrayList<Своё> свои = new ArrayList<Своё>();
        String файл = "assets/mcfriend/faces.json";
        try (InputStream in = Trick.class.getClassLoader().getResourceAsStream(файл);){
            if (in == null) {
                List<Своё> list = List.of();
                return list;
            }
            JsonObject всё = new JsonParser().parse((Reader)new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            HashSet<String> были = new HashSet<String>(List.of(ИМЕНА));
            for (JsonElement э : всё.getAsJsonArray("лица")) {
                try {
                    JsonObject л = э.getAsJsonObject();
                    String имя = л.get("имя").getAsString().trim().toLowerCase(Locale.ROOT);
                    JsonObject ч = л.getAsJsonObject("ч");
                    if (имя.isEmpty() || !были.add(имя)) {
                        McFriend.LOGGER.warn("Лица: «{}» — пустое имя или уже есть, пропускаю", имя);
                        continue;
                    }
                    свои.add(new Своё(имя, new float[]{Trick.веко(ч, "лвв"), Trick.наклон(ч, "лвн"), Trick.веко(ч, "лнв"), Trick.наклон(ч, "лнн"), Trick.веко(ч, "пвв"), Trick.наклон(ч, "пвн"), Trick.веко(ч, "пнв"), Trick.наклон(ч, "пнн"), Math.max(40.0f, Math.min(150.0f, Trick.число(ч, "размер", 100.0f))) / 100.0f, Math.max(-130.0f, Math.min(130.0f, Trick.число(ч, "зу", 0.0f)))}));
                }
                catch (RuntimeException беда) {
                    McFriend.LOGGER.warn("Лица: запись {} не разобрал — {}", э, беда.toString());
                }
            }
            McFriend.LOGGER.info("Лица: своих {} из {}", свои.size(), файл);
            return List.copyOf(свои);
        }
        catch (Exception беда) {
            McFriend.LOGGER.warn("Лица: {} не прочитался — {}", файл, беда.toString());
        }
        return List.copyOf(свои);
    }

    private static float число(JsonObject ч, String ключ, float нет) {
        return ч.has(ключ) ? ч.get(ключ).getAsFloat() : нет;
    }

    private static float веко(JsonObject ч, String ключ) {
        return Math.max(-10.0f, Math.min(100.0f, Trick.число(ч, ключ, 0.0f)));
    }

    private static float наклон(JsonObject ч, String ключ) {
        return Math.max(-35.0f, Math.min(35.0f, Trick.число(ч, ключ, 0.0f)));
    }

    private static float выезд(int i) {
        return i <= 17 ? ВЫЕЗД[i] : 0.15f;
    }

    private static float возврат(int i) {
        return i <= 17 ? ВОЗВРАТ[i] : 0.45f;
    }

    private static float держДоля(int i) {
        return i <= 17 ? ДЕРЖ_ДОЛЯ[i] : 1.0f;
    }

    public static float сменаЗа(int какая) {
        int i = Math.abs(какая);
        if (i <= 0 || i > Trick.всего()) {
            return 0.2f;
        }
        return i == 5 ? 0.08f : Math.max(0.05f, Trick.выезд(i));
    }

    public static float испугИграет(float держит) {
        return 0.17f + Math.max(0.0f, держит) * ДЕРЖ_ДОЛЯ[5];
    }

    public static float длится(int какая, float держит) {
        return Trick.длится(какая, держит, 3.0f);
    }

    public static float длится(int какая, float держит, float вернутьЗа) {
        int i = Math.abs(какая);
        if (i <= 0 || i > Trick.всего()) {
            return 0.0f;
        }
        if (i == 5) {
            return 0.17f + Math.max(0.0f, держит) * Trick.держДоля(i) + Math.max(0.05f, вернутьЗа);
        }
        return Trick.выезд(i) + Math.max(0.0f, держит) * Trick.держДоля(i) + Trick.возврат(i);
    }

    public static float держатьДо(int какая, float прошло) {
        int i = Math.abs(какая);
        if (i <= 0 || i > Trick.всего() || Trick.держДоля(i) <= 0.0f) {
            return 0.0f;
        }
        float выезд = i == 5 ? 0.17f : Trick.выезд(i);
        return Math.max(0.0f, (прошло - выезд) / Trick.держДоля(i));
    }

    public static float держатьЕщё(int какая, float прошло, float ещё) {
        int i = Math.abs(какая);
        if (i <= 0 || i > Trick.всего() || Trick.держДоля(i) <= 0.0f) {
            return 0.0f;
        }
        float выезд = i == 5 ? 0.17f : Trick.выезд(i);
        return Math.max(0.0f, (прошло - выезд + ещё) / Trick.держДоля(i));
    }

    public static boolean возвращается(int какая, float прошло, float держит) {
        int i = Math.abs(какая);
        if (i <= 0 || i > Trick.всего()) {
            return false;
        }
        float выезд = i == 5 ? 0.17f : Trick.выезд(i);
        return прошло >= выезд + Math.max(0.0f, держит) * Trick.держДоля(i);
    }

    public static float[] шаг(int какая, float прошло, float держит, float базаВерх, float базаНиз) {
        return Trick.шаг(какая, прошло, держит, базаВерх, базаНиз, 3.0f);
    }

    public static float[] шаг(int какая, float прошло, float держит, float базаВерх, float базаНиз, float вернутьЗа) {
        return Trick.шаг(какая, прошло, держит, new float[]{базаВерх, 0.0f, базаНиз, 0.0f, базаВерх, 0.0f, базаНиз, 0.0f}, вернутьЗа);
    }

    public static float[] шаг(int какая, float прошло, float держит, float[] веки, float вернутьЗа) {
        return Trick.шаг(какая, прошло, держит, веки, вернутьЗа, 0.0f);
    }

    public static float[] шаг(int какая, float прошло, float держит, float[] веки, float вернутьЗа, float сонные) {
        return Trick.шаг(какая, прошло, держит, веки, вернутьЗа, сонные, 0.0f);
    }

    public static float[] шаг(int какая, float прошло, float держит, float[] веки, float вернутьЗа, float сонные, float сила) {
        int i = Math.abs(какая);
        if (i <= 0 || i > Trick.всего() || прошло < 0.0f || прошло >= Trick.длится(какая, держит, вернутьЗа)) {
            return null;
        }
        if (i >= 8) {
            return Trick.лицо(i, Trick.доля(какая, прошло, держит), веки, сонные, сила);
        }
        float базаВерх = Math.max(веки[0], веки[4]);
        float базаНиз = Math.max(веки[2], веки[6]);
        float[] шесть = i == 5 ? Trick.испуг(прошло, держит, базаВерх, базаНиз, вернутьЗа) : Trick.дельта(какая, Trick.доля(какая, прошло, держит), базаВерх, базаНиз);
        float[] из = new float[12];
        System.arraycopy(шесть, 0, из, 0, шесть.length);
        из[6] = шесть[2];
        из[7] = шесть[3];
        if (i == 5) {
            float д = шесть[4];
            из[8] = (1.2f - веки[1]) * д;
            из[10] = (-1.2f - веки[5]) * д;
            из[5] = -1.0628572f * д;
            из[1] = -0.73333335f * д;
        }
        return из;
    }

    private static float[] лицо(int i, float доля, float[] веки, float сонные, float сила) {
        float[] из = new float[12];
        if (доля <= 0.0f) {
            return из;
        }
        float[] к = i > 17 ? Свои.ВСЕ.get(i - 18).ч() : ЛИЦО[i - 8];
        float верхКартинкиЛ = к[0];
        float верхКартинкиП = к[4];
        if (i == 17) {
            верхКартинкиП = верхКартинкиЛ = -10.0f + 30.0f * Math.max(0.0f, Math.min(1.0f, сила));
        }
        float верхЛ = Trick.сонныйВерх(верхКартинкиЛ, к[2], сонные);
        float верхП = Trick.сонныйВерх(верхКартинкиП, к[6], сонные);
        из[2] = (верхЛ - веки[0]) * доля;
        из[8] = (к[1] - веки[1]) * доля;
        из[3] = (к[2] - веки[2]) * доля;
        из[9] = (к[3] - веки[3]) * доля;
        из[6] = (верхП - веки[4]) * доля;
        из[10] = (к[5] - веки[5]) * доля;
        из[7] = (к[6] - веки[6]) * доля;
        из[11] = (к[7] - веки[7]) * доля;
        из[5] = (к[8] - 1.0f) / 0.35f * доля;
        из[1] = к[9] / 1.5f * доля;
        if (i == 16) {
            из[4] = 0.781f * доля;
        }
        if (i == 17) {
            из[4] = 1.025f * доля;
        }
        return из;
    }

    static float сонныйВерх(float верх, float низ, float сонные) {
        return Math.max(верх, Math.min(верх + сонные, 100.0f - низ - 20.0f));
    }

    private static float[] испуг(float прошло, float держит, float базаВерх, float базаНиз, float вернутьЗа) {
        float вернуть = Math.max(0.05f, вернутьЗа);
        float[] из = new float[6];
        float т1 = 0.05f;
        float т2 = т1 + 0.03f;
        float т3 = т2 + 0.09f;
        float т4 = т3 + Math.max(0.0f, держит) * ДЕРЖ_ДОЛЯ[5];
        float сомкнуть = 102.0f - базаНиз - базаВерх;
        float распахВерх = -2.0f - базаВерх;
        float распахНиз = -2.0f - базаНиз;
        if (прошло < т1) {
            из[2] = Trick.сглад(прошло / 0.05f) * сомкнуть;
        } else if (прошло < т2) {
            из[2] = сомкнуть;
        } else if (прошло < т3) {
            float д = Trick.сглад((прошло - т2) / 0.09f);
            из[2] = сомкнуть + (распахВерх - сомкнуть) * д;
            из[3] = распахНиз * д;
            из[4] = д;
        } else if (прошло < т4) {
            из[2] = распахВерх;
            из[3] = распахНиз;
            из[4] = 1.0f;
        } else {
            float д = Trick.сглад(1.0f - (прошло - т4) / вернуть);
            из[2] = распахВерх * д;
            из[3] = распахНиз * д;
            из[4] = д;
        }
        return из;
    }

    public static float доля(int какая, float прошло, float держит) {
        int i = Math.abs(какая);
        if (i <= 0 || i > Trick.всего() || прошло < 0.0f) {
            return -1.0f;
        }
        float д1 = Trick.выезд(i);
        float д2 = д1 + Math.max(0.0f, держит) * Trick.держДоля(i);
        float д3 = д2 + Trick.возврат(i);
        if (прошло >= д3) {
            return -1.0f;
        }
        if (прошло < д1) {
            return Trick.сглад(прошло / д1);
        }
        if (прошло < д2) {
            return 1.0f;
        }
        return Trick.сглад(1.0f - (прошло - д2) / Trick.возврат(i));
    }

    public static float[] дельта(int какая, float доля, float базаВерх, float базаНиз) {
        float[] из = new float[6];
        if (доля <= 0.0f) {
            return из;
        }
        float сторона = какая < 0 ? -1.0f : 1.0f;
        switch (Math.abs(какая)) {
            case 1: {
                из[0] = доля * 26.0f * сторона;
                break;
            }
            case 2: {
                из[1] = -доля * 38.0f;
                из[2] = доля * 10.0f;
                break;
            }
            case 3: {
                float убрать = Math.max(0.0f, 100.0f - базаВерх - базаНиз) * 0.39999998f * доля;
                из[2] = убрать * 0.6f;
                из[3] = убрать * 0.39999998f;
                break;
            }
            case 7: {
                float убрать = Math.max(0.0f, 100.0f - базаВерх - базаНиз) * 0.8f * доля;
                из[2] = убрать * 0.6f;
                из[3] = убрать * 0.39999998f;
                break;
            }
            case 4: {
                из[4] = доля;
                break;
            }
            case 6: {
                из[2] = (-2.0f - базаВерх) * доля;
                из[3] = (-2.0f - базаНиз) * доля;
                из[5] = доля;
                break;
            }
        }
        return из;
    }

    public static int выбрать(double ровное, float[] веса) {
        float всего = 0.0f;
        for (int i = 0; i < 4 && i < веса.length; ++i) {
            всего += Math.max(0.0f, веса[i]);
        }
        if (всего <= 0.0f) {
            return 0;
        }
        double к = ровное * (double)всего;
        for (int i = 0; i < 4 && i < веса.length; ++i) {
            if (!((к -= (double)Math.max(0.0f, веса[i])) <= 0.0)) continue;
            return i + 1;
        }
        return 4;
    }

    private static float сглад(float x) {
        x = Math.max(0.0f, Math.min(1.0f, x));
        return x * x * (3.0f - 2.0f * x);
    }

    private static final class Свои {
        static final List<Своё> ВСЕ = Trick.прочитатьСвои();

        private Свои() {
        }
    }

    private record Своё(String имя, float[] ч) {
    }
}

