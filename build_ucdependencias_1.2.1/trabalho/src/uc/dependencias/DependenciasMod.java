package uc.dependencias;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.command.ICommand;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * UniverseCraft: Beyond - addon de ligacao Galacticraft x HBM (1.12.2).
 *
 * 1) Placa pesada tier 1 do GC exige hbm:plate_steel (prensa do HBM),
 *    trocando a receita do compressor (comportamento da v1.0.0).
 * 2) Moldes/stamps da prensa do HBM com receitas NOVAS usando itens do
 *    Galacticraft (assets/ucdependencias/recipes/stamp_*_gc.json):
 *    desh (lingote/comprimido/vara), titanio comprimido/fragmento,
 *    aco comprimido GC, wafer basico (meta 13) e avancado (meta 14).
 *    As receitas originais do HBM nao sao removidas.
 * 3) Motores do GC colocaveis em qualquer superficie (chao/parede/teto):
 *    ucdependencias:rocket_engine (galacticraftcore:engine meta 0),
 *    rocket_booster (engine meta 1) e heavy_rocket_engine
 *    (galacticraftplanets:item_basic_asteroids meta 1), com receita
 *    shapeless de ida e volta pro item original. Modelo 3D em elements
 *    (JSON), textura recortada dos sprites originais do jar do GC.
 * 4) Altura: bloco continua limitado a y<=255 (limite da 1.12.2, sem
 *    Cubic Chunks). Entidade nao tem esse limite (o foguete do GC sobe
 *    ate y=1200 antes de trocar de dimensao). Comando /ucaltura [y]
 *    (padrao e teto 1000) teleporta o proprio jogador pra testar
 *    ficar/voar ate 1000 sem bloco la em cima.
 *
 * Metas conferidos no bytecode do Galacticraft-1.12.2-4.0.7:
 * basic_item: 8 aluminio comp., 9 aco comp., 10 bronze comp.,
 * 13 wafer basico, 14 wafer avancado. item_basic_mars: 1 vara de desh,
 * 2 lingote de desh, 5 desh comprimido. item_basic_asteroids:
 * 1 motor pesado (engine_t2), 4 fragmento de titanio, 6 titanio comp.
 */
@Mod(modid = "ucdependencias", name = "UniverseCraft Dependencias", version = "1.2.1",
        dependencies = "required-after:galacticraftcore;required-after:galacticraftplanets;required-after:hbm",
        acceptableRemoteVersions = "*")
@Mod.EventBusSubscriber(modid = "ucdependencias")
public class DependenciasMod {

    public static final TabUniverseCraft TAB = new TabUniverseCraft();
    static BlockMotor rocketEngine;
    static BlockMotor rocketBooster;
    static BlockMotor heavyRocketEngine;
    static Item itemRocketEngine;
    static Item itemRocketBooster;
    static Item itemHeavyRocketEngine;
    static BlockBombaHbm bombaNuclear;
    static BlockBombaHbm bombaAntimateria;
    static BlockBombaHbm leviata;
    static Item itemBombaNuclear;
    static Item itemBombaAntimateria;
    static Item itemLeviata;
    static final String[] BLINDAGENS = {"blindagem_madeira","blindagem_ferro","blindagem_aluminio","blindagem_aco","blindagem_titanio","blindagem_desh","blindagem_chumbo","blindagem_termica","blindagem_suprema"};
    static final float[] BLIND_DUREZA = {2F,5F,6F,10F,15F,20F,12F,14F,30F};
    static final float[] BLIND_RESIST = {5F,15F,20F,40F,80F,150F,60F,70F,600F};
    static BlockBlindagem[] blindagens = new BlockBlindagem[9];
    static Item[] itensBlindagem = new Item[9];

