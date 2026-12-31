package uc.dependencias;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
public class TabUniverseCraft extends CreativeTabs {
    public TabUniverseCraft() { super("universecraft"); }
    @Override public ItemStack func_78016_d() { // getTabIconItem
        return DependenciasMod.itemRocketEngine != null
            ? new ItemStack(DependenciasMod.itemRocketEngine) : ItemStack.field_190927_a;
    }
}
