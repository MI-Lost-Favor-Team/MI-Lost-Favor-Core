package dev.wp.milfcore.common.compat.eccentrictome;

import net.minecraft.world.item.Item;
import vazkii.patchouli.common.book.Book;
import vazkii.patchouli.common.book.BookRegistry;

final class PatchouliBooks {
    private PatchouliBooks() {
    }

    static boolean isBookItem(Item item) {
        for (Book book : BookRegistry.INSTANCE.books.values()) {
            if (book.noBook && book.getBookItem().is(item)) {
                return true;
            }
        }
        return false;
    }
}
