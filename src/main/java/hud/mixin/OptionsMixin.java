package hud.mixin;

import hud.Config;
import java.util.Arrays;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.KeyBinding;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameOptions.class)
public class OptionsMixin {
    @Mutable @Shadow public KeyBinding[] keyBindings;

    @Inject(method = "load", at = @At("HEAD"))
    private void addKeys(CallbackInfo ci) {
        if (Arrays.asList(keyBindings).contains(Config.MENU)) return;
        int n = keyBindings.length;
        keyBindings = Arrays.copyOf(keyBindings, n + 7);
        keyBindings[n] = Config.MENU;
        keyBindings[n + 1] = Config.POINTS;
        keyBindings[n + 2] = Config.SPRINT;
        keyBindings[n + 3] = Config.CHAT;
        keyBindings[n + 4] = Config.BRIGHT;
        keyBindings[n + 5] = Config.BEAMS;
        keyBindings[n + 6] = Config.BOXES;
    }
}
