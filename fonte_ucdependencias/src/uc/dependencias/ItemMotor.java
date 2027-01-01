package uc.dependencias;

import java.lang.reflect.Method;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * Item do bloco de motor, com tooltip mostrando o combustivel do tier.
 * Texto vem do lang (tooltip.ucdependencias.<nome>.<n>), resolvido por
 * reflection no I18n do cliente pra nao quebrar em servidor dedicado.
 * addInformation = func_77624_a (SRG, MCP stable-39).
 */
public class ItemMotor extends ItemBlock {

    private final String[] chavesTooltip;

    public ItemMotor(Block bloco, String nome) {
        super(bloco);
        this.chavesTooltip = new String[] {
            "tooltip.ucdependencias." + nome + ".1",
            "tooltip.ucdependencias." + nome + ".2",
            "tooltip.ucdependencias." + nome + ".3",
            "tooltip.ucdependencias." + nome + ".4"
        };
    }

    @Override
    public void func_77624_a(ItemStack stack, World world, List<String> tooltip, ITooltipFlag flag) {
        for (int i = 0; i < chavesTooltip.length; i++) {
            String texto = traduzir(chavesTooltip[i]);
            if (texto != null && texto.length() > 0 && !texto.equals(chavesTooltip[i])) {
                tooltip.add(texto);
            }
        }
    }

    private static String traduzir(String chave) {
        try {
            Class<?> i18n = Class.forName("net.minecraft.client.resources.I18n");
            Method format = i18n.getMethod("func_135052_a", String.class, Object[].class);
            Object r = format.invoke(null, chave, new Object[0]);
            return r == null ? null : String.valueOf(r);
        } catch (Throwable t) {
            return null;
        }
    }
}
