package dev.wp.milfcore.common.compat.kubejs;

import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import dev.latvian.mods.kubejs.recipe.filter.AndFilter;
import dev.latvian.mods.kubejs.recipe.filter.InputFilter;
import dev.latvian.mods.kubejs.recipe.filter.ModFilter;
import dev.latvian.mods.kubejs.recipe.filter.OrFilter;
import dev.latvian.mods.kubejs.recipe.filter.OutputFilter;
import dev.latvian.mods.kubejs.recipe.filter.RecipeFilter;
import dev.latvian.mods.kubejs.recipe.filter.TypeFilter;
import dev.wp.milfcore.mixin.common.kubejs.ModFilterAccessor;
import dev.wp.milfcore.mixin.common.kubejs.OutputFilterAccessor;
import dev.wp.milfcore.mixin.common.kubejs.TypeFilterAccessor;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.core.RegistryAccess;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class RecipeOutputIndex {
    public static volatile boolean enabled = true;

    private final Map<Object, IntArrayList> byOutput = new IdentityHashMap<>();
    private final IntArrayList wildOutput = new IntArrayList();
    private Map<Object, IntArrayList> byInput;
    private final IntArrayList wildInput = new IntArrayList();
    private final Map<Object, IntArrayList> byType = new IdentityHashMap<>();
    private final Map<String, IntArrayList> byMod = new HashMap<>();
    private final IntArrayList typeOrModUnknown = new IntArrayList();
    private final Map<Object, Set<Object>> wantedCache = new HashMap<>();
    private final Map<KubeRecipe, Integer> positions = new IdentityHashMap<>();
    private final BitSet dirty = new BitSet();
    private final List<KubeRecipe> recipes;
    private final int size;

    private RecipeOutputIndex(int size) {
        this.size = size;
        this.recipes = new ArrayList<>(size);
    }

    public static RecipeOutputIndex build(Collection<KubeRecipe> recipes, RegistryAccess access) {
        RecipeOutputIndex index = new RecipeOutputIndex(recipes.size());
        Set<Object> keys = RecipeKeys.newSet();
        for (KubeRecipe recipe : recipes) {
            int position = index.recipes.size();
            index.positions.put(recipe, position);
            index.recipes.add(recipe);
            index.add(recipe, position, access, keys);
        }
        return index;
    }

    public boolean isFor(int recipeCount) {
        return size == recipeCount;
    }

    public void markDirty(KubeRecipe recipe) {
        Integer position = positions.get(recipe);
        if (position != null) dirty.set(position);
    }

    private void add(KubeRecipe recipe, int position, RegistryAccess access, Set<Object> keys) {
        try {
            byType.computeIfAbsent(recipe.kjs$getTypeKey(), key -> new IntArrayList()).add(position);
            byMod.computeIfAbsent(recipe.kjs$getMod(), key -> new IntArrayList()).add(position);
        } catch (RuntimeException e) {
            typeOrModUnknown.add(position);
        }
        keys.clear();
        if (!RecipeKeys.outputs(recipe, access, keys)) wildOutput.add(position);
        else for (Object key : keys) byOutput.computeIfAbsent(key, k -> new IntArrayList(2)).add(position);
    }

    private void buildInputs() {
        byInput = new IdentityHashMap<>();
        Set<Object> keys = RecipeKeys.newSet();
        for (int position = 0; position < recipes.size(); position++) {
            keys.clear();
            if (!RecipeKeys.inputs(recipes.get(position), keys)) wildInput.add(position);
            else for (Object key : keys) byInput.computeIfAbsent(key, k -> new IntArrayList(4)).add(position);
        }
    }

    public List<KubeRecipe> candidates(RecipeFilter filter) {
        BitSet bits = bits(filter);
        if (bits == null) return null;
        List<KubeRecipe> found = new ArrayList<>(bits.cardinality());
        for (int position = bits.nextSetBit(0); position >= 0; position = bits.nextSetBit(position + 1)) found.add(recipes.get(position));
        return found;
    }

    private BitSet bits(RecipeFilter filter) {
        if (filter instanceof InputFilter input) {
            Set<Object> wanted = RecipeKeys.wanted(input.match(), wantedCache);
            if (wanted == null) return null;
            if (byInput == null) buildInputs();
            return select(byInput, wildInput, wanted);
        }
        if (filter instanceof OutputFilter output) {
            Set<Object> wanted = RecipeKeys.wanted(((OutputFilterAccessor) output).milf$match(), wantedCache);
            return wanted == null ? null : select(byOutput, wildOutput, wanted);
        }
        if (filter instanceof TypeFilter type) return withExtras(byType.get(((TypeFilterAccessor) type).milf$type()));
        if (filter instanceof ModFilter mod) return withExtras(byMod.get(((ModFilterAccessor) mod).milf$mod()));
        if (filter instanceof AndFilter and) {
            BitSet result = null;
            for (RecipeFilter child : and.list) {
                BitSet found = bits(child);
                if (found == null) continue;
                if (result == null) result = found;
                else result.and(found);
            }
            return result;
        }
        if (filter instanceof OrFilter or) {
            if (or.list.isEmpty()) return null;
            BitSet result = new BitSet(size);
            for (RecipeFilter child : or.list) {
                BitSet found = bits(child);
                if (found == null) return null;
                result.or(found);
            }
            return result;
        }
        return null;
    }

    private BitSet select(Map<Object, IntArrayList> index, IntArrayList wild, Set<Object> wanted) {
        BitSet result = new BitSet(size);
        for (Object key : wanted) {
            IntArrayList indexed = index.get(key);
            if (indexed != null) set(result, indexed);
        }
        set(result, wild);
        result.or(dirty);
        return result;
    }

    private BitSet withExtras(IntArrayList base) {
        BitSet result = new BitSet(size);
        if (base != null) set(result, base);
        set(result, typeOrModUnknown);
        result.or(dirty);
        return result;
    }

    private static void set(BitSet bits, IntArrayList positions) {
        for (int i = 0; i < positions.size(); i++) bits.set(positions.getInt(i));
    }
}
