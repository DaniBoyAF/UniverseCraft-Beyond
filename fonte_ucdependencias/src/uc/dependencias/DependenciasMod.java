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
@Mod(modid = "ucdependencias", name = "UniverseCraft Dependencias", version = "2.3.4",
        dependencies = "required-after:galacticraftcore;required-after:galacticraftplanets;required-after:hbm;after:galaxyspace",
        acceptableRemoteVersions = "*")
@Mod.EventBusSubscriber(modid = "ucdependencias")
public class DependenciasMod {

    public static final TabUniverseCraft TAB = new TabUniverseCraft();
    static BlockMotorTier rocketEngine;
    static BlockMotorTier rocketBooster;
    static BlockMotorTier heavyRocketEngine;
    static BlockMotorTier ionEngine;
    static BlockMotorTier sublightEngine;
    static BlockCanos blocoCanos;
    static BlockManche mancheNave;
    static BlockAnel anelGelo;
    static BlockAnel anelRocha;
    static Item itemAnelGelo;
    static Item itemAnelRocha;
    static Item itemMancheNave;
    static final String[] CANOS_NOVOS = {"cano_titanio","cano_desh_protegido","cano_energia"};
    static BlockCanoNovo[] canosNovos = new BlockCanoNovo[3];
    static Item[] itensCanosNovos = new Item[3];
    static final String[] MOTORES_TIER = {"tier4_fission_engine","tier5_orion_engine","tier6_fusion_engine","tier7_antimatter_engine"};
    static BlockMotorTier[] motoresTier = new BlockMotorTier[4];
    static Item[] itensMotoresTier = new Item[4];
    static Item itemRocketEngine;
    static Item itemRocketBooster;
    static Item itemHeavyRocketEngine;
    static Item itemIonEngine;
    static Item itemSublightEngine;
    static Item itemBlocoCanos;
    static final String[] BLINDAGENS = {"blindagem_madeira","blindagem_ferro","blindagem_aluminio","blindagem_aco","blindagem_titanio","blindagem_desh","blindagem_termica","blindagem_suprema"};
    static final float[] BLIND_DUREZA = {2F,5F,6F,10F,15F,20F,14F,30F};
    static final float[] BLIND_RESIST = {5F,15F,20F,40F,80F,150F,70F,600F};
    static BlockBlindagem[] blindagens = new BlockBlindagem[BLINDAGENS.length];
    static Item[] itensBlindagem = new Item[BLINDAGENS.length];

    private static void log(String msg) {
        System.out.println("[UC-DEPENDENCIAS] " + msg);
    }

