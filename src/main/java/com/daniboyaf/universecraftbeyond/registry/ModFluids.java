package com.daniboyaf.universecraftbeyond.registry;

import com.daniboyaf.universecraftbeyond.UniverseCraftBeyond;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

// Petroleo como fluido de verdade: escorre, enche balde, viscosidade 65% da lava.
public class ModFluids {
    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, UniverseCraftBeyond.MODID);
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(Registries.FLUID, UniverseCraftBeyond.MODID);

    public static final DeferredHolder<FluidType, FluidType> OIL_TYPE = FLUID_TYPES.register("oil",
            () -> new FluidType(FluidType.Properties.create()
                    .density(900)
                    .viscosity(1300)
                    .temperature(300)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)));

    public static final DeferredHolder<Fluid, FlowingFluid> OIL = FLUIDS.register("oil",
            () -> new BaseFlowingFluid.Source(ModFluids.OIL_PROPERTIES));
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_OIL = FLUIDS.register("flowing_oil",
            () -> new BaseFlowingFluid.Flowing(ModFluids.OIL_PROPERTIES));

    public static final BaseFlowingFluid.Properties OIL_PROPERTIES = new BaseFlowingFluid.Properties(
            OIL_TYPE, OIL, FLOWING_OIL)
            .bucket(ModItems.OIL_BUCKET)
            .block(ModBlocks.OIL)
            .slopeFindDistance(2)
            .levelDecreasePerBlock(2)
            .tickRate(20)
            .explosionResistance(100.0F);

    public static final DeferredHolder<FluidType, FluidType> FUEL_TYPE = FLUID_TYPES.register("fuel",
            () -> new FluidType(FluidType.Properties.create().density(700).viscosity(800)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)));
    public static final DeferredHolder<Fluid, FlowingFluid> FUEL = FLUIDS.register("fuel",
            () -> new BaseFlowingFluid.Source(ModFluids.FUEL_PROPERTIES));
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_FUEL = FLUIDS.register("flowing_fuel",
            () -> new BaseFlowingFluid.Flowing(ModFluids.FUEL_PROPERTIES));
    public static final BaseFlowingFluid.Properties FUEL_PROPERTIES = new BaseFlowingFluid.Properties(
            FUEL_TYPE, FUEL, FLOWING_FUEL).bucket(ModItems.FUEL_BUCKET).block(ModBlocks.FUEL)
            .slopeFindDistance(4).levelDecreasePerBlock(1).tickRate(10).explosionResistance(100.0F);

    public static final DeferredHolder<FluidType, FluidType> DIESEL_TYPE = FLUID_TYPES.register("diesel",
            () -> new FluidType(FluidType.Properties.create().density(850).viscosity(1000)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)));
    public static final DeferredHolder<Fluid, FlowingFluid> DIESEL = FLUIDS.register("diesel",
            () -> new BaseFlowingFluid.Source(ModFluids.DIESEL_PROPERTIES));
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_DIESEL = FLUIDS.register("flowing_diesel",
            () -> new BaseFlowingFluid.Flowing(ModFluids.DIESEL_PROPERTIES));
    public static final BaseFlowingFluid.Properties DIESEL_PROPERTIES = new BaseFlowingFluid.Properties(
            DIESEL_TYPE, DIESEL, FLOWING_DIESEL).bucket(ModItems.DIESEL_BUCKET).block(ModBlocks.DIESEL)
            .slopeFindDistance(3).levelDecreasePerBlock(1).tickRate(15).explosionResistance(100.0F);

    public static final DeferredHolder<FluidType, FluidType> GASOLINE_TYPE = FLUID_TYPES.register("gasoline",
            () -> new FluidType(FluidType.Properties.create().density(650).viscosity(600)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)));
    public static final DeferredHolder<Fluid, FlowingFluid> GASOLINE = FLUIDS.register("gasoline",
            () -> new BaseFlowingFluid.Source(ModFluids.GASOLINE_PROPERTIES));
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_GASOLINE = FLUIDS.register("flowing_gasoline",
            () -> new BaseFlowingFluid.Flowing(ModFluids.GASOLINE_PROPERTIES));
    public static final BaseFlowingFluid.Properties GASOLINE_PROPERTIES = new BaseFlowingFluid.Properties(
            GASOLINE_TYPE, GASOLINE, FLOWING_GASOLINE).bucket(ModItems.GASOLINE_BUCKET).block(ModBlocks.GASOLINE)
            .slopeFindDistance(4).levelDecreasePerBlock(1).tickRate(8).explosionResistance(100.0F);

    public static final DeferredHolder<FluidType, FluidType> MOLTEN_LEAD_TYPE = FLUID_TYPES.register("molten_lead",
            () -> new FluidType(FluidType.Properties.create().density(10500).viscosity(3000).temperature(600)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA)));
    public static final DeferredHolder<Fluid, FlowingFluid> MOLTEN_LEAD = FLUIDS.register("molten_lead",
            () -> new BaseFlowingFluid.Source(ModFluids.MOLTEN_LEAD_PROPERTIES));
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_MOLTEN_LEAD = FLUIDS.register("flowing_molten_lead",
            () -> new BaseFlowingFluid.Flowing(ModFluids.MOLTEN_LEAD_PROPERTIES));
    public static final BaseFlowingFluid.Properties MOLTEN_LEAD_PROPERTIES = new BaseFlowingFluid.Properties(
            MOLTEN_LEAD_TYPE, MOLTEN_LEAD, FLOWING_MOLTEN_LEAD).block(ModBlocks.MOLTEN_LEAD)
            .slopeFindDistance(2).levelDecreasePerBlock(2).tickRate(30).explosionResistance(100.0F);

    public static final DeferredHolder<FluidType, FluidType> OXYGEN_TYPE = FLUID_TYPES.register("oxygen",
            () -> new FluidType(FluidType.Properties.create().density(-100).viscosity(100).temperature(290)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)));
    public static final DeferredHolder<Fluid, FlowingFluid> OXYGEN = FLUIDS.register("oxygen",
            () -> new BaseFlowingFluid.Source(ModFluids.OXYGEN_PROPERTIES));
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_OXYGEN = FLUIDS.register("flowing_oxygen",
            () -> new BaseFlowingFluid.Flowing(ModFluids.OXYGEN_PROPERTIES));
    public static final BaseFlowingFluid.Properties OXYGEN_PROPERTIES = new BaseFlowingFluid.Properties(
            OXYGEN_TYPE, OXYGEN, FLOWING_OXYGEN).explosionResistance(100.0F);

    public static final DeferredHolder<FluidType, FluidType> NITROGEN_TYPE = FLUID_TYPES.register("nitrogen",
            () -> new FluidType(FluidType.Properties.create().density(-90).viscosity(100).temperature(290)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)));
    public static final DeferredHolder<Fluid, FlowingFluid> NITROGEN = FLUIDS.register("nitrogen",
            () -> new BaseFlowingFluid.Source(ModFluids.NITROGEN_PROPERTIES));
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_NITROGEN = FLUIDS.register("flowing_nitrogen",
            () -> new BaseFlowingFluid.Flowing(ModFluids.NITROGEN_PROPERTIES));
    public static final BaseFlowingFluid.Properties NITROGEN_PROPERTIES = new BaseFlowingFluid.Properties(
            NITROGEN_TYPE, NITROGEN, FLOWING_NITROGEN).explosionResistance(100.0F);

    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return ResourceLocation.fromNamespaceAndPath(UniverseCraftBeyond.MODID, "block/oil_still");
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return ResourceLocation.fromNamespaceAndPath(UniverseCraftBeyond.MODID, "block/oil_flow");
            }
        }, OIL_TYPE.get());
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override public ResourceLocation getStillTexture() {
                return ResourceLocation.fromNamespaceAndPath(UniverseCraftBeyond.MODID, "block/fuel_still");
            }
            @Override public ResourceLocation getFlowingTexture() {
                return ResourceLocation.fromNamespaceAndPath(UniverseCraftBeyond.MODID, "block/fuel_flow");
            }
        }, FUEL_TYPE.get());
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override public ResourceLocation getStillTexture() {
                return ResourceLocation.fromNamespaceAndPath(UniverseCraftBeyond.MODID, "block/diesel_still");
            }
            @Override public ResourceLocation getFlowingTexture() {
                return ResourceLocation.fromNamespaceAndPath(UniverseCraftBeyond.MODID, "block/diesel_flow");
            }
        }, DIESEL_TYPE.get());
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override public ResourceLocation getStillTexture() {
                return ResourceLocation.fromNamespaceAndPath(UniverseCraftBeyond.MODID, "block/gasoline_still");
            }
            @Override public ResourceLocation getFlowingTexture() {
                return ResourceLocation.fromNamespaceAndPath(UniverseCraftBeyond.MODID, "block/gasoline_flow");
            }
        }, GASOLINE_TYPE.get());
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override public ResourceLocation getStillTexture() {
                return ResourceLocation.fromNamespaceAndPath(UniverseCraftBeyond.MODID, "block/molten_lead_still");
            }
            @Override public ResourceLocation getFlowingTexture() {
                return ResourceLocation.fromNamespaceAndPath(UniverseCraftBeyond.MODID, "block/molten_lead_flow");
            }
        }, MOLTEN_LEAD_TYPE.get());
            event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override public ResourceLocation getStillTexture() {
                return ResourceLocation.fromNamespaceAndPath(UniverseCraftBeyond.MODID, "block/oxygen_still");
            }
            @Override public ResourceLocation getFlowingTexture() {
                return ResourceLocation.fromNamespaceAndPath(UniverseCraftBeyond.MODID, "block/oxygen_still");
            }
        }, OXYGEN_TYPE.get());
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override public ResourceLocation getStillTexture() {
                return ResourceLocation.fromNamespaceAndPath(UniverseCraftBeyond.MODID, "block/nitrogen_still");
            }
            @Override public ResourceLocation getFlowingTexture() {
                return ResourceLocation.fromNamespaceAndPath(UniverseCraftBeyond.MODID, "block/nitrogen_still");
            }
        }, NITROGEN_TYPE.get());
    }
}
