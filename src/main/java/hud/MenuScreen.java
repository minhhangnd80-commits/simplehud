package hud;

// toggles, styles, and dragging HUD elements
public class MenuScreen extends ClickScreen {
    private int drag = -1, dx, dy, slot, left, top;

    // next on/off button, two per row
    private void toggle(String label, String key, int fallback) {
        boolean on = Config.num(key, fallback) == 1;
        if (next(label + ": " + (on ? "ON" : "OFF"))) Config.set(key, on ? 0 : 1);
    }

    private boolean next(String label) {
        int x = left + slot % 2 * 154, y = top + slot / 2 * 20;
        slot++;
        return button(label, x, y, 150);
    }

    @Override
    public void render(int mouseX, int mouseY, float delta) {
        mouse(mouseX, mouseY);
        Hud.draw(minecraft, true);
        left = width / 2 - 152;
        top = height / 2 - 70;
        slot = 0;
        drawCenteredString(textRenderer, "Drag HUD parts to move them", width / 2, top - 14, 0xFFFF55);
        toggle("Potions", "potions.on", 1);
        toggle("Armour", "armor.on", 1);
        toggle("Saturation", "saturation.on", 1);
        toggle("Coords", "coords.on", 1);
        int row = Config.num("armor.row", 0), style = Config.num("armor.text", 1), sprint = Config.num("sprint", 1);
        if (next("Armour: " + (row == 1 ? "horizontal" : "vertical"))) Config.set("armor.row", 1 - row);
        if (next("Durability: " + new String[] {"off", "number", "percent"}[style % 3])) Config.set("armor.text", (style + 1) % 3);
        if (next("Sprint: " + new String[] {"vanilla", "toggle", "forever"}[sprint % 3])) Config.set("sprint", (sprint + 1) % 3);
        toggle("Hide chat", "hidechat", 0);
        toggle("Fullbright", "fullbright", 0);
        toggle("Beacon beams", "beams", 1);
        toggle("Tulip tracker", "tulips", 0);
        toggle("Item scroller", "scroller", 0);
        toggle("Hitboxes", "hitboxes", 0);
        if (next("Waypoints...")) {
            Config.save();
            minecraft.openScreen(new PointsScreen());
            return;
        }

        if (!held) drag = -1;
        for (int i = 0; pressed && i < Hud.NAMES.length; i++) {
            if (i != 2 && Hud.on(i) && mx >= Hud.x(i) && mx < Hud.x(i) + 90 && my >= Hud.y(i) && my < Hud.y(i) + 18) {
                drag = i;
                dx = mx - Hud.x(i);
                dy = my - Hud.y(i);
                pressed = false;
            }
        }
        if (drag >= 0) {
            Config.set(Hud.NAMES[drag] + ".x", mx - dx);
            Config.set(Hud.NAMES[drag] + ".y", my - dy);
        }
    }

    @Override
    public void removed() {
        Config.save();
    }
}
