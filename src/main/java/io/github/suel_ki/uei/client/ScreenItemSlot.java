package io.github.suel_ki.uei.client;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
//? if fabric && <26.4 {
import io.github.suel_ki.uei.mixin.AbstractContainerScreenAccessor;
//?}
//? if fabric && >=26.4 {
/*import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
*///?}

public class ScreenItemSlot {
    public static ItemStack hovered(Screen screen) {
        if (!(screen instanceof AbstractContainerScreen<?> container)) {
            return null;
        }

        Slot slot = getHoveredSlot(container);
        return slot != null && slot.hasItem() ? slot.getItem() : null;
    }

    private static Slot getHoveredSlot(AbstractContainerScreen<?> container) {
        //? if fabric && <26.4 {
        return ((AbstractContainerScreenAccessor) container).uei$getHoveredSlot();
        //?} elif fabric {
        //return getSlotGroupHoveredSlot(container);
        //?} elif >=26.4 {
        //return container.getRawHoveredSlot();
        //?} elif >=26 {
        //return container.getHoveredSlot();
        //?} else {
        //return container.getSlotUnderMouse();
        //?}
    }

    //? if fabric && >=26.4 {
    /*private static Slot getSlotGroupHoveredSlot(AbstractContainerScreen<?> container) {
        for (GuiEventListener child : container.children()) {
            if (child instanceof SlotGroup group) {
                SlotWidget hovered = group.getHoveredSlot();
                if (hovered != null) {
                    return hovered.slot();
                }
            }
        }

        return null;
    }
    *///?}
}
