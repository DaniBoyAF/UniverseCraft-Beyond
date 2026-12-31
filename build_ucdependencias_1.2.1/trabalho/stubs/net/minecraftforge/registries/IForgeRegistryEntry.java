package net.minecraftforge.registries;
import net.minecraft.util.ResourceLocation;
public interface IForgeRegistryEntry<V>{V setRegistryName(ResourceLocation n); ResourceLocation getRegistryName(); Class<V> getRegistryType();}
