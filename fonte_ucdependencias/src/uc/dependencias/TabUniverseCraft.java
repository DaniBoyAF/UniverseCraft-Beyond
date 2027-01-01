package uc.dependencias;

import java.util.Collections;
import java.util.Comparator;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;

/**
 * Aba UniverseCraft na ordem pedida pelo Daniel: Tier 1, booster,
 * pesado, ionico, sub-luz, Tier 4 fissao, Tier 5 Orion, Tier 6 fusao,
 * Tier 7 antimateria, depois as blindagens e o bloco de canos.
 * displayAllRelevantItems = func_78018_a (SRG).
 */
public class TabUniverseCraft extends CreativeTabs {

    private static final String[] ORDEM = {
        "rocket_engine", "rocket_booster", "heavy_rocket_engine",
        "ion_engine", "sublight_engine",
        "tier4_fission_engine", "tier5_orion_engine",
        "tier6_fusion_engine", "tier7_antimatter_engine",
        "blindagem_madeira", "blindagem_ferro", "blindagem_aluminio",
        "blindagem_aco", "blindagem_titanio", "blindagem_desh",
        "blindagem_termica", "blindagem_suprema",
        "bloco_canos", "cano_titanio", "cano_desh_protegido", "cano_energia",
        "manche_nave", "anel_gelo_saturno", "anel_rocha_saturno"
    };

    public TabUniverseCraft() {
        super("universecraft");
    }

    @Override
    public ItemStack func_78016_d() { // getTabIconItem
        return DependenciasMod.itemRocketEngine != null
                ? new ItemStack(DependenciasMod.itemRocketEngine) : ItemStack.field_190927_a;
    }

    @Override
    public void func_78018_a(NonNullList<ItemStack> lista) { // displayAllRelevantItems
        super.func_78018_a(lista);
        Collections.sort(lista, new Comparator<ItemStack>() {
            public int compare(ItemStack a, ItemStack b) {
                return posicao(a) - posicao(b);
            }
        });
    }

    private static int posicao(ItemStack stack) {
        try {
            String id = String.valueOf(stack.func_77973_b().getRegistryName());
            for (int i = 0; i < ORDEM.length; i++) {
                if (id.equals("ucdependencias:" + ORDEM[i])) {
                    return i;
                }
            }
        } catch (Throwable t) {
            // item sem nome vai pro fim
        }
        return ORDEM.length;
    }
}
