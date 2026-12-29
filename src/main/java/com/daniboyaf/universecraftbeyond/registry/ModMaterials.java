// UniverseCraft: Beyond - materiais do titanio (ferramentas e armadura).
// Balanceamento A, escolhido pelo Daniel: acima do diamante, abaixo da netherita.
// Espada 7,5 de dano, 1800 de durabilidade, picareta 8,5 de velocidade, defesa total 20.
package com.daniboyaf.universecraftbeyond.registry;

import java.util.List;
import java.util.Map;

import com.daniboyaf.universecraftbeyond.UniverseCraftBeyond;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMaterials {
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, UniverseCraftBeyond.MODID);

    // Material das ferramentas e da espada. Repara com lingote de titanio na bigorna.
    public static final Tier TITANIUM_TIER = new Tier() {
        @Override
        public int getUses() {
            return 1800;
        }

        @Override
        public float getSpeed() {
            return 8.5F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 3.5F;
        }

        @Override
        public TagKey<Block> getIncorrectBlocksForDrops() {
            // Minera tudo que o diamante minera (inclusive obsidiana).
            return BlockTags.INCORRECT_FOR_DIAMOND_TOOL;
        }

        @Override
        public int getEnchantmentValue() {
            return 12;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(ModItems.TITANIUM_INGOT.get());
        }
    };

    // Material da armadura: defesa 3/8/6/3 = 20 no total, dureza 2,5.
    // Texturas em assets/universecraft_beyond/textures/models/armor/titanium_layer_1.png
    // e titanium_layer_2.png (a 2 e so a calca).
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> TITANIUM_ARMOR =
            ARMOR_MATERIALS.register("titanium", () -> new ArmorMaterial(
                    Map.of(
                            ArmorItem.Type.HELMET, 3,
                            ArmorItem.Type.CHESTPLATE, 8,
                            ArmorItem.Type.LEGGINGS, 6,
                            ArmorItem.Type.BOOTS, 3),
                    12,
                    SoundEvents.ARMOR_EQUIP_DIAMOND,
                    () -> Ingredient.of(ModItems.TITANIUM_INGOT.get()),
                    List.of(new ArmorMaterial.Layer(
                            ResourceLocation.fromNamespaceAndPath(UniverseCraftBeyond.MODID, "titanium"))),
                    2.5F,
                    0.0F));

    // Cobre: entre pedra e ferro. Durabilidade 200, velocidade 5, espada 5,5.
    // Repara com lingote de cobre do proprio Minecraft.
    public static final Tier COPPER_TIER = new Tier() {
        @Override
        public int getUses() {
            return 200;
        }

        @Override
        public float getSpeed() {
            return 5.0F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 1.5F;
        }

        @Override
        public TagKey<Block> getIncorrectBlocksForDrops() {
            return BlockTags.INCORRECT_FOR_STONE_TOOL;
        }

        @Override
        public int getEnchantmentValue() {
            return 18;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(Items.COPPER_INGOT);
        }
    };

    // Armadura de cobre: defesa 2/5/4/1 = 12 no total (ferro e 15).
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> COPPER_ARMOR =
            ARMOR_MATERIALS.register("copper", () -> new ArmorMaterial(
                    Map.of(
                            ArmorItem.Type.HELMET, 2,
                            ArmorItem.Type.CHESTPLATE, 5,
                            ArmorItem.Type.LEGGINGS, 4,
                            ArmorItem.Type.BOOTS, 1),
                    18,
                    SoundEvents.ARMOR_EQUIP_IRON,
                    () -> Ingredient.of(Items.COPPER_INGOT),
                    List.of(new ArmorMaterial.Layer(
                            ResourceLocation.fromNamespaceAndPath(UniverseCraftBeyond.MODID, "copper"))),
                    0.0F,
                    0.0F));

    // Ferramentas de aco: entre ferro e diamante.
    public static final Tier STEEL_TIER = new Tier() {
        @Override public int getUses() { return 700; }
        @Override public float getSpeed() { return 7.0F; }
        @Override public float getAttackDamageBonus() { return 3.0F; }
        @Override public TagKey<Block> getIncorrectBlocksForDrops() { return TagKey.create(net.minecraft.core.registries.Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(UniverseCraftBeyond.MODID, "incorrect_for_steel_tool")); }
        @Override public int getEnchantmentValue() { return 14; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(ModItems.STEEL_INGOT.get()); }
    };

    // Armadura de aco: defesa 3/7/5/3 = 18 no total (ferro 15, diamante 20).
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> STEEL_ARMOR =
            ARMOR_MATERIALS.register("steel", () -> new ArmorMaterial(
                    Map.of(
                            ArmorItem.Type.HELMET, 3,
                            ArmorItem.Type.CHESTPLATE, 7,
                            ArmorItem.Type.LEGGINGS, 5,
                            ArmorItem.Type.BOOTS, 3),
                    14,
                    SoundEvents.ARMOR_EQUIP_IRON,
                    () -> Ingredient.of(ModItems.STEEL_INGOT.get()),
                    List.of(new ArmorMaterial.Layer(
                            ResourceLocation.fromNamespaceAndPath(UniverseCraftBeyond.MODID, "steel"))),
                    1.0F,
                    0.0F));
}
