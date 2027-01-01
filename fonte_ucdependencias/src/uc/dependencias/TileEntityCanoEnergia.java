package uc.dependencias;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;

/**
 * Cano de Energia (Tier 3 pra cima): transporta energia Forge Energy
 * (FE) entre vizinhos dos 6 lados - geradores, outros canos de energia
 * e motores Tier 4-7/ionico, que recebem pela mesma capability.
 * Guarda ate 200.000 FE e empurra ate 10.000 FE/tick por lado.
 */
public class TileEntityCanoEnergia extends TileEntity implements ITickable, IEnergyStorage,
        micdoodle8.mods.galacticraft.api.power.IEnergyHandlerGC {

    public static final int CAPACIDADE = 200000;
    public static final int TAXA = 10000;
    protected int capacidade() { return CAPACIDADE; }
    protected int taxa() { return TAXA; }

        // IEnergyHandlerGC (Galacticraft): 1 gJ = 1 FE
    public float receiveEnergyGC(micdoodle8.mods.galacticraft.api.power.EnergySource s, float amount, boolean simulate) {
        return receiveEnergy((int) amount, simulate);
    }
    public float extractEnergyGC(micdoodle8.mods.galacticraft.api.power.EnergySource s, float amount, boolean simulate) {
        return extractEnergy((int) amount, simulate);
    }
    public boolean nodeAvailable(micdoodle8.mods.galacticraft.api.power.EnergySource s) { return true; }
    public float getEnergyStoredGC(micdoodle8.mods.galacticraft.api.power.EnergySource s) { return getEnergyStored(); }
    public float getMaxEnergyStoredGC(micdoodle8.mods.galacticraft.api.power.EnergySource s) { return getMaxEnergyStored(); }
    private int energia = 0;

    @Override
    public boolean hasCapability(Capability<?> cap, EnumFacing facing) {
        return cap == CapabilityEnergy.ENERGY || super.hasCapability(cap, facing);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> cap, EnumFacing facing) {
        if (cap == CapabilityEnergy.ENERGY) {
            return (T) this;
        }
        return super.getCapability(cap, facing);
    }

    @Override public int receiveEnergy(int maximo, boolean simular) {
        int aceito = Math.min(capacidade() - energia, Math.max(0, maximo));
        if (!simular && aceito > 0) { energia += aceito; func_70296_d(); }
        return aceito;
    }

    @Override public int extractEnergy(int maximo, boolean simular) {
        int tirado = Math.min(energia, Math.max(0, maximo));
        if (!simular && tirado > 0) { energia -= tirado; func_70296_d(); }
        return tirado;
    }

    @Override public int getEnergyStored() { return energia; }
    @Override public int getMaxEnergyStored() { return capacidade(); }
    @Override public boolean canExtract() { return true; }
    @Override public boolean canReceive() { return true; }

    // v2.2.6: posicoes de onde este cano PUXOU neste tick. Vizinho
    // nao-cano que aceita e fornece FE (bateria/maquina) recebia de
    // volta, no mesmo tick, o que acabou de fornecer (ping-pong).
    private final Set<String> puxadosNesteTick = new HashSet<String>();

    private static String chavePos(BlockPos pos) {
        return pos.func_177958_n() + "," + pos.func_177956_o() + "," + pos.func_177952_p();
    }

    @Override
    public void func_73660_a() { // update (tick)
        if (field_145850_b == null || field_145850_b.field_72995_K) {
            return;
        }
        puxadosNesteTick.clear();
        puxarDosVizinhos();
        if (energia <= 0) {
            return;
        }
        for (EnumFacing lado : EnumFacing.values()) {
            if (energia <= 0) break;
            BlockPos posVizinho = field_174879_c.func_177972_a(lado);
            // Nao empurrar de volta pra quem foi puxado neste tick.
            if (puxadosNesteTick.contains(chavePos(posVizinho))) {
                continue;
            }
            TileEntity vizinho = field_145850_b.func_175625_s(posVizinho);
            if (vizinho == null) {
                continue;
            }
            if (!vizinho.hasCapability(CapabilityEnergy.ENERGY, lado.func_176734_d())
                    && !vizinho.hasCapability(CapabilityEnergy.ENERGY, null)) {
                empurrarGcHbm(vizinho, lado);
                continue;
            }
            IEnergyStorage outro = vizinho.getCapability(CapabilityEnergy.ENERGY, lado.func_176734_d());
            if (outro == null) {
                outro = vizinho.getCapability(CapabilityEnergy.ENERGY, null);
            }
            if (outro == null || !outro.canReceive()) continue;
            int enviar = Math.min(taxa(), energia);
            // Entre canos de energia, so empurra pra quem tem menos
            // (iguala) - MENOS pra baixo: energia sempre desce.
            if (vizinho instanceof TileEntityCanoEnergia && lado != EnumFacing.DOWN) {
                if (lado == EnumFacing.UP) {
                    continue; // cano em cima alimenta este (puxarDosVizinhos), nao o contrario
                }
                // v2.2.5: horizontal manda so METADE da diferenca.
                // Antes mandava a taxa cheia, passava do ponto e no
                // tick seguinte o vizinho devolvia (ping-pong).
                int diferenca = energia - outro.getEnergyStored();
                if (diferenca <= 0) {
                    continue;
                }
                enviar = Math.min(enviar, (diferenca + 1) / 2);
            }
            int aceito = outro.receiveEnergy(enviar, false);
            if (aceito > 0) {
                energia -= aceito;
                func_70296_d();
            }
        }
    }


    // ---------- compatibilidade HBM (HE) e Galacticraft (gJ) ----------
    // Por reflection, sem depender de interface que pode nao existir
    // nesta build: reator/gerador do HBM (quadrados laterais = portas
    // de energia do multibloco) e maquinas do GC entram e saem pelo
    // mesmo cano. Conversao declarada: 1 HE = 1 gJ = 1 FE.

    private void puxarDosVizinhos() {
        for (EnumFacing lado : EnumFacing.values()) {
            int espaco = capacidade() - energia;
            if (espaco <= 0) return;
            TileEntity vizinho = field_145850_b.func_175625_s(field_174879_c.func_177972_a(lado));
            if (vizinho == null || vizinho instanceof TileEntityMotor) {
                continue;
            }
            // Cano de energia vizinho: so puxa do de CIMA (descida).
            if (vizinho instanceof TileEntityCanoEnergia && lado != EnumFacing.UP) {
                continue;
            }
            int pedir = Math.min(taxa(), espaco);
            int obtido = puxarFe(vizinho, lado, pedir);
            if (obtido <= 0) obtido = puxarGc(vizinho, lado, pedir);
            if (obtido <= 0) obtido = puxarHbm(vizinho, pedir);
            if (obtido > 0) {
                energia += obtido;
                // v2.2.6: registra a posicao puxada; o empurrar deste
                // mesmo tick nao devolve energia pra ela.
                puxadosNesteTick.add(chavePos(field_174879_c.func_177972_a(lado)));
                func_70296_d();
            }
        }
    }

    private int puxarFe(TileEntity vizinho, EnumFacing lado, int pedir) {
        try {
            if (!vizinho.hasCapability(CapabilityEnergy.ENERGY, lado.func_176734_d())) return 0;
            IEnergyStorage outro = vizinho.getCapability(CapabilityEnergy.ENERGY, lado.func_176734_d());
            if (outro == null || !outro.canExtract()) return 0;
            return outro.extractEnergy(pedir, false);
        } catch (Throwable t) {
            return 0;
        }
    }

    private Object fonteGc(EnumFacing lado) throws Exception {
        Class<?> adj = Class.forName(
            "micdoodle8.mods.galacticraft.api.power.EnergySource$EnergySourceAdjacent");
        return adj.getConstructor(EnumFacing.class).newInstance(lado.func_176734_d());
    }

    private int puxarGc(TileEntity vizinho, EnumFacing lado, int pedir) {
        try {
            Class<?> handler = Class.forName("micdoodle8.mods.galacticraft.api.power.IEnergyHandlerGC");
            if (!handler.isInstance(vizinho)) return 0;
            java.lang.reflect.Method extrair = handler.getMethod("extractEnergyGC",
                Class.forName("micdoodle8.mods.galacticraft.api.power.EnergySource"),
                float.class, boolean.class);
            Object r = extrair.invoke(vizinho, fonteGc(lado), Float.valueOf(pedir), Boolean.FALSE);
            return r instanceof Number ? (int) ((Number) r).floatValue() : 0;
        } catch (Throwable t) {
            return 0;
        }
    }

    private static java.lang.reflect.Method metodo(Object obj, String nome, Class<?>... params) {
        Class<?> c = obj.getClass();
        while (c != null) {
            try {
                java.lang.reflect.Method m = c.getDeclaredMethod(nome, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException e) {
                c = c.getSuperclass();
            }
        }
        return null;
    }

    private static java.lang.reflect.Field campo(Object obj, String nome) {
        Class<?> c = obj.getClass();
        while (c != null) {
            try {
                java.lang.reflect.Field f = c.getDeclaredField(nome);
                if (f.getType() == long.class || f.getType() == int.class) {
                    f.setAccessible(true);
                    return f;
                }
                return null;
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        return null;
    }

    /** Interface de provedor de energia do HBM (ex. IEnergyProviderMK2) na hierarquia. */
    private static boolean temInterfaceProvider(Object obj) {
        Class<?> c = obj.getClass();
        while (c != null) {
            Class<?>[] ifs = c.getInterfaces();
            for (int i = 0; i < ifs.length; i++) {
                if (ifs[i].getSimpleName().toLowerCase().contains("provider")) return true;
            }
            c = c.getSuperclass();
        }
        return false;
    }

    /** Nome de classe de gerador do HBM (reactor/turbine/...). */
    private static boolean nomeGerador(String nomeClasseLower) {
        return nomeClasseLower.contains("reactor") || nomeClasseLower.contains("turbine")
                || nomeClasseLower.contains("generator") || nomeClasseLower.contains("fusion")
                || nomeClasseLower.contains("rtg") || nomeClasseLower.contains("watz")
                || nomeClasseLower.contains("pwr") || nomeClasseLower.contains("rbmk")
                || nomeClasseLower.contains("zirnox");
    }

    private static boolean ehDummy(Object obj) {
        return obj.getClass().getSimpleName().toLowerCase().contains("dummy");
    }

    private static boolean ehGeradorHbm(Object obj) {
        String nome = obj.getClass().getName().toLowerCase();
        if (!nome.startsWith("com.hbm")) return false;
        // v2.2.6: porta dummy valida pelo ALVO/core, nunca por si
        // mesma. Dummy e a porta de multibloco de qualquer maquina
        // (inclusive consumidora) e costuma expor as mesmas
        // interfaces do core - interface provider ou nome na porta
        // NAO prova gerador e drenava maquina comum. So aceita se o
        // alvo resolvido (campo target/core/master/parent ou NBT
        // target) for gerador pelo nome; sem alvo resolvido, nao
        // drena. Nao voltar dummy generico.
        if (ehDummy(obj)) {
            Object alvo = resolverAlvoDummy(obj);
            if (alvo == null) return false;
            if (alvo instanceof String) return nomeGerador(((String) alvo).toLowerCase());
            return nomeGerador(alvo.getClass().getName().toLowerCase());
        }
        if (temInterfaceProvider(obj)) return true;
        return nomeGerador(nome);
    }

    /** Valor de campo qualquer (reflexao na hierarquia), ou null. */
    private static Object campoGenerico(Object obj, String nome) {
        Class<?> c = obj.getClass();
        while (c != null) {
            try {
                java.lang.reflect.Field f = c.getDeclaredField(nome);
                f.setAccessible(true);
                return f.get(obj);
            } catch (Throwable t) {
                c = c.getSuperclass();
            }
        }
        return null;
    }

    /** TE na posicao (x,y,z) no mundo do dummy, ou null. */
    private static Object teNaPosicao(Object dummy, int x, int y, int z) {
        try {
            Object world = campoGenerico(dummy, "field_145850_b"); // world
            if (world == null) return null;
            return world.getClass().getMethod("func_175625_s", BlockPos.class)
                    .invoke(world, new BlockPos(x, y, z)); // getTileEntity
        } catch (Throwable t) {
            return null;
        }
    }

    /** Interpreta um valor de alvo: TE/objeto, BlockPos, int[3] ou texto. */
    private static Object interpretarAlvo(Object dummy, Object valor) {
        if (valor == null || valor == dummy) return null;
        if (valor instanceof BlockPos) {
            BlockPos pos = (BlockPos) valor;
            return teNaPosicao(dummy, pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p());
        }
        if (valor instanceof int[]) {
            int[] xyz = (int[]) valor;
            if (xyz.length >= 3) return teNaPosicao(dummy, xyz[0], xyz[1], xyz[2]);
            return null;
        }
        if (valor instanceof String) {
            // texto so vale como sinal de nome de gerador
            return nomeGerador(((String) valor).toLowerCase()) ? valor : null;
        }
        if (valor instanceof Number || valor instanceof Boolean) return null;
        return valor; // TE do core ou objeto da maquina
    }

    /**
     * Resolve o alvo/core de uma porta dummy do HBM: campo
     * target/core/master/parent (TE, BlockPos ou int[3]), trio de
     * coordenadas targetX/Y/Z (idem core/master/parent), getter
     * getTarget/getCore/getMaster/getParent, ou NBT target (composto
     * x/y/z, chaves targetX/Y/Z ou texto). null = sem alvo: a porta
     * nao e tratada como gerador.
     */
    static Object resolverAlvoDummy(Object dummy) {
        String[] bases = {"target", "core", "master", "parent"};
        // 1) campos target/core/master/parent na hierarquia
        Class<?> c = dummy.getClass();
        while (c != null) {
            java.lang.reflect.Field[] campos = c.getDeclaredFields();
            for (int i = 0; i < campos.length; i++) {
                String fn = campos[i].getName().toLowerCase();
                boolean ehBase = false;
                for (int j = 0; j < bases.length; j++) {
                    if (fn.equals(bases[j]) || fn.startsWith(bases[j] + "pos")
                            || fn.startsWith(bases[j] + "te")
                            || fn.startsWith(bases[j] + "tile")) {
                        ehBase = true;
                    }
                }
                if (!ehBase || java.lang.reflect.Modifier.isStatic(campos[i].getModifiers())) {
                    continue;
                }
                try {
                    campos[i].setAccessible(true);
                    Object alvo = interpretarAlvo(dummy, campos[i].get(dummy));
                    if (alvo != null && alvo != dummy) return alvo;
                } catch (Throwable t) { /* proximo campo */ }
            }
            c = c.getSuperclass();
        }
        // 2) trio targetX/targetY/targetZ (idem core/master/parent)
        for (int j = 0; j < bases.length; j++) {
            Object alvo = alvoPorCoordenadas(dummy, bases[j]);
            if (alvo != null) return alvo;
        }
        // 3) getters getTarget/getCore/getMaster/getParent
        String[] getters = {"getTarget", "getCore", "getMaster", "getParent"};
        for (int j = 0; j < getters.length; j++) {
            try {
                java.lang.reflect.Method m = metodo(dummy, getters[j]);
                if (m == null) continue;
                Object alvo = interpretarAlvo(dummy, m.invoke(dummy));
                if (alvo != null && alvo != dummy) return alvo;
            } catch (Throwable t) { /* proximo getter */ }
        }
        // 4) NBT target/core/master/parent
        return alvoPorNbt(dummy, bases);
    }

    private static Object alvoPorCoordenadas(Object dummy, String base) {
        // aceita targetX, target_x, targetPosX... via varredura de campos
        Integer x = null, y = null, z = null;
        Class<?> c = dummy.getClass();
        while (c != null) {
            java.lang.reflect.Field[] campos = c.getDeclaredFields();
            for (int i = 0; i < campos.length; i++) {
                String fn = campos[i].getName().toLowerCase().replace("_", "");
                if (!fn.startsWith(base)) continue;
                String resto = fn.substring(base.length());
                if (resto.startsWith("pos")) resto = resto.substring(3);
                if (!resto.equals("x") && !resto.equals("y") && !resto.equals("z")) continue;
                try {
                    campos[i].setAccessible(true);
                    Object v = campos[i].get(dummy);
                    if (!(v instanceof Number)) continue;
                    if (resto.equals("x")) x = Integer.valueOf(((Number) v).intValue());
                    if (resto.equals("y")) y = Integer.valueOf(((Number) v).intValue());
                    if (resto.equals("z")) z = Integer.valueOf(((Number) v).intValue());
                } catch (Throwable t) { /* ignora campo */ }
            }
            c = c.getSuperclass();
        }
        if (x == null || y == null || z == null) return null;
        Object alvo = teNaPosicao(dummy, x.intValue(), y.intValue(), z.intValue());
        return alvo == dummy ? null : alvo;
    }

    private static Object alvoPorNbt(Object dummy, String[] bases) {
        try {
            if (!(dummy instanceof TileEntity)) return null;
            NBTTagCompound nbt = ((TileEntity) dummy).func_189515_b(new NBTTagCompound());
            if (nbt == null) return null;
            // chaves do composto (getKeySet = func_150296_c, reflexao)
            java.util.Set<?> chaves = null;
            try {
                Object ks = nbt.getClass().getMethod("func_150296_c").invoke(nbt);
                if (ks instanceof java.util.Set) chaves = (java.util.Set<?>) ks;
            } catch (Throwable t) { /* sem keyset: tenta nomes diretos */ }
            java.util.List<String> nomes = new java.util.ArrayList<String>();
            if (chaves != null) {
                for (Object k : chaves) nomes.add(String.valueOf(k));
            } else {
                for (int j = 0; j < bases.length; j++) {
                    nomes.add(bases[j]);
                    nomes.add(bases[j] + "X"); nomes.add(bases[j] + "Y"); nomes.add(bases[j] + "Z");
                }
            }
            for (int j = 0; j < bases.length; j++) {
                // trio targetX/targetY/targetZ no NBT
                Integer x = null, y = null, z = null;
                for (String chave : nomes) {
                    String cn = chave.toLowerCase().replace("_", "");
                    if (cn.equals(bases[j] + "x")) x = Integer.valueOf(nbt.func_74762_e(chave));
                    if (cn.equals(bases[j] + "y")) y = Integer.valueOf(nbt.func_74762_e(chave));
                    if (cn.equals(bases[j] + "z")) z = Integer.valueOf(nbt.func_74762_e(chave));
                }
                if (x != null && y != null && z != null) {
                    Object alvo = teNaPosicao(dummy, x.intValue(), y.intValue(), z.intValue());
                    if (alvo != null && alvo != dummy) return alvo;
                }
                // composto/texto target: {x,y,z} ou nome do core
                for (String chave : nomes) {
                    String cn = chave.toLowerCase();
                    if (!cn.equals(bases[j]) && !cn.startsWith(bases[j] + "pos")) continue;
                    if (nbt.func_74764_b(chave)) { // hasKey
                        NBTTagCompound sub = null;
                        try { sub = nbt.func_74775_l(chave); } catch (Throwable t) { /* texto */ }
                        if (sub != null && sub.func_74764_b("x") && sub.func_74764_b("y")
                                && sub.func_74764_b("z")) {
                            Object alvo = teNaPosicao(dummy, sub.func_74762_e("x"),
                                    sub.func_74762_e("y"), sub.func_74762_e("z"));
                            if (alvo != null && alvo != dummy) return alvo;
                        }
                        String texto = nbt.func_74779_i(chave); // getString
                        if (texto != null && nomeGerador(texto.toLowerCase())) return texto;
                    }
                }
            }
        } catch (Throwable t) {
            // NBT ilegivel: sem alvo, dummy nao drena
        }
        return null;
    }

    /** Le o campo power respeitando o tipo real (int ou long). */
    private static long lerPower(java.lang.reflect.Field campoPower, Object obj) throws Exception {
        return campoPower.getType() == int.class
                ? campoPower.getInt(obj) : campoPower.getLong(obj);
    }

    /**
     * Escreve o campo power respeitando o tipo real. v2.2.5: antes era
     * setLong sempre, e campo power int (comum no HBM) lancava
     * IllegalArgumentException - o puxar falhava calado e retornava 0.
     */
    private static void escreverPower(java.lang.reflect.Field campoPower, Object obj, long valor) throws Exception {
        if (campoPower.getType() == int.class) {
            campoPower.setInt(obj, (int) Math.max(0L, Math.min(Integer.MAX_VALUE, valor)));
        } else {
            campoPower.setLong(obj, valor);
        }
    }

    /** Metodo (long) ou, se nao existir, a variante (int) dele. */
    private static java.lang.reflect.Method metodoLongOuInt(Object obj, String nome) {
        java.lang.reflect.Method m = metodo(obj, nome, long.class);
        return m != null ? m : metodo(obj, nome, int.class);
    }

    private static Object invocarLongOuInt(java.lang.reflect.Method m, Object obj, long valor) throws Exception {
        if (m.getParameterTypes()[0] == int.class) {
            return m.invoke(obj, Integer.valueOf((int) Math.min(Integer.MAX_VALUE, valor)));
        }
        return m.invoke(obj, Long.valueOf(valor));
    }

    static int puxarHbm(TileEntity vizinho, int pedir) {
        try {
            if (!ehGeradorHbm(vizinho)) return 0;
            // v2.2.6: dummy validado drena do ALVO/core resolvido
            // (a porta pode nao guardar power proprio); alvo so em
            // texto no NBT mantem a porta como fonte (ela repassa).
            Object fonte = vizinho;
            if (ehDummy(vizinho)) {
                Object alvo = resolverAlvoDummy(vizinho);
                if (alvo != null && !(alvo instanceof String)
                        && (metodo(alvo, "getPower") != null || campo(alvo, "power") != null)) {
                    fonte = alvo;
                }
            }
            long atual;
            java.lang.reflect.Field campoPower = campo(fonte, "power");
            java.lang.reflect.Method getPower = metodo(fonte, "getPower");
            if (getPower != null) {
                Object atualObj = getPower.invoke(fonte);
                if (!(atualObj instanceof Number)) return 0;
                atual = ((Number) atualObj).longValue();
            } else if (campoPower != null) {
                atual = lerPower(campoPower, fonte);
            } else {
                return 0;
            }
            if (atual <= 0) return 0;
            long tirar = Math.min((long) pedir, atual);
            java.lang.reflect.Method usePower = metodoLongOuInt(fonte, "usePower");
            if (usePower != null) {
                Object r = invocarLongOuInt(usePower, fonte, tirar);
                // v2.2.6: respeitar o retorno do usePower. Boolean
                // false = nao usou nada (creditar tirar criava
                // energia do nada); numero = quanto realmente usou
                // (parcial credita so o parcial, teto em tirar);
                // void/null = usou o pedido, como antes.
                if (r instanceof Boolean) {
                    return Boolean.TRUE.equals(r) ? (int) tirar : 0;
                }
                if (r instanceof Number) {
                    long usado = ((Number) r).longValue();
                    if (usado <= 0) return 0;
                    return (int) Math.min(tirar, usado);
                }
            } else {
                java.lang.reflect.Method setPower = metodoLongOuInt(fonte, "setPower");
                if (setPower != null) {
                    invocarLongOuInt(setPower, fonte, atual - tirar);
                } else if (campoPower != null) {
                    escreverPower(campoPower, fonte, atual - tirar);
                } else {
                    return 0;
                }
            }
            return (int) tirar;
        } catch (Throwable t) {
            return 0;
        }
    }

    private void empurrarGcHbm(TileEntity vizinho, EnumFacing lado) {
        if (energia <= 0) return;
        int enviar = Math.min(taxa(), energia);
        try {
            Class<?> handler = Class.forName("micdoodle8.mods.galacticraft.api.power.IEnergyHandlerGC");
            if (handler.isInstance(vizinho)) {
                java.lang.reflect.Method receber = handler.getMethod("receiveEnergyGC",
                    Class.forName("micdoodle8.mods.galacticraft.api.power.EnergySource"),
                    float.class, boolean.class);
                Object r = receber.invoke(vizinho, fonteGc(lado),
                    Float.valueOf(enviar), Boolean.FALSE);
                int aceito = r instanceof Number ? (int) ((Number) r).floatValue() : 0;
                if (aceito > 0) { energia -= aceito; func_70296_d(); }
                return;
            }
        } catch (Throwable t) {
            // segue pro HBM
        }
        try {
            if (!vizinho.getClass().getName().startsWith("com.hbm") || ehGeradorHbm(vizinho)) return;
            java.lang.reflect.Method transfer = metodoLongOuInt(vizinho, "transferPower");
            if (transfer == null) return;
            Object sobra = invocarLongOuInt(transfer, vizinho, enviar);
            int aceito = enviar;
            if (sobra instanceof Number) {
                aceito = enviar - (int) ((Number) sobra).longValue();
            }
            if (aceito > 0) { energia -= Math.min(aceito, energia); func_70296_d(); }
        } catch (Throwable t) {
            // vizinho sem energia HBM: ignora
        }
    }

    @Override
    public void func_145839_a(NBTTagCompound nbt) { // readFromNBT
        super.func_145839_a(nbt);
        energia = Math.max(0, Math.min(capacidade(), nbt.func_74762_e("uc_energia")));
    }

    @Override
    public NBTTagCompound func_189515_b(NBTTagCompound nbt) { // writeToNBT
        super.func_189515_b(nbt);
        nbt.func_74768_a("uc_energia", energia);
        return nbt;
    }
}
