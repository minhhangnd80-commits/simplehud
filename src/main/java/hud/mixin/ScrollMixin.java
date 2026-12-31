package hud.mixin;

import hud.Config;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.inventory.menu.InventoryMenuScreen;
import net.minecraft.inventory.slot.InventorySlot;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// item scroller: one wheel notch = one shift-click on the hovered item
@Mixin(Screen.class)
public class ScrollMixin {
    @Inject(method = "handleMouse", at = @At("TAIL"))
    private void scroll(CallbackInfo ci) {
        Object self = this;
        if (Config.num("scroller", 0) != 1 || !(self instanceof InventoryMenuScreen)) return;
        if (Mouse.getEventDWheel() == 0) return;
        InventorySlot slot = ((ContainerAccess) self).hud$hovered();
        if (slot != null) ((ContainerAccess) self).hud$click(slot, 0, 0, 1); // the game takes the slot number from the slot itself
    }
}
