package hud.mixin;

import net.minecraft.client.gui.screen.inventory.menu.InventoryMenuScreen;
import net.minecraft.inventory.slot.InventorySlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(InventoryMenuScreen.class)
public interface ContainerAccess {
    @Accessor("hoveredSlot")
    InventorySlot hud$hovered();

    @Invoker("clickSlot")
    void hud$click(InventorySlot slot, int id, int button, int mode);
}
