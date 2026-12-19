package dev.wp.milfcore.common.compat.eccentrictome;

import com.klikli_dev.modonomicon.book.Book;
import com.klikli_dev.modonomicon.data.BookDataManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.Map;

final class ModonomiconBooks {
    private ModonomiconBooks() {
    }

    static boolean isBookItem(Item item) {
        Map<ResourceLocation, Book> books = BookDataManager.get().getBooks();
        if (books.isEmpty()) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        synchronized (books) {
            for (Book book : books.values()) {
                if (id.equals(book.getCustomBookItem())) {
                    return true;
                }
            }
        }
        return false;
    }
}
