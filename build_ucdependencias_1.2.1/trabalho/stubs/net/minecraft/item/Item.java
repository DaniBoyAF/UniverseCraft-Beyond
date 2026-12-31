package net.minecraft.item;
import net.minecraft.creativetab.CreativeTabs; import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.IForgeRegistryEntry;
public class Item implements IForgeRegistryEntry<Item>{
 public Item func_77637_a(CreativeTabs t){return this;}
 public Item setRegistryName(ResourceLocation n){return this;}
 public IForgeRegistryEntry<Item> setRegistryName(String n){return this;}
 public ResourceLocation getRegistryName(){return null;}
 public Class<Item> getRegistryType(){return Item.class;}
}
