package hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;

public class Hud {
    public static final String[] NAMES = {"potions", "armor", "saturation"};
    private static final int[][] DEFAULTS = {{4, 4}, {4, 80}, {4, 170}};

    public static int x(int i) { return Config.num(NAMES[i] + ".x", DEFAULTS[i][0]); }
    public static int y(int i) { return Config.num(NAMES[i] + ".y", DEFAULTS[i][1]); }
    public static boolean on(int i) { return Config.num(NAMES[i] + ".on", 1) == 1; }

    private static void text(Minecraft mc, String s, int x, int y) {
        mc.textRenderer.drawWithShadow(s, x, y, 0xFFFFFF);
    }

    // preview draws sample text so empty elements can still be dragged
    public static void draw(Minecraft mc, boolean preview) {
        if (on(0)) {
            int line = 0;
            for (Object o : mc.player.getStatusEffects()) {
                StatusEffectInstance e = (StatusEffectInstance) o;
                int s = e.getDuration() / 20;
                text(mc, I18n.translate(e.getName(), new Object[0]) + " " + (e.getAmplifier() + 1)
                    + String.format("  %d:%02d", s / 60, s % 60), x(0), y(0) + 10 * line++);
            }
            if (preview && line == 0) text(mc, "Potion effects", x(0), y(0));
        }
        if (on(1)) {
            boolean row = Config.num("armor.row", 0) == 1;
            int style = Config.num("armor.text", 1); // 0 none, 1 number, 2 percent
            int drawn = 0;
            for (int slot = 3; slot >= 0; slot--) {
                ItemStack item = mc.player.inventory.armor[slot];
                if (item == null) continue;
                int ix = x(1) + (row ? drawn * (style == 0 ? 18 : 48) : 0);
                int iy = y(1) + (row ? 0 : drawn * 18);
                drawn++;
                Lighting.turnOnGui();
                mc.getItemRenderer().renderGuiItem(item, ix, iy);
                mc.getItemRenderer().renderGuiItemDecoration(mc.textRenderer, item, ix, iy);
                Lighting.turnOff();
                if (style != 0 && item.isDamageable()) {
                    int left = item.getMaxDamage() - item.getDamage();
                    text(mc, style == 1 ? "" + left : left * 100 / item.getMaxDamage() + "%", ix + 19, iy + 4);
                }
            }
            if (preview && drawn == 0) text(mc, "Armour", x(1), y(1));
        }
        if (on(2)) {
            text(mc, String.format("Saturation: %.1f", mc.player.getHungerManager().getSaturationLevel()), x(2), y(2));
        }
    }
}
