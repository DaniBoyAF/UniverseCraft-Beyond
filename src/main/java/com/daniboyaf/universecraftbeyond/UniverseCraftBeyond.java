// UniverseCraft: Beyond - classe principal do mod.
// Minecraft 1.21.1 + NeoForge. Autor: Daniel (DaniBoyAF).
package com.daniboyaf.universecraftbeyond;

import org.slf4j.Logger;

import com.daniboyaf.universecraftbeyond.registry.ModBlockEntities;
import com.daniboyaf.universecraftbeyond.registry.ModBlocks;
import com.daniboyaf.universecraftbeyond.registry.ModCreativeTabs;
import com.daniboyaf.universecraftbeyond.registry.ModFeatures;
import com.daniboyaf.universecraftbeyond.registry.ModFluids;
import com.daniboyaf.universecraftbeyond.registry.ModItems;
import com.daniboyaf.universecraftbeyond.registry.ModMaterials;
import com.daniboyaf.universecraftbeyond.registry.ModMenus;
import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

// O valor aqui tem que bater com o modId do META-INF/neoforge.mods.toml
// e com o mod_id do gradle.properties.
@Mod(UniverseCraftBeyond.MODID)
public class UniverseCraftBeyond {
    public static final String MODID = "universecraft_beyond";
    public static final Logger LOGGER = LogUtils.getLogger();

    public UniverseCraftBeyond(IEventBus modEventBus, ModContainer modContainer) {
        // Registra blocos, itens e a aba do criativo no barramento do mod.
        ModMaterials.ARMOR_MATERIALS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        ModFeatures.FEATURES.register(modEventBus);
        ModFluids.FLUID_TYPES.register(modEventBus);
        ModFluids.FLUIDS.register(modEventBus);
        modEventBus.addListener(ModFluids::registerClientExtensions);
        modEventBus.addListener((net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent event) -> {
            event.registrar("1").playToServer(
                    com.daniboyaf.universecraftbeyond.network.OpenEquipmentPayload.TYPE,
                    com.daniboyaf.universecraftbeyond.network.OpenEquipmentPayload.CODEC,
                    com.daniboyaf.universecraftbeyond.network.OpenEquipmentPayload::handle);
        });
        modEventBus.addListener(com.daniboyaf.universecraftbeyond.client.KeyBindings::register);
        modEventBus.addListener(com.daniboyaf.universecraftbeyond.client.ThermometerHud::register);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                com.daniboyaf.universecraftbeyond.client.KeyBindings::onClientTick);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        com.daniboyaf.universecraftbeyond.registry.ModEntities.ENTITIES.register(modEventBus);
        modEventBus.addListener(com.daniboyaf.universecraftbeyond.registry.ModEntities::registerAttributes);
        modEventBus.addListener(com.daniboyaf.universecraftbeyond.client.MobRenderers::register);
        ModMenus.MENUS.register(modEventBus);
        modEventBus.addListener((net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) -> {
            event.register(ModMenus.FABRICATOR.get(),
                    com.daniboyaf.universecraftbeyond.client.FabricatorScreen::new);
            event.register(ModMenus.SOLAR.get(),
                    com.daniboyaf.universecraftbeyond.client.SolarScreen::new);
            event.register(ModMenus.HEATER.get(),
                    com.daniboyaf.universecraftbeyond.client.InfoScreen::new);
            event.register(ModMenus.INDUSTRIAL_HEATER.get(),
                    com.daniboyaf.universecraftbeyond.client.InfoScreen::new);
            event.register(ModMenus.GENERATOR.get(),
                    com.daniboyaf.universecraftbeyond.client.InfoScreen::new);
            event.register(ModMenus.COMPRESSOR.get(),
                    com.daniboyaf.universecraftbeyond.client.CompressorScreen::new);
            event.register(ModMenus.OXYGEN_COMPRESSOR.get(),
                    com.daniboyaf.universecraftbeyond.client.OxygenCompressorScreen::new);
            event.register(ModMenus.GAS_LIQUEFIER.get(),
                    com.daniboyaf.universecraftbeyond.client.GasLiquefierScreen::new);
            event.register(ModMenus.EQUIPMENT.get(),
                    com.daniboyaf.universecraftbeyond.client.EquipmentScreen::new);
            event.register(ModMenus.GENERIC.get(),
                    com.daniboyaf.universecraftbeyond.client.GenericScreen::new);
        });
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                com.daniboyaf.universecraftbeyond.client.SkyRenderer::onRenderSky);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                com.daniboyaf.universecraftbeyond.system.RadiationSystem::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(
                com.daniboyaf.universecraftbeyond.system.ThermalSystem::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(
                com.daniboyaf.universecraftbeyond.system.MoonSystem::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(
                com.daniboyaf.universecraftbeyond.system.GiantSpawnSystem::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(
                com.daniboyaf.universecraftbeyond.system.VanillaGiantFix::onEntityJoin);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                com.daniboyaf.universecraftbeyond.client.TooltipHandler::onTooltip);
        modEventBus.addListener((net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) ->
                event.enqueueWork(() -> net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(
                        ModBlockEntities.SOLAR_PANEL.get(),
                        com.daniboyaf.universecraftbeyond.client.SolarPanelRenderer::new)));
        modEventBus.addListener((net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event) -> {
            event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK,
                    ModBlockEntities.OIL_PUMP.get(), (be, side) -> be.tank);
            event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK,
                    ModBlockEntities.OIL_TANK.get(), (be, side) -> be.tank);
            event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK,
                    ModBlockEntities.DECANTER.get(), (be, side) -> be.oilTank);
            event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK,
                    ModBlockEntities.GENERATOR.get(), (be, side) -> be.tank);
            event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,
                    ModBlockEntities.GENERATOR.get(), (be, side) -> be.energy);
            event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,
                    ModBlockEntities.SOLAR_PANEL.get(), (be, side) -> be.energy);
            event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK,
                    ModBlockEntities.INDUSTRIAL_TANK.get(), (be, side) -> be.tank);
            event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,
                    ModBlockEntities.GENERIC_MACHINE.get(), (be, side) -> be.energy);
            event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK,
                    ModBlockEntities.GENERIC_MACHINE.get(), (be, side) -> be.tank);
        });

        LOGGER.info("UniverseCraft: Beyond carregado - rumo as estrelas!");
    }
}
