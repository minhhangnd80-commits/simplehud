package hud;

import java.util.List;
import net.minecraft.client.gui.widget.TextFieldWidget;

public class PointsScreen extends ClickScreen {
    private TextFieldWidget input;
    private int page;

    @Override
    public void init() {
        input = new TextFieldWidget(0, textRenderer, width / 2 - 120, 40, 240, 18);
        input.setMaxLength(60);
        input.setFocused(true);
    }

    @Override
    public void render(int mouseX, int mouseY, float delta) {
        mouse(mouseX, mouseY);
        fill(0, 0, width, height, 0x90000000);
        boolean all = Config.num("points.on", 1) == 1;
        drawCenteredString(textRenderer, "Type: name x y z  (or x y z), then Enter", width / 2, 28, 0xFFFFFF);
        input.render();
        if (button("All waypoints: " + (all ? "ON" : "OFF"), width / 2 - 70, 8, 140)) {
            Config.set("points.on", all ? 0 : 1);
            Config.save();
        }
        List<String[]> list = Config.points();
        int per = Math.max(1, (height - 100) / 18);
        if (page * per >= list.size()) page = 0;
        for (int i = page * per; i < list.size() && i < (page + 1) * per; i++) {
            String[] p = list.get(i);
            int y = 66 + (i - page * per) * 18;
            drawCenteredString(textRenderer, p[4] + "  " + p[1] + " " + p[2] + " " + p[3], width / 2 - 25, y + 4, 0xFFFFFF);
            if (button(p[0].equals("1") ? "ON" : "OFF", width / 2 + 85, y, 30)) {
                p[0] = p[0].equals("1") ? "0" : "1";
                Config.points(list);
            }
            if (button("X", width / 2 + 119, y, 16)) {
                list.remove(i);
                Config.points(list);
                break;
            }
        }
        if (list.size() > per && button("Next page", width / 2 - 40, height - 24, 80)) page++;
    }

    @Override
    public void keyPressed(char typed, int key) {
        if (key == 1) minecraft.openScreen(null);
        else if (key == 28 || key == 156) add();
        else input.keyPressed(typed, key);
    }

    // the last three words are coordinates, anything before is the name
    private void add() {
        String[] w = input.getText().trim().split("[,;\\s]+");
        int n = w.length;
        if (n < 3) return;
        try {
            for (int i = n - 3; i < n; i++) w[i] = "" + Integer.parseInt(w[i]);
        } catch (NumberFormatException e) {
            return;
        }
        String name = String.join(" ", java.util.Arrays.copyOf(w, n - 3));
        List<String[]> list = Config.points();
        list.add(new String[] {"1", w[n - 3], w[n - 2], w[n - 1], name.isEmpty() ? "Waypoint" : name});
        Config.points(list);
        input.setText("");
    }
}
