package de.xletxzx.visuals.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Lets the mod icon see whether the recipe book is open (so it can sit left of the book, not on it). */
@Mixin(AbstractRecipeBookScreen.class)
public interface RecipeBookScreenAccess {
    @Accessor("recipeBookComponent")
    RecipeBookComponent<?> xletxzx$book();
}
