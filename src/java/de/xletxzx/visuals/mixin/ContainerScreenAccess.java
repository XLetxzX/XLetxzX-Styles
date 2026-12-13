package de.xletxzx.visuals.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Gives access to the position of an inventory window. */
@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenAccess {
    @Accessor("leftPos")
    int xletxzx$left();

    @Accessor("topPos")
    int xletxzx$top();

    @Accessor("imageWidth")
    int xletxzx$imageWidth();
}
