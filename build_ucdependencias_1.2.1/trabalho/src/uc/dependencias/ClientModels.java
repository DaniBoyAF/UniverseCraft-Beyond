package uc.dependencias;

import java.lang.reflect.Method;
import net.minecraft.item.Item;

import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Registro dos modelos de inventario dos motores (lado cliente). */
@Mod.EventBusSubscriber(value = Side.CLIENT, modid = "ucdependencias")
public class ClientModels {

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        try {
            Class<?> modelLoader = Class.forName("net.minecraftforge.client.model.ModelLoader");
            Class<?> mrl = Class.forName("net.minecraft.client.renderer.block.model.ModelResourceLocation");
            Class<?> itemClass = Class.forName("net.minecraft.item.Item");
            Method setModel = modelLoader.getMethod("setCustomModelResourceLocation",
                    itemClass, int.class, mrl);
            Object[] itens = new Object[] {
                DependenciasMod.itemRocketEngine,
                DependenciasMod.itemRocketBooster,
                DependenciasMod.itemHeavyRocketEngine
            };
            String[] nomes = new String[] { "rocket_engine", "rocket_booster", "heavy_rocket_engine" };
            for (int i = 0; i < itens.length; i++) {
                Object loc = mrl.getConstructor(String.class, String.class)
                        .newInstance("ucdependencias:" + nomes[i], "inventory");
                setModel.invoke(null, itens[i], Integer.valueOf(0), loc);
            }
            for (int i = 0; i < 9; i++) {
                Object loc = mrl.getConstructor(String.class, String.class)
                        .newInstance("ucdependencias:" + DependenciasMod.BLINDAGENS[i], "inventory");
                setModel.invoke(null, DependenciasMod.itensBlindagem[i], Integer.valueOf(0), loc);
            }
            String[] bombas = {"bomba_nuclear", "bomba_antimateria", "leviata"};
            Item[] itensBombas = {
                DependenciasMod.itemBombaNuclear,
                DependenciasMod.itemBombaAntimateria,
                DependenciasMod.itemLeviata
            };
            for (int i = 0; i < bombas.length; i++) {
                Object loc = mrl.getConstructor(String.class, String.class)
                        .newInstance("ucdependencias:" + bombas[i], "inventory");
                setModel.invoke(null, itensBombas[i], Integer.valueOf(0), loc);
            }
            System.out.println("[UC-DEPENDENCIAS] modelos dos motores e blindagens registrados (inventory).");
        } catch (Throwable t) {
            System.out.println("[UC-DEPENDENCIAS] ERRO ao registrar modelos dos motores: " + t);
            t.printStackTrace();
        }
    }
}
