package uc.dependencias;

import java.lang.reflect.Method;

import net.minecraft.entity.player.EntityPlayer;

public class EntityNave {
    public static void mensagem(EntityPlayer jogador, String texto) {
        if (jogador == null || texto == null) {
            return;
        }
        try {
            Class<?> textClass = Class.forName("net.minecraft.util.text.TextComponentString");
            Object componente = textClass.getConstructor(String.class).newInstance(texto);
            Class<?> componentInterface = Class.forName("net.minecraft.util.text.ITextComponent");
            Method send = jogador.getClass().getMethod("func_145747_a", componentInterface);
            send.invoke(jogador, componente);
        } catch (Throwable t) {
            System.out.println("[UC-DEPENDENCIAS] " + texto);
        }
    }
}
