package dev.wp.milfcore.datagen.models;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.common.items.knife.KnifeForm;
import dev.wp.milfcore.registries.MILFItems;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class MILFItemModelProvider extends ItemModelProvider {
    public MILFItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, MILostFavorCore.NAMESPACE, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        withExistingParent("unknown_artifact_closed", mcLoc("item/generated")).texture("layer0", modLoc("item/unknown_artifact"));
        for (int i = 0; i <= 5; i++) {
            withExistingParent("unknown_artifact_open_" + i, mcLoc("item/generated"))
                    .texture("layer0", modLoc("item/unknown_artifact_window_" + i))
                    .texture("layer1", modLoc("item/unknown_artifact_inside_" + i));
        }
        withExistingParent("unknown_artifact", mcLoc("builtin/entity"))
                .guiLight(BlockModel.GuiLight.FRONT)
                .texture("particle", modLoc("item/unknown_artifact"))
                .transforms()
                .transform(ItemDisplayContext.GROUND).translation(0F, 2F, 0F).scale(0.5F).end()
                .transform(ItemDisplayContext.HEAD).rotation(0F, 180F, 0F).translation(0F, 13F, 7F).end()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).translation(0F, 3F, 1F).scale(0.55F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(0F, -90F, 25F).translation(1.13F, 3.2F, 1.13F).scale(0.68F).end()
                .transform(ItemDisplayContext.FIXED).rotation(0F, 180F, 0F).end()
                .end();
        basicItem(MILFItems.FADED_TOME.get());
        basicItem(MILFItems.CRIMSON_VEIL_VIAL.get());
        basicItem(MILFItems.CRIMSON_VEIL_ELIXIR.get());
        withExistingParent("sealed_gear_mythic", mcLoc("item/generated")).texture("layer0", modLoc("item/sealed_gear_mythic"));
        withExistingParent("sealed_gear", mcLoc("item/generated")).texture("layer0", modLoc("item/sealed_gear_epic"))
                .override().predicate(modLoc("mythic"), 1F).model(getExistingFile(modLoc("item/sealed_gear_mythic"))).end();
        ItemModelBuilder knife = withExistingParent("ritual_knife", mcLoc("item/handheld")).texture("layer0", modLoc("item/ritual_knife_arthana"));
        for (KnifeForm form : KnifeForm.values()) {
            String path = "ritual_knife_" + form.getSerializedName();
            ItemModelBuilder model = withExistingParent(path, mcLoc("item/handheld")).texture("layer0", modLoc("item/" + path));
            knife.override().predicate(modLoc("knife_form"), form.ordinal()).model(model).end();
        }
        withExistingParent("phantom_plush", modLoc("block/phantom_plush"));
    }
}
