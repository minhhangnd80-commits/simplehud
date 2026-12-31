package hud;

import java.io.*;
import java.util.*;
import net.minecraft.client.options.KeyBinding;

public class Config {
    public static final KeyBinding MENU = new KeyBinding("HUD menu", 54, "Simple HUD");       // Right Shift
    public static final KeyBinding POINTS = new KeyBinding("Waypoint menu", 50, "Simple HUD"); // M
    public static final KeyBinding SPRINT = new KeyBinding("Toggle sprint", 34, "Simple HUD"); // G

    public static final KeyBinding CHAT = new KeyBinding("Hide chat", 35, "Simple HUD");            // H

    public static final KeyBinding BRIGHT = new KeyBinding("Fullbright", 48, "Simple HUD");       // B

    public static final KeyBinding BEAMS = new KeyBinding("Beacon beams", 49, "Simple HUD");     // N

    public static final KeyBinding BOXES = new KeyBinding("Hitboxes", 37, "Simple HUD");      // K

    private static final File FILE = new File("config/simplehud.properties");
    private static final Properties P = new Properties();

    static {
        try (Reader in = new InputStreamReader(new FileInputStream(FILE), "UTF-8")) {
            P.load(in);
        } catch (IOException ignored) {
            // first run: defaults
        }
    }

    public static String get(String key, String fallback) {
        return P.getProperty(key, fallback);
    }

    public static int num(String key, int fallback) {
        try {
            return Integer.parseInt(get(key, "" + fallback));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static void set(String key, Object value) {
        P.setProperty(key, String.valueOf(value));
    }

    public static void save() {
        FILE.getParentFile().mkdirs();
        try (Writer out = new OutputStreamWriter(new FileOutputStream(FILE), "UTF-8")) {
            P.store(out, "Simple HUD");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // waypoints are saved as "on,x,y,z,name;..."
    public static List<String[]> points() {
        List<String[]> list = new ArrayList<String[]>();
        for (String s : get("points", "").split(";")) {
            String[] p = s.split(",", 5);
            if (p.length == 5) list.add(p);
        }
        return list;
    }

    public static void points(List<String[]> list) {
        StringBuilder b = new StringBuilder();
        for (String[] p : list) b.append(String.join(",", p)).append(';');
        set("points", b);
        save();
    }
}
