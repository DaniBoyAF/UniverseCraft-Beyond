package com.daniboyaf.universecraftbeyond.block;

import com.daniboyaf.universecraftbeyond.blockentity.CircuitFabricatorBlockEntity;
import com.daniboyaf.universecraftbeyond.blockentity.DecanterBlockEntity;
import com.daniboyaf.universecraftbeyond.blockentity.GeneratorBlockEntity;
import com.daniboyaf.universecraftbeyond.blockentity.HeaterBlockEntity;
import com.daniboyaf.universecraftbeyond.blockentity.IndustrialHeaterBlockEntity;
import com.daniboyaf.universecraftbeyond.blockentity.GasCollectorBlockEntity;
import com.daniboyaf.universecraftbeyond.blockentity.IndustrialTankBlockEntity;
import com.daniboyaf.universecraftbeyond.blockentity.SolarPanelBlockEntity;
import com.daniboyaf.universecraftbeyond.blockentity.OilPumpBlockEntity;
import com.daniboyaf.universecraftbeyond.blockentity.OilTankBlockEntity;
import com.daniboyaf.universecraftbeyond.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

// Bloco de maquina (bomba/tanque): balde enche e esvazia clicando.
public class MachineBlock extends BaseEntityBlock {
    private final int type; // 0 bomba, 1 tanque, 2 decantador

    public MachineBlock(int type, Properties properties) {
        super(properties);
        this.type = type;
    }

    public static final com.mojang.serialization.MapCodec<MachineBlock> CODEC =
            com.mojang.serialization.codecs.RecordCodecBuilder.mapCodec(instance -> instance.group(
                    com.mojang.serialization.Codec.INT.fieldOf("type").forGetter(block -> block.type),
                    propertiesCodec()).apply(instance, MachineBlock::new));

