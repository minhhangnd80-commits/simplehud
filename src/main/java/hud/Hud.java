package hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.resource.Identifier;
import org.lwjgl.opengl.GL11;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;

public class Hud {
    public static final String[] NAMES = {"potions", "armor", "saturation", "coords"};
    private static final Identifier ICONS = new Identifier("textures/gui/container/inventory.png");
    private static final GuiElement GUI = new GuiElement() {};
    private static final String[] ROMAN = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
    private static final int[][] DEFAULTS = {{4, 4}, {4, 80}, {4, 170}, {4, 200}};

    public static int x(int i) { return Config.num(NAMES[i] + ".x", DEFAULTS[i][0]); }
    public static int y(int i) { return Config.num(NAMES[i] + ".y", DEFAULTS[i][1]); }
    public static boolean on(int i) { return Config.num(NAMES[i] + ".on", 1) == 1; }

    private static void text(Minecraft mc, String s, int x, int y) {
        mc.textRenderer.drawWithShadow(s, x, y, 0xFFFFFF);
    }

    // preview draws sample text so empty elements can still be dragged
    public static void draw(Minecraft mc, boolean preview) {
        if (on(0)) {
            int row = 0;
            for (Object o : mc.player.getStatusEffects()) {
                StatusEffectInstance e = (StatusEffectInstance) o;
                StatusEffect type = StatusEffect.BY_ID[e.getId()];
                int iy = y(0) + 20 * row++;
                if (type.hasIcon()) {
                    int icon = type.getIconIndex();
                    GlStateManager.color4f(1, 1, 1, 1);
                    mc.getTextureManager().bind(ICONS);
                    GUI.drawTexture(x(0), iy, icon % 8 * 18, 198 + icon / 8 * 18, 18, 18);
                }
                int level = e.getAmplifier();
                int s = e.getDuration() / 20;
                text(mc, I18n.translate(e.getName(), new Object[0])
                    + (level > 0 && level < 10 ? " " + ROMAN[level] : ""), x(0) + 21, iy);
                text(mc, String.format("%d:%02d", s / 60, s % 60), x(0) + 21, iy + 10);
            }
            if (preview && row == 0) text(mc, "Potion effects", x(0), y(0));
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
        if (on(3)) {
            text(mc, String.format("XYZ: %d %d %d", (int) Math.floor(mc.player.x),
                (int) Math.floor(mc.player.y), (int) Math.floor(mc.player.z)), x(3), y(3));
        }
        if (on(2) && !preview && mc.interactionManager.hasStatusBars()) saturation(mc);
    }

    // AppleSkin-style: gold outlines on the hunger bar show saturation
    private static void saturation(Minecraft mc) {
        float left = mc.player.getHungerManager().getSaturationLevel();
        Window window = new Window(mc);
        int right = window.getWidth() / 2 + 91, top = window.getHeight() - 39;

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glLineWidth(2);
        GL11.glColor4f(1, 0.85F, 0.1F, 1);
        for (int i = 0; i < 10 && left > i * 2; i++) {
            float part = Math.min(1, (left - i * 2) / 2);
            float x2 = right - i * 8, x1 = x2 - 9 * part;
            GL11.glBegin(GL11.GL_LINE_LOOP);
            GL11.glVertex2f(x1, top);
            GL11.glVertex2f(x2, top);
            GL11.glVertex2f(x2, top + 9);
            GL11.glVertex2f(x1, top + 9);
            GL11.glEnd();
        }
        GL11.glPopAttrib();
    }
}
