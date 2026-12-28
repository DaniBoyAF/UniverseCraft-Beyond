// UniverseCraft: Beyond - aba propria no menu criativo.
package com.daniboyaf.universecraftbeyond.registry;

import com.daniboyaf.universecraftbeyond.UniverseCraftBeyond;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, UniverseCraftBeyond.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> UNIVERSECRAFT_TAB =
            CREATIVE_MODE_TABS.register("universecraft_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.universecraft_beyond"))
                    .icon(() -> ModItems.TITANIUM_INGOT.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.TITANIUM_ORE_ITEM.get());
                        output.accept(ModItems.DEEPSLATE_TITANIUM_ORE_ITEM.get());
                        output.accept(ModItems.RAW_TITANIUM.get());
                        output.accept(ModItems.TITANIUM_INGOT.get());
                        output.accept(ModItems.TITANIUM_PLATE.get());
                        output.accept(ModItems.TITANIUM_BLOCK_ITEM.get());
                    })
                    .build());
}