    @Override
    protected com.mojang.serialization.MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return type == 0 ? new OilPumpBlockEntity(pos, state)
                : type == 1 ? new OilTankBlockEntity(pos, state)
                : type == 2 ? new DecanterBlockEntity(pos, state)
                : type == 3 ? new CircuitFabricatorBlockEntity(pos, state)
                : type == 4 ? new GeneratorBlockEntity(pos, state)
                : type == 5 ? new HeaterBlockEntity(pos, state)
                : type == 6 ? new IndustrialHeaterBlockEntity(pos, state)
                : type == 7 ? new SolarPanelBlockEntity(pos, state)
                : type == 8 ? new GasCollectorBlockEntity(pos, state) : new IndustrialTankBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        if (this.type == 0) {
            return createTickerHelper(type, ModBlockEntities.OIL_PUMP.get(), OilPumpBlockEntity::tick);
        }
        if (this.type == 2) {
            return createTickerHelper(type, ModBlockEntities.DECANTER.get(), DecanterBlockEntity::tick);
        }
        if (this.type == 3) {
            return createTickerHelper(type, ModBlockEntities.CIRCUIT_FABRICATOR.get(),
                    CircuitFabricatorBlockEntity::tick);
        }
        if (this.type == 4) {
            return createTickerHelper(type, ModBlockEntities.GENERATOR.get(), GeneratorBlockEntity::tick);
        }
        if (this.type == 5) {
            return createTickerHelper(type, ModBlockEntities.HEATER.get(), HeaterBlockEntity::tick);
        }
        if (this.type == 6) {
            return createTickerHelper(type, ModBlockEntities.INDUSTRIAL_HEATER.get(),
                    IndustrialHeaterBlockEntity::tick);
        }
        if (this.type == 7) {
            return createTickerHelper(type, ModBlockEntities.SOLAR_PANEL.get(), SolarPanelBlockEntity::tick);
        }
        if (this.type == 8) {
            return createTickerHelper(type, ModBlockEntities.GAS_COLLECTOR.get(), GasCollectorBlockEntity::tick);
        }
        return null;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level,
            BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof GeneratorBlockEntity generator) {
            if (FluidUtil.interactWithFluidHandler(player, hand, generator.tank)) {
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            if (!level.isClientSide) {
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        "Gerador: " + generator.tank.getFluidAmount() + "mB combustivel | "
                                + generator.energy.getEnergyStored() + " gJ guardados"), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (be instanceof HeaterBlockEntity heater) {
            if (!level.isClientSide) {
                int ambient = com.daniboyaf.universecraftbeyond.util.Temperature.of(level, pos.above(6));
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        "Aquecedor: " + (heater.sealed ? "ambiente selado" : "ABERTO - nao funciona")
                                + " | fora: " + ambient + "C | consumo: "
                                + HeaterBlockEntity.consumptionPer5Min(ambient) + " a cada 5 min"
                                + (heater.running ? " | aquecendo pra 22C" : "")), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (be instanceof IndustrialHeaterBlockEntity heater) {
            if (!level.isClientSide) {
                int ambient = com.daniboyaf.universecraftbeyond.util.Temperature.of(level, pos.above(17));
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        "Industrial: " + (heater.sealed ? "selado (33x33x33)" : "ABERTO - nao funciona")
                                + " | fora: " + ambient + "C | consumo: "
                                + IndustrialHeaterBlockEntity.consumptionPer5Min(ambient) + " a cada 5 min (teto 2000)"
                                + (heater.running ? " | aquecendo pra 24C" : "")), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (be instanceof SolarPanelBlockEntity panel) {
            if (!level.isClientSide && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                serverPlayer.openMenu(panel, pos);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (be instanceof GasCollectorBlockEntity collector) {
            if (!level.isClientSide) {
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        "Coletor: " + (collector.running ? "capturando do ar" : "parado - precisa energia encostada e ar livre em cima")
                                + " | O2: " + collector.oxygen.getFluidAmount() + "mB | N2: "
                                + collector.nitrogen.getFluidAmount() + "mB"), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (be instanceof IndustrialTankBlockEntity tankBe) {
            if (FluidUtil.interactWithFluidHandler(player, hand, tankBe.tank)) {
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            if (!level.isClientSide) {
                String fluid = tankBe.tank.isEmpty() ? "vazio"
                        : tankBe.tank.getFluid().getHoverName().getString();
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        "Tanque: " + fluid + " " + tankBe.tank.getFluidAmount() + "/"
                                + tankBe.tank.getCapacity() + "mB"), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (be instanceof CircuitFabricatorBlockEntity fabricator) {
            if (!level.isClientSide && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                serverPlayer.openMenu(fabricator, pos);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (be instanceof DecanterBlockEntity decanter) {
            // Mao vazia: recolhe o plastico. Balde: entra petroleo, sai combustivel/diesel.
            if (stack.isEmpty() && !level.isClientSide) {
                var items = com.daniboyaf.universecraftbeyond.registry.ModItems.class;
                give(player, com.daniboyaf.universecraftbeyond.registry.ModItems.PLASTIC.get(), decanter.plastic);
                give(player, com.daniboyaf.universecraftbeyond.registry.ModItems.ASPHALT.get(), decanter.asphalt);
                give(player, com.daniboyaf.universecraftbeyond.registry.ModItems.LPG.get(), decanter.lpg);
                decanter.plastic = 0;
                decanter.asphalt = 0;
                decanter.lpg = 0;
                decanter.setChanged();
                int h = decanter.towerHeight(level);
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        "Torre: " + h + " blocos | Calor: " + (decanter.heated(level) ? "sim" : "NAO - poe fogo/lava embaixo")
                        + " | Petroleo: " + decanter.oilTank.getFluidAmount() + "mB"
                        + " | Diesel: " + decanter.dieselTank.getFluidAmount()
                        + " | Querosene: " + decanter.fuelTank.getFluidAmount()
                        + " | Gasolina: " + decanter.gasolineTank.getFluidAmount()), true);
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            for (var tank : java.util.List.of(decanter.oilTank, decanter.fuelTank, decanter.dieselTank, decanter.gasolineTank)) {
                if (FluidUtil.interactWithFluidHandler(player, hand, tank)) {
                    return ItemInteractionResult.sidedSuccess(level.isClientSide);
                }
            }
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        var tank = be instanceof OilPumpBlockEntity p ? p.tank
                : be instanceof OilTankBlockEntity t ? t.tank : null;
        if (tank != null && FluidUtil.interactWithFluidHandler(player, hand, tank)) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    private static void give(Player player, net.minecraft.world.item.Item item, int count) {
        if (count <= 0) {
            return;
        }
        var stack = new ItemStack(item, count);
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }
}
