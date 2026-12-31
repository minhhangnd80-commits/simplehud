package hud.mixin;

import hud.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GameGui;
import net.minecraft.client.options.KeyBinding;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameGui.class)
public class GuiMixin {
    @Unique private boolean toggled, forced;

    @Inject(method = "render", at = @At("TAIL"))
    private void draw(float delta, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        // fullbright: raise gamma, and put the old value back when turned off
        if (Config.num("fullbright", 0) == 1) {
            if (mc.options.gamma < 100) {
                Config.set("oldgamma", mc.options.gamma);
                mc.options.gamma = 100;
            }
        } else if (mc.options.gamma >= 100) {
            mc.options.gamma = Float.parseFloat(Config.get("oldgamma", "1"));
        }
        if (mc.screen == null) {
            while (Config.SPRINT.consumeClick()) toggled = !toggled;
            int mode = Config.num("sprint", 1);
            while (Config.CHAT.consumeClick()) {
                Config.set("hidechat", 1 - Config.num("hidechat", 0));
                Config.save();
            }
            while (Config.BRIGHT.consumeClick()) {
                Config.set("fullbright", 1 - Config.num("fullbright", 0));
                Config.save();
            }
            while (Config.BEAMS.consumeClick()) {
                Config.set("beams", 1 - Config.num("beams", 1));
                Config.save();
            }
            while (Config.BOXES.consumeClick()) {
                Config.set("hitboxes", 1 - Config.num("hitboxes", 0));
                Config.save();
            }
            boolean want = mode == 2 || mode == 1 && toggled;
            if (want || forced) KeyBinding.set(mc.options.sprintKey.getKeyCode(), want);
            forced = want;
            Hud.draw(mc, false);
            if (mode == 1 && toggled) mc.textRenderer.drawWithShadow("[Sprinting toggled]", 4, 190, 0xAAAAAA);
            if (Config.MENU.consumeClick()) mc.openScreen(new MenuScreen());
            else if (Config.POINTS.consumeClick()) mc.openScreen(new PointsScreen());
        }
    }
}
