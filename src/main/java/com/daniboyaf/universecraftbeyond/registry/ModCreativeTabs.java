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
                        output.accept(ModItems.DENSE_TITANIUM_ORE_ITEM.get());
                        output.accept(ModItems.RAW_TITANIUM_BLOCK_ITEM.get());
                        output.accept(ModItems.RAW_TITANIUM.get());
                        output.accept(ModItems.TITANIUM_INGOT.get());
                        output.accept(ModItems.TITANIUM_PLATE.get());
                        output.accept(ModItems.TITANIUM_BLOCK_ITEM.get());
                        output.accept(ModItems.SILICON_ORE.get());
                        output.accept(ModItems.DEEPSLATE_SILICON_ORE.get());
                        output.accept(ModItems.RAW_SILICON.get());
                        output.accept(ModItems.SILICON.get());
                        output.accept(ModItems.TIN_ORE.get());
                        output.accept(ModItems.DEEPSLATE_TIN_ORE.get());
                        output.accept(ModItems.RAW_TIN.get());
                        output.accept(ModItems.TIN_INGOT.get());
                        output.accept(ModItems.TIN_PLATE.get());
                        output.accept(ModItems.TIN_BLOCK.get());
                        output.accept(ModItems.COPPER_SWORD.get());
                        output.accept(ModItems.COPPER_PICKAXE.get());
                        output.accept(ModItems.COPPER_AXE.get());
                        output.accept(ModItems.COPPER_SHOVEL.get());
                        output.accept(ModItems.COPPER_HOE.get());
                        output.accept(ModItems.COPPER_HELMET.get());
                        output.accept(ModItems.COPPER_CHESTPLATE.get());
                        output.accept(ModItems.COPPER_LEGGINGS.get());
                        output.accept(ModItems.COPPER_BOOTS.get());
                        output.accept(ModItems.TITANIUM_SWORD.get());
                        output.accept(ModItems.TITANIUM_PICKAXE.get());
                        output.accept(ModItems.TITANIUM_AXE.get());
                        output.accept(ModItems.TITANIUM_SHOVEL.get());
                        output.accept(ModItems.TITANIUM_HOE.get());
                        output.accept(ModItems.TITANIUM_HELMET.get());
                        output.accept(ModItems.TITANIUM_CHESTPLATE.get());
                        output.accept(ModItems.TITANIUM_LEGGINGS.get());
                        output.accept(ModItems.TITANIUM_BOOTS.get());
                    })
                    .build());
}