    private static void log(String msg) {
        System.out.println("[UC-DEPENDENCIAS] " + msg);
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        try {
            Class<?> gameRegistry = Class.forName("net.minecraftforge.fml.common.registry.GameRegistry");
            Method regTE = gameRegistry.getMethod("registerTileEntity",
                    Class.class, String.class);
            regTE.invoke(null, TileEntityBombaHbm.Nuclear.class, "ucdependencias:bomba_nuclear");
            regTE.invoke(null, TileEntityBombaHbm.Antimateria.class, "ucdependencias:bomba_antimateria");
            regTE.invoke(null, TileEntityBombaHbm.Gigaton30.class, "ucdependencias:leviata");
            log("tile entities das bombas registradas.");
        } catch (Throwable t) {
            log("ERRO ao registrar tile entities das bombas: " + t);
            t.printStackTrace();
        }
    }

    // ---------- registro dos blocos/itens dos motores ----------

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        rocketEngine = new BlockMotor("rocket_engine", 0.4375D);
        rocketBooster = new BlockMotor("rocket_booster", 0.375D);
        heavyRocketEngine = new BlockMotor("heavy_rocket_engine", 0.46875D);
        event.getRegistry().register(rocketEngine);
        event.getRegistry().register(rocketBooster);
        event.getRegistry().register(heavyRocketEngine);
        for (int i = 0; i < 9; i++) {
            blindagens[i] = new BlockBlindagem(BLINDAGENS[i], BLIND_DUREZA[i], BLIND_RESIST[i]);
            event.getRegistry().register(blindagens[i]);
        }
        bombaNuclear = new BlockBombaHbm("bomba_nuclear", BlockBombaHbm.NUCLEAR, 8.0F, 40.0F);
        bombaAntimateria = new BlockBombaHbm("bomba_antimateria", BlockBombaHbm.ANTIMATERIA, 14.0F, 120.0F);
        leviata = new BlockBombaHbm("leviata", BlockBombaHbm.GIGATON_30, 20.0F, 300.0F);
        event.getRegistry().register(bombaNuclear);
        event.getRegistry().register(bombaAntimateria);
        event.getRegistry().register(leviata);
        log("9 blocos de blindagem registrados na aba UniverseCraft.");
        log("blocos de motor registrados: ucdependencias:rocket_engine, "
                + "ucdependencias:rocket_booster, ucdependencias:heavy_rocket_engine");
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        itemRocketEngine = new ItemBlock(rocketEngine);
        itemRocketEngine.setRegistryName("ucdependencias:rocket_engine");
        itemRocketEngine.func_77637_a(TAB);
        itemRocketBooster = new ItemBlock(rocketBooster);
        itemRocketBooster.setRegistryName("ucdependencias:rocket_booster");
        itemRocketBooster.func_77637_a(TAB);
        itemHeavyRocketEngine = new ItemBlock(heavyRocketEngine);
        itemHeavyRocketEngine.setRegistryName("ucdependencias:heavy_rocket_engine");
        itemHeavyRocketEngine.func_77637_a(TAB);
        event.getRegistry().register(itemRocketEngine);
        event.getRegistry().register(itemRocketBooster);
        event.getRegistry().register(itemHeavyRocketEngine);
        for (int i = 0; i < 9; i++) {
            itensBlindagem[i] = new ItemBlock(blindagens[i]);
            itensBlindagem[i].setRegistryName("ucdependencias:" + BLINDAGENS[i]);
            itensBlindagem[i].func_77637_a(TAB);
            event.getRegistry().register(itensBlindagem[i]);
        }
        itemBombaNuclear = new ItemBlock(bombaNuclear);
        itemBombaNuclear.setRegistryName("ucdependencias:bomba_nuclear");
        itemBombaNuclear.func_77637_a(TAB);
        event.getRegistry().register(itemBombaNuclear);
        itemBombaAntimateria = new ItemBlock(bombaAntimateria);
        itemBombaAntimateria.setRegistryName("ucdependencias:bomba_antimateria");
        itemBombaAntimateria.func_77637_a(TAB);
        event.getRegistry().register(itemBombaAntimateria);
        itemLeviata = new ItemBlock(leviata);
        itemLeviata.setRegistryName("ucdependencias:leviata");
        itemLeviata.func_77637_a(TAB);
        event.getRegistry().register(itemLeviata);
        log("itens dos blocos de motor e blindagens registrados.");
    }

    // ---------- pos-init: conferencia de IDs + placa pesada ----------

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        try {
            conferirIds();
        } catch (Throwable t) {
            log("ERRO na conferencia de IDs: " + t);
            t.printStackTrace();
        }
        try {
            aplicarPlacaPesada();
        } catch (Throwable t) {
            log("ERRO ao aplicar placa pesada (receita original mantida): " + t);
            t.printStackTrace();
        }
    }

    private void conferirIds() throws Exception {
        String[] conferir = new String[] {
            "hbm:plate_steel", "hbm:machine_press", "hbm:machine_epress",
            "hbm:stamp_obsidian_flat", "hbm:stamp_obsidian_plate", "hbm:stamp_obsidian_wire", "hbm:stamp_obsidian_circuit",
            "hbm:stamp_schrabidium_flat",
            "hbm:stamp_titanium_flat", "hbm:stamp_titanium_plate", "hbm:stamp_titanium_wire", "hbm:stamp_titanium_circuit",
            "hbm:stamp_steel_flat", "hbm:stamp_steel_plate", "hbm:stamp_steel_wire", "hbm:stamp_steel_circuit",
            "galacticraftcore:heavy_plating", "galacticraftcore:basic_item", "galacticraftcore:engine",
            "galacticraftplanets:item_basic_mars", "galacticraftplanets:item_basic_asteroids",
            "ucdependencias:rocket_engine", "ucdependencias:rocket_booster", "ucdependencias:heavy_rocket_engine",
            "ucdependencias:bomba_nuclear", "ucdependencias:bomba_antimateria", "ucdependencias:leviata"
        };
        for (int i = 0; i < conferir.length; i++) {
            log("item " + conferir[i] + " -> " + (item(conferir[i]) != null ? "OK" : "NAO ENCONTRADO"));
        }
        // Dump de tudo que tem "stamp" no registro (prova dos IDs reais do HBM)
        Set<?> chaves = chavesRegistro("ITEMS");
        List<String> stamps = new ArrayList<String>();
        for (Object k : chaves) {
            String s = String.valueOf(k);
            if (s.contains("stamp")) {
                stamps.add(s);
            }
        }
        Collections.sort(stamps);
        log("itens com 'stamp' no registro (" + stamps.size() + "): " + stamps);
        // Receitas nossas que entraram
        Set<?> receitas = chavesRegistro("RECIPES");
        List<String> nossas = new ArrayList<String>();
        for (Object k : receitas) {
            String s = String.valueOf(k);
            if (s.startsWith("ucdependencias:")) {
                nossas.add(s);
            }
        }
        Collections.sort(nossas);
        log("receitas ucdependencias registradas (" + nossas.size() + "): " + nossas);
        log("altura: bloco max y=255 (1.12.2); entidade/foguete sem esse limite; comando /ucaltura [0-1000].");
    }

    private Set<?> chavesRegistro(String campo) throws Exception {
        Class<?> registries = Class.forName("net.minecraftforge.fml.common.registry.ForgeRegistries");
        Object reg = registries.getField(campo).get(null);
        Method getKeys = reg.getClass().getMethod("getKeys");
        return (Set<?>) getKeys.invoke(reg);
    }

    private void aplicarPlacaPesada() throws Exception {
        boolean companion = false;
        try {
            Class<?> loader = Class.forName("net.minecraftforge.fml.common.Loader");
            Method isLoaded = loader.getMethod("isModLoaded", String.class);
            companion = Boolean.TRUE.equals(isLoaded.invoke(null, "hbmgccompanion"));
        } catch (Throwable t) {
            log("nao consegui conferir o hbmgccompanion: " + t);
        }
        log("hbmgccompanion (refinaria GC so com querosene do HBM) presente: " + companion);

        Object heavyPlating = item("galacticraftcore:heavy_plating");
        Object basicItem = item("galacticraftcore:basic_item");
        Object plateSteel = item("hbm:plate_steel");
        if (heavyPlating == null || basicItem == null || plateSteel == null) {
            log("ERRO: item essencial nao encontrado, receita original da placa pesada MANTIDA.");
            return;
        }

        Class<?> compressor = Class.forName("micdoodle8.mods.galacticraft.api.recipe.CompressorRecipes");
        Method getRecipeList = compressor.getMethod("getRecipeList");
        Method removeRecipe = compressor.getMethod("removeRecipe", stackClass());
        Method addRecipe = compressor.getMethod("addRecipe", stackClass(), Object[].class);
        Method getRecipes = compressor.getMethod("getRecipes", stackClass());

        List<?> antes = (List<?>) getRecipeList.invoke(null);
        log("receitas do compressor antes: " + antes.size());
        removeRecipe.invoke(null, stack(heavyPlating, 2, 0));
        removeRecipe.invoke(null, stack(heavyPlating, 1, 0));
        Object[] ingredientes = new Object[] {
            "HYZ", "HYZ",
            Character.valueOf('H'), stack(plateSteel, 1, 0),
            Character.valueOf('Y'), stack(basicItem, 1, 8),
            Character.valueOf('Z'), stack(basicItem, 1, 10)
        };
        addRecipe.invoke(null, stack(heavyPlating, 2, 0), ingredientes);
        List<?> depois = (List<?>) getRecipeList.invoke(null);
        List<?> daPlaca = (List<?>) getRecipes.invoke(null, stack(heavyPlating, 2, 0));
        log("receitas do compressor depois: " + depois.size());
        log("receitas de heavy_plating no compressor agora: " + daPlaca.size()
                + " (esperado: 1, a nova com hbm:plate_steel)");
        log("OK: placa pesada tier 1 agora exige hbm:plate_steel (prensa do HBM).");
    }

    // ---------- comando /ucaltura (teste de altura 1000) ----------

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        try {
            ClassLoader cl = DependenciasMod.class.getClassLoader();
            Object comando = Proxy.newProxyInstance(cl, new Class<?>[] { ICommand.class },
                    new ComandoAltura());
            event.registerServerCommand((ICommand) comando);
            log("comando /ucaltura registrado (teleporta o proprio jogador, teto y=1000).");
        } catch (Throwable t) {
            log("ERRO ao registrar /ucaltura: " + t);
            t.printStackTrace();
        }
    }

    private static class ComandoAltura implements InvocationHandler {
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String nome = method.getName();
            if ("func_71517_b".equals(nome)) {           // getName
                return "ucaltura";
            }
            if ("func_71518_a".equals(nome)) {           // getUsage
                return "/ucaltura [altura 0-1000]";
            }
            if ("func_71514_a".equals(nome)) {           // getAliases
                return Collections.emptyList();
            }
            if ("func_184882_a".equals(nome)) {          // checkPermission (so teleporta a si mesmo)
                return Boolean.TRUE;
            }
            if ("func_184883_a".equals(nome)) {          // getTabCompletions
                return Collections.emptyList();
            }
            if ("func_82358_a".equals(nome)) {           // isUsernameIndex
                return Boolean.FALSE;
            }
            if ("compareTo".equals(nome)) {
                return Integer.valueOf(0);
            }
            if ("func_184881_a".equals(nome)) {          // execute(server, sender, args)
                executar(args[1], (String[]) args[2]);
                return null;
            }
            if ("toString".equals(nome)) {
                return "ucaltura";
            }
            if ("hashCode".equals(nome)) {
                return Integer.valueOf(System.identityHashCode(proxy));
            }
            if ("equals".equals(nome)) {
                return Boolean.valueOf(proxy == args[0]);
            }
            return null;
        }

        private void executar(Object sender, String[] args) {
            double altura = 1000.0D;
            if (args != null && args.length > 0) {
                try {
                    altura = Double.parseDouble(args[0]);
                } catch (NumberFormatException e) {
                    mensagem(sender, "Uso: /ucaltura [altura 0-1000]");
                    return;
                }
            }
            if (altura > 1000.0D) {
                altura = 1000.0D;
            }
            if (altura < 0.0D) {
                altura = 0.0D;
            }
            try {
                double x = campoDouble(sender, "field_70165_t"); // posX
                double z = campoDouble(sender, "field_70161_v"); // posZ
                try {
                    Method m = metodo(sender.getClass(), "func_70634_a",
                            double.class, double.class, double.class); // setPositionAndUpdate
                    m.invoke(sender, Double.valueOf(x), Double.valueOf(altura), Double.valueOf(z));
                } catch (NoSuchMethodException e) {
                    Method m = metodo(sender.getClass(), "func_70107_b",
                            double.class, double.class, double.class); // setPosition
                    m.invoke(sender, Double.valueOf(x), Double.valueOf(altura), Double.valueOf(z));
                }
                mensagem(sender, "Altura y=" + (int) altura
                        + ". Bloco so vai ate y=255 na 1.12.2, mas entidade/jogador/foguete nao tem esse limite."
                        + " Sem voo criativo voce cai - cuidado.");
                log("/ucaltura -> y=" + altura);
            } catch (Throwable t) {
                log("ERRO no /ucaltura: " + t);
                mensagem(sender, "Nao consegui teleportar: " + t);
            }
        }

        private double campoDouble(Object obj, String campo) throws Exception {
            Class<?> c = obj.getClass();
            while (c != null) {
                try {
                    Field f = c.getDeclaredField(campo);
                    f.setAccessible(true);
                    return f.getDouble(obj);
                } catch (NoSuchFieldException e) {
                    c = c.getSuperclass();
                }
            }
            throw new NoSuchFieldException(campo);
        }

        private Method metodo(Class<?> c, String nome, Class<?>... params) throws Exception {
            while (c != null) {
                try {
                    Method m = c.getDeclaredMethod(nome, params);
                    m.setAccessible(true);
                    return m;
                } catch (NoSuchMethodException e) {
                    c = c.getSuperclass();
                }
            }
            throw new NoSuchMethodException(nome);
        }

        private void mensagem(Object sender, String texto) {
            try {
                Class<?> tcs = Class.forName("net.minecraft.util.text.TextComponentString");
                Object comp = tcs.getConstructor(String.class).newInstance(texto);
                Class<?> itc = Class.forName("net.minecraft.util.text.ITextComponent");
                metodo(sender.getClass(), "func_145747_a", itc).invoke(sender, comp);
            } catch (Throwable t) {
                log("mensagem /ucaltura: " + texto);
            }
        }
    }

    // ---------- util reflection (igual v1.0.0) ----------

    private Class<?> stackClass() throws Exception {
        return Class.forName("net.minecraft.item.ItemStack");
    }

    private Object stack(Object item, int count, int meta) throws Exception {
        Class<?> itemClass = Class.forName("net.minecraft.item.Item");
        Constructor<?> ctor = stackClass().getConstructor(itemClass, int.class, int.class);
        return ctor.newInstance(item, Integer.valueOf(count), Integer.valueOf(meta));
    }

    private Object item(String id) {
        try {
            String[] partes = id.split(":", 2);
            Class<?> rlClass = Class.forName("net.minecraft.util.ResourceLocation");
            Object rl = rlClass.getConstructor(String.class, String.class)
                    .newInstance(partes[0], partes[1]);
            Class<?> registries = Class.forName("net.minecraftforge.fml.common.registry.ForgeRegistries");
            Object items = registries.getField("ITEMS").get(null);
            Method getValue = items.getClass().getMethod("getValue", rlClass);
            return getValue.invoke(items, rl);
        } catch (Throwable t) {
            log("falha ao buscar " + id + ": " + t);
            return null;
        }
    }
}
