package com.daniboyaf.universecraftbeyond.registry;

import com.daniboyaf.universecraftbeyond.UniverseCraftBeyond;
import com.daniboyaf.universecraftbeyond.menu.FabricatorMenu;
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
}
