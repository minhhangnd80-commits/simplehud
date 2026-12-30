package hud;

import java.util.List;
import net.minecraft.client.gui.widget.TextFieldWidget;

public class PointsScreen extends ClickScreen {
    private TextFieldWidget name, input;
    private int page;

    @Override
    public void init() {
        name = field(0, width / 2 - 140, 110);
        input = field(1, width / 2 - 24, 164);
        name.setFocused(true);
    }

    private TextFieldWidget field(int id, int x, int w) {
        TextFieldWidget f = new TextFieldWidget(id, textRenderer, x, 40, w, 18);
        f.setMaxLength(40);
        return f;
    }

    @Override
    public void render(int mouseX, int mouseY, float delta) {
        mouse(mouseX, mouseY);
        fill(0, 0, width, height, 0x90000000);
        boolean all = Config.num("points.on", 1) == 1;
        drawCenteredString(textRenderer, "Name (left), x y z (right), then Enter. Tab switches", width / 2, 28, 0xFFFFFF);
        if (pressed && my >= 40 && my < 58) {
            name.setFocused(mx < width / 2 - 27);
            input.setFocused(mx >= width / 2 - 27);
        }
        name.render();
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
        if (key == 1) {
            minecraft.openScreen(null);
        } else if (key == 28 || key == 156) {
            add();
        } else if (key == 15) { // Tab
            boolean toCoords = name.isFocused();
            name.setFocused(!toCoords);
            input.setFocused(toCoords);
        } else {
            name.keyPressed(typed, key);
            input.keyPressed(typed, key);
        }
    }

    private void add() {
        String[] w = input.getText().trim().split("[,\\s]+");
        if (w.length != 3) return;
        try {
            for (int i = 0; i < 3; i++) w[i] = "" + Integer.parseInt(w[i]);
        } catch (NumberFormatException e) {
            return;
        }
        String label = name.getText().replace(';', ' ').trim();
        List<String[]> list = Config.points();
        list.add(new String[] {"1", w[0], w[1], w[2], label.isEmpty() ? "Waypoint" : label});
        Config.points(list);
        name.setText("");
        input.setText("");
    }
}
