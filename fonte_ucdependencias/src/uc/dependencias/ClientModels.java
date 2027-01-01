package uc.dependencias;

import java.lang.reflect.Method;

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
                DependenciasMod.itemHeavyRocketEngine,
                DependenciasMod.itemIonEngine,
                DependenciasMod.itemSublightEngine,
                DependenciasMod.itemBlocoCanos
            };
            String[] nomes = new String[] { "rocket_engine", "rocket_booster", "heavy_rocket_engine",
                    "ion_engine", "sublight_engine", "bloco_canos" };
            for (int i = 0; i < itens.length; i++) {
                Object loc = mrl.getConstructor(String.class, String.class)
                        .newInstance("ucdependencias:" + nomes[i], "inventory");
                setModel.invoke(null, itens[i], Integer.valueOf(0), loc);
            }
            for (int i = 0; i < 4; i++) {
                Object loc = mrl.getConstructor(String.class, String.class)
                        .newInstance("ucdependencias:" + DependenciasMod.MOTORES_TIER[i], "inventory");
                setModel.invoke(null, DependenciasMod.itensMotoresTier[i], Integer.valueOf(0), loc);
            }
            for (int i = 0; i < DependenciasMod.BLINDAGENS.length; i++) {
                Object loc = mrl.getConstructor(String.class, String.class)
                        .newInstance("ucdependencias:" + DependenciasMod.BLINDAGENS[i], "inventory");
                setModel.invoke(null, DependenciasMod.itensBlindagem[i], Integer.valueOf(0), loc);
            }
            for (int i = 0; i < 3; i++) {
                Object loc = mrl.getConstructor(String.class, String.class)
                        .newInstance("ucdependencias:" + DependenciasMod.CANOS_NOVOS[i], "inventory");
                setModel.invoke(null, DependenciasMod.itensCanosNovos[i], Integer.valueOf(0), loc);
            }
            Object locManche = mrl.getConstructor(String.class, String.class)
                    .newInstance("ucdependencias:manche_nave", "inventory");
            setModel.invoke(null, DependenciasMod.itemMancheNave, Integer.valueOf(0), locManche);
            String[] aneis = new String[] { "anel_gelo_saturno", "anel_rocha_saturno" };
            Object[] itensAneis = new Object[] { DependenciasMod.itemAnelGelo, DependenciasMod.itemAnelRocha };
            for (int i = 0; i < aneis.length; i++) {
                Object loc = mrl.getConstructor(String.class, String.class)
                        .newInstance("ucdependencias:" + aneis[i], "inventory");
                setModel.invoke(null, itensAneis[i], Integer.valueOf(0), loc);
            }
            registrarRenderNave();
            System.out.println("[UC-DEPENDENCIAS] modelos dos motores, blindagens, canos e manche registrados (inventory).");
        } catch (Throwable t) {
            System.out.println("[UC-DEPENDENCIAS] ERRO ao registrar modelos dos motores: " + t);
            t.printStackTrace();
        }
    }

    /** Render da entidade da nave (proprio, sem DaVinci). */
    private static void registrarRenderNave() {
        try {
            Class<?> rr = Class.forName("net.minecraftforge.fml.client.registry.RenderingRegistry");
            Class<?> factory = Class.forName("net.minecraftforge.fml.client.registry.IRenderFactory");
            Object fabrica = java.lang.reflect.Proxy.newProxyInstance(
                    ClientModels.class.getClassLoader(), new Class<?>[] { factory },
                    new java.lang.reflect.InvocationHandler() {
                        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                            // v2.2.5: hashCode/equals/toString seguros.
                            // Antes retornavam null: hashCode/equals
                            // estouravam NullPointerException no unboxing
                            // se o proxy fosse pra um HashMap/Set, e
                            // toString recursivo quebraria log/debug.
                            String nome = method.getName();
                            if ("createRenderFor".equals(nome)) {
                                return new RenderNave((net.minecraft.client.renderer.entity.RenderManager) args[0]);
                            }
                            if ("hashCode".equals(nome)) {
                                return Integer.valueOf(System.identityHashCode(proxy));
                            }
                            if ("equals".equals(nome)) {
                                return Boolean.valueOf(args != null && args.length == 1 && proxy == args[0]);
                            }
                            if ("toString".equals(nome)) {
                                return "RenderNaveFactoryProxy";
                            }
                            Class<?> retorno = method.getReturnType();
                            if (retorno == boolean.class) return Boolean.FALSE;
                            if (retorno.isPrimitive()) return Integer.valueOf(0);
                            return null;
                        }
                    });
            rr.getMethod("registerEntityRenderingHandler", Class.class, factory)
                    .invoke(null, EntityNave.class, fabrica);
            System.out.println("[UC-DEPENDENCIAS] render da nave registrado.");
        } catch (Throwable t) {
            System.out.println("[UC-DEPENDENCIAS] ERRO ao registrar render da nave: " + t);
            t.printStackTrace();
        }
    }
}
