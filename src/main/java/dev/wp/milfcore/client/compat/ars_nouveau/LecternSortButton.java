package dev.wp.milfcore.client.compat.ars_nouveau;

import com.hollingsworth.arsnouveau.api.documentation.DocAssets;
import com.hollingsworth.arsnouveau.api.documentation.DocClientUtils;
import com.hollingsworth.arsnouveau.client.gui.buttons.StorageSettingsButton;
import dev.wp.milfcore.MILostFavorCore;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.resources.ResourceLocation;

public class LecternSortButton extends StorageSettingsButton {
    private static final ResourceLocation CREATIVE_ICON = MILostFavorCore.locate("textures/gui/creative_sort.png");

    public LecternSortButton(int x, int y, int width, int height, int state, Button.OnPress onPress) {
        super(x, y, width, height, 0, DocAssets.STORAGE_SORT_TYPE, onPress);
        this.state = state;
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (this.visible && this.state == CreativeTabComparator.TYPE) {
            DocClientUtils.blit(graphics, DocAssets.STORAGE_SETTINGS_TAB, this.getX(), this.getY());
            this.isHovered = mouseX >= this.getX() && mouseY >= this.getY()
                    && mouseX < this.getX() + this.width && mouseY < this.getY() + this.height;
            graphics.blit(CREATIVE_ICON, this.getX(), this.getY(), 0, 0, this.width, this.height, this.width, this.height);
        } else {
            super.renderWidget(graphics, mouseX, mouseY, partialTick);
        }
    }
}
