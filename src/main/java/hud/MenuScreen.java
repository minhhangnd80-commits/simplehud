package hud;

// toggles, styles, and dragging HUD elements
public class MenuScreen extends ClickScreen {
    private int drag = -1, dx, dy;

    @Override
    public void render(int mouseX, int mouseY, float delta) {
        mouse(mouseX, mouseY);
        Hud.draw(minecraft, true);
        int left = width / 2 - 80, top = height / 2 - 90;
        drawCenteredString(textRenderer, "Drag HUD parts to move them", width / 2, top - 14, 0xFFFF55);
        for (int i = 0; i < 3; i++) {
            if (button(Hud.NAMES[i] + ": " + (Hud.on(i) ? "ON" : "OFF"), left, top + i * 20, 160)) {
                Config.set(Hud.NAMES[i] + ".on", Hud.on(i) ? 0 : 1);
            }
        }
        int row = Config.num("armor.row", 0), style = Config.num("armor.text", 1), sprint = Config.num("sprint", 1);
        if (button("Armour: " + (row == 1 ? "horizontal" : "vertical"), left, top + 60, 160)) Config.set("armor.row", 1 - row);
        if (button("Durability: " + new String[] {"off", "number", "percent"}[style % 3], left, top + 80, 160)) {
            Config.set("armor.text", (style + 1) % 3);
        }
        if (button("Sprint: " + new String[] {"vanilla", "toggle", "forever"}[sprint % 3], left, top + 100, 160)) {
            Config.set("sprint", (sprint + 1) % 3);
        }
        boolean hide = Config.num("hidechat", 0) == 1;
        if (button("Chat: " + (hide ? "hidden" : "shown"), left, top + 120, 160)) Config.set("hidechat", hide ? 0 : 1);
        boolean bright = Config.num("fullbright", 0) == 1, beams = Config.num("beams", 1) == 1;
        if (button("Fullbright: " + (bright ? "ON" : "OFF"), left, top + 140, 160)) Config.set("fullbright", bright ? 0 : 1);
        if (button("Beacon beams: " + (beams ? "ON" : "OFF"), left, top + 160, 160)) Config.set("beams", beams ? 0 : 1);
        if (button("Waypoints...", left, top + 180, 160)) {
            Config.save();
            minecraft.openScreen(new PointsScreen());
            return;
        }

        if (!held) drag = -1;
        for (int i = 0; pressed && i < 2; i++) {
            if (Hud.on(i) && mx >= Hud.x(i) && mx < Hud.x(i) + 90 && my >= Hud.y(i) && my < Hud.y(i) + 18) {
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
