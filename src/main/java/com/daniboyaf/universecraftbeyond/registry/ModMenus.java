package com.daniboyaf.universecraftbeyond.registry;

import com.daniboyaf.universecraftbeyond.UniverseCraftBeyond;
import com.daniboyaf.universecraftbeyond.menu.FabricatorMenu;
import com.daniboyaf.universecraftbeyond.menu.CompressorMenu;
import com.daniboyaf.universecraftbeyond.menu.GasLiquefierMenu;
import com.daniboyaf.universecraftbeyond.menu.EquipmentMenu;
import com.daniboyaf.universecraftbeyond.menu.GenericMenu;
import com.daniboyaf.universecraftbeyond.menu.InfoMenu;
import com.daniboyaf.universecraftbeyond.menu.OxygenCompressorMenu;
import com.daniboyaf.universecraftbeyond.menu.SolarMenu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, UniverseCraftBeyond.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<FabricatorMenu>> FABRICATOR =
            MENUS.register("circuit_fabricator", () -> IMenuTypeExtension.create(FabricatorMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<SolarMenu>> SOLAR =
            MENUS.register("solar_panel", () -> IMenuTypeExtension.create(SolarMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<InfoMenu>> HEATER =
            MENUS.register("heater", () -> IMenuTypeExtension.create(InfoMenu::heater));
    public static final DeferredHolder<MenuType<?>, MenuType<InfoMenu>> INDUSTRIAL_HEATER =
            MENUS.register("industrial_heater", () -> IMenuTypeExtension.create(InfoMenu::industrial));
    public static final DeferredHolder<MenuType<?>, MenuType<InfoMenu>> GENERATOR =
            MENUS.register("generator", () -> IMenuTypeExtension.create(InfoMenu::generator));

    public static final DeferredHolder<MenuType<?>, MenuType<CompressorMenu>> COMPRESSOR =
            MENUS.register("compressor", () -> IMenuTypeExtension.create(CompressorMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<OxygenCompressorMenu>> OXYGEN_COMPRESSOR =
            MENUS.register("oxygen_compressor", () -> IMenuTypeExtension.create(OxygenCompressorMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<GasLiquefierMenu>> GAS_LIQUEFIER =
            MENUS.register("gas_liquefier", () -> IMenuTypeExtension.create(GasLiquefierMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<GenericMenu>> GENERIC =
            MENUS.register("generic", () -> IMenuTypeExtension.create(GenericMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<EquipmentMenu>> EQUIPMENT =
            MENUS.register("equipment", () -> IMenuTypeExtension.create(EquipmentMenu::new));
}
