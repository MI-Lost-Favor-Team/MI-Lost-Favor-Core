package dev.wp.milfcore.common.compat.kubejs;

import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;

import java.util.Set;

public interface RecipeInputExtractor {
    Boolean extract(RecipeComponent<?> component, Object value, Set<Object> out);
}
