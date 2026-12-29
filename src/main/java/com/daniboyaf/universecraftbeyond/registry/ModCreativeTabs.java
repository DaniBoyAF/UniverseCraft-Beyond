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
                        output.accept(ModItems.THERMOMETER.get());
                        output.accept(ModItems.PORTABLE_THERMOMETER.get());
                        output.accept(ModItems.STEEL_THERMOMETER.get());
                        output.accept(ModItems.STEEL_PORTABLE_THERMOMETER.get());
                        output.accept(ModItems.DATA_PIPE.get());
                        output.accept(ModItems.LEAD_ORE.get());
                        output.accept(ModItems.DEEPSLATE_LEAD_ORE.get());
                        output.accept(ModItems.RAW_LEAD.get());
                        output.accept(ModItems.LEAD_INGOT.get());
                        output.accept(ModItems.LEAD_PLATE.get());
                        output.accept(ModItems.LEAD_BLOCK.get());
                        output.accept(ModItems.CIRCUIT_FABRICATOR.get());
                        output.accept(ModItems.BASIC_WAFER.get());
                        output.accept(ModItems.ADVANCED_WAFER.get());
                        output.accept(ModItems.GENERATOR.get());
                        output.accept(ModItems.HEATER.get());
                        output.accept(ModItems.INDUSTRIAL_HEATER.get());
                        output.accept(ModItems.SOLAR_MODULE.get());
                        output.accept(ModItems.SOLAR_PANEL.get());
                                                output.accept(ModItems.GAS_COLLECTOR.get());
                        output.accept(ModItems.BASIC_TANK.get());
                        output.accept(ModItems.GAS_TANK.get());
                        output.accept(ModItems.CRYOGENIC_TANK.get());
                        output.accept(ModItems.DECANTER.get());
                        output.accept(ModItems.PLASTIC.get());
                        output.accept(ModItems.FUEL_BUCKET.get());
                        output.accept(ModItems.DIESEL_BUCKET.get());
                        output.accept(ModItems.GASOLINE_BUCKET.get());
                        output.accept(ModItems.LPG.get());
                        output.accept(ModItems.ASPHALT.get());
                        output.accept(ModItems.OIL_PUMP.get());
                        output.accept(ModItems.STEEL_INGOT.get());
                        output.accept(ModItems.STEEL_PLATE.get());
                        output.accept(ModItems.STEEL_BLOCK.get());
                        output.accept(ModItems.ALUMINUM_PIPE.get());
                        output.accept(ModItems.IRON_PIPE.get());
                        output.accept(ModItems.STEEL_PIPE.get());
                        output.accept(ModItems.TITANIUM_PIPE.get());
                        output.accept(ModItems.OIL_BUCKET.get());
                        output.accept(ModItems.REINFORCED_GLASS.get());
                        output.accept(ModItems.ACRYLIC.get());
                        output.accept(ModItems.ALUMINUM_ORE.get());
                        output.accept(ModItems.DEEPSLATE_ALUMINUM_ORE.get());
                        output.accept(ModItems.RAW_ALUMINUM.get());
                        output.accept(ModItems.ALUMINUM_INGOT.get());
                        output.accept(ModItems.ALUMINUM_PLATE.get());
                        output.accept(ModItems.ALUMINUM_BLOCK.get());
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
                        output.accept(ModItems.STEEL_SWORD.get());
                        output.accept(ModItems.STEEL_PICKAXE.get());
                        output.accept(ModItems.STEEL_AXE.get());
                        output.accept(ModItems.STEEL_SHOVEL.get());
                        output.accept(ModItems.STEEL_HOE.get());
                        output.accept(ModItems.STEEL_HELMET.get());
                        output.accept(ModItems.STEEL_CHESTPLATE.get());
                        output.accept(ModItems.STEEL_LEGGINGS.get());
                        output.accept(ModItems.STEEL_BOOTS.get());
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