    // ---------- registro dos blocos/itens dos motores ----------

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        rocketEngine = new BlockMotorTier("rocket_engine", 1, 0.4375D);
        rocketBooster = new BlockMotorTier("rocket_booster", 2, 0.375D);
        heavyRocketEngine = new BlockMotorTier("heavy_rocket_engine", 3, 0.46875D);
        ionEngine = new BlockMotorTier("ion_engine", CombustivelTier.IONICO, 0.4375D);
        sublightEngine = new BlockMotorTier("sublight_engine", 9, 0.46875D);
        blocoCanos = new BlockCanos();
        for (int i = 0; i < 4; i++) {
            motoresTier[i] = new BlockMotorTier(MOTORES_TIER[i], i + 4);
        }
        // Ordem da aba UniverseCraft (pedido do Daniel): Tier1, booster,
        // pesado, ionico, sub-luz, Tier4-7, blindagens, bloco de canos.
        event.getRegistry().register(rocketEngine);
        event.getRegistry().register(rocketBooster);
        event.getRegistry().register(heavyRocketEngine);
        event.getRegistry().register(ionEngine);
        event.getRegistry().register(sublightEngine);
        for (int i = 0; i < 4; i++) {
            event.getRegistry().register(motoresTier[i]);
        }
        for (int i = 0; i < BLINDAGENS.length; i++) {
            blindagens[i] = new BlockBlindagem(BLINDAGENS[i], BLIND_DUREZA[i], BLIND_RESIST[i]);
            event.getRegistry().register(blindagens[i]);
        }
        event.getRegistry().register(blocoCanos);
        canosNovos[0] = new BlockCanoNovo(CANOS_NOVOS[0], BlockCanoNovo.TITANIO, 12.0F, 80.0F);
        canosNovos[1] = new BlockCanoNovo(CANOS_NOVOS[1], BlockCanoNovo.DESH, 16.0F, 600.0F);
        canosNovos[2] = new BlockCanoNovo(CANOS_NOVOS[2], BlockCanoNovo.ENERGIA, 16.0F, 600.0F);
        for (int i = 0; i < 3; i++) {
            event.getRegistry().register(canosNovos[i]);
        }
        mancheNave = new BlockManche();
        event.getRegistry().register(mancheNave);
        anelGelo = new BlockAnel("anel_gelo_saturno", true);
        anelRocha = new BlockAnel("anel_rocha_saturno", false);
        event.getRegistry().register(anelGelo);
        event.getRegistry().register(anelRocha);
        log("blocos dos aneis de Saturno registrados: anel_gelo_saturno, anel_rocha_saturno (textura original GalaxySpace).");
        log("manche da nave registrado (proprio, sem DaVinci): monte bloco a bloco, clique e vira entidade pilotavel.");
        log("sem bloco conector novo: fio de aluminio GC liga direto no motor (IEnergyHandlerGC) e cano de fluido GC direto no tanque do motor.");
        log("canos novos registrados: cano_titanio, cano_desh_protegido, cano_energia (energia Forge Energy, Tier 3 pra cima).");
        log(BLINDAGENS.length + " blocos de blindagem registrados na aba UniverseCraft (sem blindagem anti-radiacao nossa: defesa e bloco do HBM).");
        log("blocos de motor registrados: ucdependencias:rocket_engine, "
                + "ucdependencias:rocket_booster, ucdependencias:heavy_rocket_engine, "
                + "ucdependencias:ion_engine, ucdependencias:sublight_engine, "
                + "ucdependencias:bloco_canos, ucdependencias:tier4_fission_engine, "
                + "ucdependencias:tier5_orion_engine, ucdependencias:tier6_fusion_engine, "
                + "ucdependencias:tier7_antimatter_engine");
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        itemRocketEngine = new ItemMotor(rocketEngine, "rocket_engine");
        itemRocketEngine.setRegistryName("ucdependencias:rocket_engine");
        itemRocketEngine.func_77637_a(TAB);
        itemRocketBooster = new ItemMotor(rocketBooster, "rocket_booster");
        itemRocketBooster.setRegistryName("ucdependencias:rocket_booster");
        itemRocketBooster.func_77637_a(TAB);
        itemHeavyRocketEngine = new ItemMotor(heavyRocketEngine, "heavy_rocket_engine");
        itemHeavyRocketEngine.setRegistryName("ucdependencias:heavy_rocket_engine");
        itemHeavyRocketEngine.func_77637_a(TAB);
        itemIonEngine = new ItemMotor(ionEngine, "ion_engine");
        itemIonEngine.setRegistryName("ucdependencias:ion_engine");
        itemIonEngine.func_77637_a(TAB);
        itemSublightEngine = new ItemMotor(sublightEngine, "sublight_engine");
        itemSublightEngine.setRegistryName("ucdependencias:sublight_engine");
        itemSublightEngine.func_77637_a(TAB);
        itemBlocoCanos = new ItemBlock(blocoCanos);
        itemBlocoCanos.setRegistryName("ucdependencias:bloco_canos");
        itemBlocoCanos.func_77637_a(TAB);
        for (int i = 0; i < 4; i++) {
            itensMotoresTier[i] = new ItemMotor(motoresTier[i], MOTORES_TIER[i]);
            itensMotoresTier[i].setRegistryName("ucdependencias:" + MOTORES_TIER[i]);
            itensMotoresTier[i].func_77637_a(TAB);
        }
        // Mesma ordem da aba: motores, Tier4-7, blindagens, canos por ultimo
        event.getRegistry().register(itemRocketEngine);
        event.getRegistry().register(itemRocketBooster);
        event.getRegistry().register(itemHeavyRocketEngine);
        event.getRegistry().register(itemIonEngine);
        event.getRegistry().register(itemSublightEngine);
        for (int i = 0; i < 4; i++) {
            event.getRegistry().register(itensMotoresTier[i]);
        }
        for (int i = 0; i < BLINDAGENS.length; i++) {
            itensBlindagem[i] = new ItemBlock(blindagens[i]);
            itensBlindagem[i].setRegistryName("ucdependencias:" + BLINDAGENS[i]);
            itensBlindagem[i].func_77637_a(TAB);
            event.getRegistry().register(itensBlindagem[i]);
        }
        event.getRegistry().register(itemBlocoCanos);
        for (int i = 0; i < 3; i++) {
            itensCanosNovos[i] = new ItemMotor(canosNovos[i], CANOS_NOVOS[i]);
            itensCanosNovos[i].setRegistryName("ucdependencias:" + CANOS_NOVOS[i]);
            itensCanosNovos[i].func_77637_a(TAB);
            event.getRegistry().register(itensCanosNovos[i]);
        }
        itemMancheNave = new ItemMotor(mancheNave, "manche_nave");
        itemMancheNave.setRegistryName("ucdependencias:manche_nave");
        itemMancheNave.func_77637_a(TAB);
        event.getRegistry().register(itemMancheNave);
        itemAnelGelo = new ItemBlock(anelGelo);
        itemAnelGelo.setRegistryName("ucdependencias:anel_gelo_saturno");
        itemAnelGelo.func_77637_a(TAB);
        event.getRegistry().register(itemAnelGelo);
        itemAnelRocha = new ItemBlock(anelRocha);
        itemAnelRocha.setRegistryName("ucdependencias:anel_rocha_saturno");
        itemAnelRocha.func_77637_a(TAB);
        event.getRegistry().register(itemAnelRocha);
        log("itens registrados na ordem da aba: Tier1, booster, pesado, ionico, sub-luz, Tier4, Tier5, Tier6, Tier7, blindagens, bloco de canos.");
    }

    // ---------- pos-init: conferencia de IDs + placa pesada ----------

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        SaturnRings.registrar();
        try {
            Class<?> gr = Class.forName("net.minecraftforge.fml.common.registry.GameRegistry");
            Method regTE = gr.getMethod("registerTileEntity", Class.class, String.class);
            regTE.invoke(null, TileEntityCanos.class, "ucdependencias:bloco_canos");
            regTE.invoke(null, TileEntityMotor.Tier1.class, "ucdependencias:rocket_engine");
            regTE.invoke(null, TileEntityMotor.Tier2.class, "ucdependencias:rocket_booster");
            regTE.invoke(null, TileEntityMotor.Tier3.class, "ucdependencias:heavy_rocket_engine");
            regTE.invoke(null, TileEntityMotor.Sublight.class, "ucdependencias:sublight_engine");
            regTE.invoke(null, TileEntityMotor.Tier4.class, "ucdependencias:tier4_fission_engine");
            regTE.invoke(null, TileEntityMotor.Tier5.class, "ucdependencias:tier5_orion_engine");
            regTE.invoke(null, TileEntityMotor.Tier6.class, "ucdependencias:tier6_fusion_engine");
            regTE.invoke(null, TileEntityMotor.Tier7.class, "ucdependencias:tier7_antimatter_engine");
            regTE.invoke(null, TileEntityMotor.Ionico.class, "ucdependencias:ion_engine");
            regTE.invoke(null, TileEntityCanos.Titanio.class, "ucdependencias:cano_titanio");
            regTE.invoke(null, TileEntityCanos.Desh.class, "ucdependencias:cano_desh_protegido");
            regTE.invoke(null, TileEntityCanoEnergia.class, "ucdependencias:cano_energia");
            try {
                Class<?> er = Class.forName("net.minecraftforge.fml.common.registry.EntityRegistry");
                Class<?> rl = Class.forName("net.minecraft.util.ResourceLocation");
                Object nome = rl.getConstructor(String.class, String.class).newInstance("ucdependencias", "nave");
                er.getMethod("registerModEntity", rl, Class.class, String.class, int.class, Object.class, int.class, int.class, boolean.class)
                        .invoke(null, nome, EntityNave.class, "nave", Integer.valueOf(1), this,
                                Integer.valueOf(128), Integer.valueOf(1), Boolean.TRUE);
                log("entidade ucdependencias:nave registrada (manche proprio, sem DaVinci/MovingWorld).");
            } catch (Throwable t) {
                log("ERRO ao registrar entidade da nave: " + t);
                t.printStackTrace();
            }
            log("v2.2.6 CORRECOES VERIFICACAO: nave nao captura terreno roxs_42bb nem sufixos naturais *_sand/*_stone/*_cobblestone/*_surface*/*_sandstone nem corpo *_block (io/europa/ganymede/callisto/titan/enceladus/pluto/ceres...) nem mossy_cobblestone, sem excluir machine/wire/pipe/decorative/sealable; dummy HBM valida pelo alvo/core (campo target/core/master/parent ou NBT target), sem alvo nao drena consumidora; cano de energia nao empurra de volta pra quem puxou no mesmo tick; cano de fluido usa tanque compativel que aceita (canFill+espaco), fill-only vale com tanque de saida de outro fluido, dreno por tipo com devolucao se vier fluido errado; usePower respeita retorno boolean/numero; mensagem da tempestade solar so com blindagem HBM.");
            log("v2.2.5 CORRECOES AUDITORIA: T6/ionico nao prendem mais item solido (celula/galao abastece pelo clique FluidUtil sem girar); cano empurra pra motor do lado/de cima e compara so tanque compativel; cano de energia sem dummy generico HBM, power int ok, metade da diferenca no horizontal; nave nao captura terreno espacial/cobblestone/sandstone/obsidian e nao duplica bau; RCS confere energia antes do gas e gasta 1x por tick; moverEstrutura atualiza x/y/z do NBT; particulas de servidor; inserirItem respeita NBT e teto da pilha; teto anti-radiacao so bloco HBM; manche na ordem da aba.");
        } catch (Throwable t) {
            log("ERRO ao registrar TileEntityCanos: " + t);
            t.printStackTrace();
        }
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        log("v2.3.4 DESTINO ERRADO CORRIGIDO: aneis de Saturno sem registerDimension manual no preInit (deslocava dimensionTypeIDs em 1 e todo planeta/lua nascia com provider do corpo anterior: asteroide com Marte, Lua com ROXS, ROXS com Barnarda C1); corpo autoRegister=true igual lua do StarMaker, GC registra tipo/dimensao na posicao certa; sem registerPlanet manual; alias StarMaker bodies[0/-28] removido (mascarava o provider trocado na Lua); textura starsources sol/sun incluida (original GC).");
        SaturnRings.posInit();
        repararStarMaker("postInit");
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


    /**
     * Crash 31/12 16:47 (foguete Tier 6 a y=1200, mapa celeste):
     * Galacticraft enumera TODAS as dimensoes possiveis e inicializa a
     * da lua ROXS (-1100); StarMaker WorldProviderBody.genSettings
     * desreferencia MakerUtils.bodies.get(dimension) sem null-check e
     * o DimData nao estava no mapa (Init WE for: moon = fallback).
     * Reparo: se a lua roxs_42bb_i esta registrada e o DimData falta
     * no mapa, recria com os valores do celestialpack e reinsere.
     * v2.3.4: SEM alias 0/-28. O provider da ROXS so pode instanciar
     * em -1100; ele aparecia na Lua (-28) pelo deslocamento de 1 do
     * registro manual dos aneis (corrigido), e o alias fazia a Lua
     * renderizar com ceu/textura da ROXS em vez de crashar.
     */
    private void repararStarMaker(String fase) {
        try {
            Class<?> maker = Class.forName("starmaker.utils.MakerUtils");
            java.util.Map bodies = (java.util.Map) maker.getField("bodies").get(null);
            log("StarMaker bodies (" + fase + "): chaves=" + bodies.keySet());
            Class<?> galaxy = Class.forName("micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry");
            Object lua = null;
            try {
                lua = galaxy.getMethod("getCelestialBodyFromUnlocalizedName", String.class)
                        .invoke(null, "moon.roxs_42bb_i");
            } catch (Throwable t) { }
            if (lua == null) {
                try {
                    java.util.Collection luas = (java.util.Collection) galaxy
                            .getMethod("getRegisteredMoons").invoke(null);
                    for (Object m : luas) {
                        String nome = String.valueOf(m.getClass().getMethod("getName").invoke(m));
                        if (nome.contains("roxs")) { lua = m; break; }
                    }
                } catch (Throwable t) { }
            }
            if (lua == null) {
                log("StarMaker: lua roxs_42bb_i nao encontrada, nada a reparar.");
                return;
            }
            int dim = ((Integer) lua.getClass().getMethod("getDimensionID").invoke(lua)).intValue();
            Object existente = bodies.get(Integer.valueOf(dim));
            if (existente != null) {
                // Limpa alias de versoes anteriores se sobrou na sessao.
                if (bodies.get(Integer.valueOf(0)) == existente) bodies.remove(Integer.valueOf(0));
                if (bodies.get(Integer.valueOf(-28)) == existente) bodies.remove(Integer.valueOf(-28));
                log("StarMaker: DimData da ROXS ja estava em bodies[" + dim + "]; sem alias 0/-28.");
                return;
            }
            Class<?> dimDataCls = Class.forName("starmaker.utils.data.DimData");
            Object dd = dimDataCls.getConstructor(
                    Class.forName("micdoodle8.mods.galacticraft.api.galaxies.CelestialBody"))
                    .newInstance(lua);
            Class<?> vec3d = Class.forName("net.minecraft.util.math.Vec3d");
            java.lang.reflect.Constructor<?> vc = vec3d.getConstructor(double.class, double.class, double.class);
            Object preto = vc.newInstance(0.0D, 0.0D, 0.0D);
            chamar(dd, "setStone", new Class<?>[]{String.class}, "roxs_42bb:roxs_42_bb_i_stone");
            chamar(dd, "setMapSize", new Class<?>[]{double.class}, Double.valueOf(1000.0D));
            chamar(dd, "setSkyFogColor", new Class<?>[]{vec3d, vec3d}, preto, preto);
            chamar(dd, "setCloudColor", new Class<?>[]{vec3d}, vc.newInstance(0.0D, 0.0D, 10.0D));
            chamar(dd, "setLightColor", new Class<?>[]{vec3d}, vc.newInstance(255.0D, 255.0D, 255.0D));
            chamar(dd, "setBrightness", new Class<?>[]{float.class, float.class},
                    Float.valueOf(0.5F), Float.valueOf(0.5F));
            chamar(dd, "setGenCavesRavines",
                    new Class<?>[]{boolean.class, boolean.class, int.class, String.class},
                    Boolean.TRUE, Boolean.FALSE, Integer.valueOf(0), "");
            java.util.List biomas = new ArrayList();
            try {
                Class<?> parse = Class.forName("starmaker.utils.json.ParseFiles");
                java.util.Map listBiomes = (java.util.Map) parse.getField("listBiomes").get(null);
                String[] nomes = {"roxs_42bb_i_biome", "roxs_42bb_i_desert_biome", "roxs_42bb_i_magma_biome"};
                for (int i = 0; i < nomes.length; i++) {
                    Object b = listBiomes.get(nomes[i]);
                    if (b != null) biomas.add(b);
                }
            } catch (Throwable t) {
                log("StarMaker: listBiomes inacessivel: " + t);
            }
            chamar(dd, "setBiomes", new Class<?>[]{java.util.List.class}, biomas);
            chamar(dd, "setSunSize", new Class<?>[]{float.class}, Float.valueOf(3.0F));
            chamar(dd, "setWaterY", new Class<?>[]{int.class}, Integer.valueOf(50));
            chamar(dd, "setLanderType", new Class<?>[]{int.class}, Integer.valueOf(-1));
            chamar(dd, "setMeteorFrequency", new Class<?>[]{float.class}, Float.valueOf(0.0F));
            chamar(dd, "setCloudHeight", new Class<?>[]{int.class}, Integer.valueOf(255));
            chamar(dd, "setFallDamageModifier", new Class<?>[]{float.class}, Float.valueOf(1.0F));
            chamar(dd, "setFuelUsageModificator", new Class<?>[]{float.class}, Float.valueOf(1.0F));
            chamar(dd, "setSunTexture", new Class<?>[]{String.class}, "gui/celestialbodies/sol/sun");
            bodies.put(Integer.valueOf(dim), dd);
            log("StarMaker REPARADO (" + fase + "): DimData da ROXS recriado e inserido em bodies["
                    + dim + "] (sem alias 0/-28), biomas=" + biomas.size()
                    + ". Crash do mapa celeste a y=1200 nao deve repetir.");
        } catch (Throwable t) {
            log("ERRO repararStarMaker (" + fase + "): " + t);
            t.printStackTrace();
        }
    }

    private void chamar(Object alvo, String metodo, Class<?>[] tipos, Object... args) throws Exception {
        alvo.getClass().getMethod(metodo, tipos).invoke(alvo, args);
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
            "galacticraftcore:fluid_pipe", "galaxyspace:rocket_modules",
            "ucdependencias:rocket_engine", "ucdependencias:rocket_booster", "ucdependencias:heavy_rocket_engine",
            "ucdependencias:ion_engine", "ucdependencias:sublight_engine", "ucdependencias:bloco_canos",
            "ucdependencias:tier4_fission_engine", "ucdependencias:tier5_orion_engine",
            "ucdependencias:tier6_fusion_engine", "ucdependencias:tier7_antimatter_engine",
            "ucdependencias:blindagem_aco", "ucdependencias:cano_titanio", "ucdependencias:cano_desh_protegido", "ucdependencias:cano_energia",
            "galacticraftcore:aluminum_wire", "ucdependencias:manche_nave",
            "ucdependencias:anel_gelo_saturno", "ucdependencias:anel_rocha_saturno"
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
        diagnosticarEnergiaHbm();
        conferirCombustiveis();
        log("altura: bloco max y=255 (1.12.2); entidade/foguete sem esse limite; comando /ucaltura [0-1000].");
    }

    /**
     * Prova dos IDs reais de combustivel: varre o registro de itens e o
     * FluidRegistry e loga o que cada tier aceita de verdade nesta build.
     * Candidatos esperados que nao existirem aparecem como NAO ENCONTRADO.
     */

    private void diagnosticarEnergiaHbm() {
        String[] candidatos = new String[] {
            "com.hbm.api.energymk2.IEnergyReceiverMK2",
            "com.hbm.api.energymk2.IEnergyProviderMK2",
            "com.hbm.api.energymk2.IEnergyConductorMK2",
            "com.hbm.api.energymk2.EnergyNode",
            "com.hbm.api.energymk2.Nodespace",
            "com.hbm.tileentity.TileEntityMachineBase",
            "micdoodle8.mods.galacticraft.api.power.IEnergyHandlerGC"
        };
        for (int i = 0; i < candidatos.length; i++) {
            try {
                Class<?> c = Class.forName(candidatos[i]);
                StringBuilder sb = new StringBuilder();
                java.lang.reflect.Method[] ms = c.getMethods();
                for (int j = 0; j < ms.length; j++) {
                    String n = ms[j].getName();
                    if (n.toLowerCase().contains("power") || n.toLowerCase().contains("energy")) {
                        sb.append(n).append(" ");
                    }
                }
                log("energia API " + candidatos[i] + " -> OK metodos: " + sb);
            } catch (Throwable t) {
                log("energia API " + candidatos[i] + " -> NAO ENCONTRADO");
            }
        }
    }

    private void conferirCombustiveis() {
        try {
            String[] candidatos = new String[] {
                "hbm:rod_uranium_fuel", "hbm:rod_uranium", "hbm:nuclear_charge", "hbm:warhead_nuclear", "hbm:mp_warhead_10_nuclear", "hbm:rod_tritium", "hbm:tritium_deuterium_cake", "hbm:pellet_antimatter", "hbm:barrel_antimatter",
                "hbm:cell_deuterium", "hbm:cell_tritium", "hbm:cell_antimatter",
                "hbm:ingot_antimatter", "hbm:antimatter_cell", "hbm:cell_xenon", "hbm:cell_argon"
            };
            for (int i = 0; i < candidatos.length; i++) {
                log("candidato combustivel " + candidatos[i] + " -> "
                        + (item(candidatos[i]) != null ? "OK" : "NAO ENCONTRADO"));
            }
            Set<?> chaves = chavesRegistro("ITEMS");
            for (int tier = 4; tier <= 7; tier++) {
                List<String> aceitos = new ArrayList<String>();
                for (Object k : chaves) {
                    String id = String.valueOf(k);
                    if (CombustivelTier.aceitaItem(tier, id)) {
                        aceitos.add(id);
                    }
                }
                Collections.sort(aceitos);
                log("Tier " + tier + " aceita estes itens reais (" + aceitos.size() + "): " + aceitos);
            }
            Class<?> fr = Class.forName("net.minecraftforge.fluids.FluidRegistry");
            java.util.Map<?, ?> fluidos = (java.util.Map<?, ?>) fr.getMethod("getRegisteredFluids").invoke(null);
            List<String> nomes = new ArrayList<String>();
            for (Object k : fluidos.keySet()) {
                nomes.add(String.valueOf(k));
            }
            Collections.sort(nomes);
            log("fluidos registrados (" + nomes.size() + "): " + nomes);
            CombustivelTier.resolverGasesIonicos(nomes);
            log("motor ionico aceita estes gases reais: " + CombustivelTier.gasesIonicos()
                    + " (xenonio/argonio se existirem; senao gas real do HBM/GC)");
            for (int tier = 1; tier <= 8; tier++) {
                List<String> aceitos = new ArrayList<String>();
                for (int i = 0; i < nomes.size(); i++) {
                    if (CombustivelTier.aceitaFluido(tier, nomes.get(i))) {
                        aceitos.add(nomes.get(i));
                    }
                }
                log("Tier " + (tier == CombustivelTier.IONICO ? "ionico" : String.valueOf(tier))
                        + " aceita estes fluidos reais (" + aceitos.size() + "): " + aceitos);
            }
        } catch (Throwable t) {
            log("ERRO na conferencia de combustiveis: " + t);
            t.printStackTrace();
        }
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
        repararStarMaker("serverStarting");
        // v2.3.4: SEM registerPlanet manual dos aneis. Com
        // autoRegister=true o GC ja registrou a dimensao -2207 no
        // serverStarting dele, na posicao do corpo em
        // registeredPlanets (manual aqui punha no fim e deslocava o
        // mapeamento cliente dimensao->tipo em 1 pra todo mundo).
        try {
            ClassLoader cl = DependenciasMod.class.getClassLoader();
            Object comando = Proxy.newProxyInstance(cl, new Class<?>[] { ICommand.class },
                    new ComandoAltura());
            event.registerServerCommand((ICommand) comando);
            log("comando /ucaltura registrado (teleporta o proprio jogador, teto y=1000).");
            Object comandoAneis = Proxy.newProxyInstance(cl, new Class<?>[] { ICommand.class },
                    new ComandoAneis());
            event.registerServerCommand((ICommand) comandoAneis);
            log("comando /ucaneis registrado (vai/volta dos aneis de Saturno, dimensao " + SaturnRings.DIM_ID + ").");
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

    /** /ucaneis: vai pros aneis de Saturno e volta pro ponto de onde saiu. */
    private static class ComandoAneis implements InvocationHandler {
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String nome = method.getName();
            if ("func_71517_b".equals(nome)) return "ucaneis";
            if ("func_71518_a".equals(nome)) return "/ucaneis (vai/volta dos aneis de Saturno)";
            if ("func_71514_a".equals(nome)) return Collections.emptyList();
            if ("func_184882_a".equals(nome)) return Boolean.TRUE;
            if ("func_184883_a".equals(nome)) return Collections.emptyList();
            if ("func_82358_a".equals(nome)) return Boolean.FALSE;
            if ("compareTo".equals(nome)) return Integer.valueOf(0);
            if ("toString".equals(nome)) return "ucaneis";
            if ("hashCode".equals(nome)) return Integer.valueOf(System.identityHashCode(proxy));
            if ("equals".equals(nome)) return Boolean.valueOf(proxy == args[0]);
            if ("func_184881_a".equals(nome)) { executar(args[1]); return null; }
            return null;
        }

        private void executar(Object sender) {
            try {
                int dimAtual = campoInt(sender, "field_71093_bK"); // dimension
                Object nbt = metodo(sender, "getEntityData").invoke(sender);
                if (dimAtual == SaturnRings.DIM_ID) {
                    int dimVolta = (int) lerDouble(nbt, "uc_aneis_dim", 0.0D);
                    double x = lerDouble(nbt, "uc_aneis_x", 0.5D);
                    double y = lerDouble(nbt, "uc_aneis_y", 80.0D);
                    double z = lerDouble(nbt, "uc_aneis_z", 0.5D);
                    Object jogador = trocarDimensao(sender, dimVolta);
                    posicionar(jogador != null ? jogador : sender, x, y, z);
                    mensagem(sender, "Voce voltou dos aneis de Saturno.");
                } else {
                    gravarDouble(nbt, "uc_aneis_dim", dimAtual);
                    gravarDouble(nbt, "uc_aneis_x", campoDouble(sender, "field_70165_t"));
                    gravarDouble(nbt, "uc_aneis_y", campoDouble(sender, "field_70163_u"));
                    gravarDouble(nbt, "uc_aneis_z", campoDouble(sender, "field_70161_v"));
                    Object jogador = trocarDimensao(sender, SaturnRings.DIM_ID);
                    posicionar(jogador != null ? jogador : sender, 0.5D, SaturnRings.Y_ANEIS + 2.0D, 0.5D);
                    mensagem(sender, "Aneis de Saturno: gravidade bem baixa, sem ar e com radiacao. "
                            + "Monte/pilote a nave sobre o gelo; /ucaneis volta.");
                }
            } catch (Throwable t) {
                log("ERRO no /ucaneis: " + t);
                t.printStackTrace();
                mensagem(sender, "Nao consegui ir pros aneis: " + t);
            }
        }

        private Object trocarDimensao(Object sender, int dim) throws Exception {
            // ITeleporter proprio: changeDimension(int) vanilla constroi
            // portal do Nether no destino. Este so posiciona (o
            // posicionar() logo depois acerta as coordenadas).
            Class<?> iTeleporter = Class.forName("net.minecraftforge.common.util.ITeleporter");
            Object teleporter = Proxy.newProxyInstance(
                    DependenciasMod.class.getClassLoader(), new Class<?>[] { iTeleporter },
                    new InvocationHandler() {
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            String nome = method.getName();
                            if ("isVanilla".equals(nome)) return Boolean.FALSE;
                            if ("hashCode".equals(nome)) return Integer.valueOf(System.identityHashCode(proxy));
                            if ("equals".equals(nome)) return Boolean.valueOf(proxy == args[0]);
                            if ("toString".equals(nome)) return "UcAneisTeleporter";
                            return null; // placeEntity: posicionar() cuida
                        }
                    });
            // Nome real em producao (SRG): func_184204_a(int, ITeleporter)
            // (changeDimension(int) vanilla e func_184204_a(int); a
            // sobrecarga do Forge herda o mesmo nome SRG). A 2.3.0/2.3.1
            // chamava func_184185_a (playSound!) e "changeDimension"
            // (nome MCP, nao existe no jogo) -> NoSuchMethodException.
            // Busca robusta: qualquer metodo (int, ITeleporter) na
            // hierarquia, seja qual for o nome.
            Method alvo = null;
            Class<?> c = sender.getClass();
            while (c != null && alvo == null) {
                for (Method m : c.getDeclaredMethods()) {
                    Class<?>[] p = m.getParameterTypes();
                    if (p.length == 2 && p[0] == int.class
                            && p[1].isAssignableFrom(iTeleporter)) {
                        alvo = m;
                        break;
                    }
                }
                c = c.getSuperclass();
            }
            if (alvo == null) {
                throw new NoSuchMethodException(
                        "changeDimension(int, ITeleporter) em " + sender.getClass().getName());
            }
            alvo.setAccessible(true);
            log("/ucaneis: trocando pra dimensao " + dim + " via " + alvo.getName());
            return alvo.invoke(sender, Integer.valueOf(dim), teleporter);
        }

        private void posicionar(Object jogador, double x, double y, double z) {
            try {
                metodo(jogador, "func_70634_a", double.class, double.class, double.class)
                        .invoke(jogador, Double.valueOf(x), Double.valueOf(y), Double.valueOf(z));
            } catch (Throwable t) {
                try {
                    metodo(jogador, "func_70107_b", double.class, double.class, double.class)
                            .invoke(jogador, Double.valueOf(x), Double.valueOf(y), Double.valueOf(z));
                } catch (Throwable t2) { log("posicionar /ucaneis: " + t2); }
            }
        }

        private double lerDouble(Object nbt, String chave, double padrao) {
            try {
                Object v = nbt.getClass().getMethod("func_74769_h", String.class).invoke(nbt, chave);
                double d = ((Number) v).doubleValue();
                return d == 0.0D && !chave.endsWith("_dim") ? padrao : d;
            } catch (Throwable t) { return padrao; }
        }

        private void gravarDouble(Object nbt, String chave, double valor) {
            try {
                nbt.getClass().getMethod("func_74780_a", String.class, double.class)
                        .invoke(nbt, chave, Double.valueOf(valor));
            } catch (Throwable t) { log("gravar /ucaneis: " + t); }
        }

        private int campoInt(Object obj, String campo) throws Exception {
            Class<?> c = obj.getClass();
            while (c != null) {
                try {
                    Field f = c.getDeclaredField(campo);
                    f.setAccessible(true);
                    return f.getInt(obj);
                } catch (NoSuchFieldException e) { c = c.getSuperclass(); }
            }
            throw new NoSuchFieldException(campo);
        }

        private double campoDouble(Object obj, String campo) throws Exception {
            Class<?> c = obj.getClass();
            while (c != null) {
                try {
                    Field f = c.getDeclaredField(campo);
                    f.setAccessible(true);
                    return f.getDouble(obj);
                } catch (NoSuchFieldException e) { c = c.getSuperclass(); }
            }
            throw new NoSuchFieldException(campo);
        }

        private Method metodo(Object obj, String nome, Class<?>... params) throws Exception {
            Class<?> c = obj.getClass();
            while (c != null) {
                try {
                    Method m = c.getDeclaredMethod(nome, params);
                    m.setAccessible(true);
                    return m;
                } catch (NoSuchMethodException e) { c = c.getSuperclass(); }
            }
            throw new NoSuchMethodException(nome);
        }

        private void mensagem(Object sender, String texto) {
            try {
                Class<?> tcs = Class.forName("net.minecraft.util.text.TextComponentString");
                Object comp = tcs.getConstructor(String.class).newInstance(texto);
                Class<?> itc = Class.forName("net.minecraft.util.text.ITextComponent");
                metodo(sender, "func_145747_a", itc).invoke(sender, comp);
            } catch (Throwable t) {
                log("mensagem /ucaneis: " + texto);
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
