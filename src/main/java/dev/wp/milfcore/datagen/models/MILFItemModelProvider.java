package dev.wp.milfcore.datagen.models;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.common.items.knife.KnifeForm;
import dev.wp.milfcore.registries.MILFItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class MILFItemModelProvider extends ItemModelProvider {
    public MILFItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, MILostFavorCore.NAMESPACE, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicItem(MILFItems.CRIMSON_VEIL_VIAL.get());
        basicItem(MILFItems.CRIMSON_VEIL_ELIXIR.get());
        ItemModelBuilder knife = withExistingParent("ritual_knife", mcLoc("item/handheld")).texture("layer0", modLoc("item/ritual_knife_arthana"));
        for (KnifeForm form : KnifeForm.values()) {
            String path = "ritual_knife_" + form.getSerializedName();
            ItemModelBuilder model = withExistingParent(path, mcLoc("item/handheld")).texture("layer0", modLoc("item/" + path));
            knife.override().predicate(modLoc("knife_form"), form.ordinal()).model(model).end();
        }
        withExistingParent("phantom_plush", modLoc("block/phantom_plush"));
    }
}
