package hud.mixin;

import hud.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.chat.ChatGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatGui.class)
public class ChatMixin {
    // chat still shows while typing
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void hide(int ticks, CallbackInfo ci) {
        if (Config.num("hidechat", 0) == 1 && Minecraft.getInstance().screen == null) ci.cancel();
    }
}
