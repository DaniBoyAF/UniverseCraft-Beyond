package uc.dependencias;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidTankProperties;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;

/**
 * Entrada/tanque do motor Tier 4-7. So aceita o combustivel do tier
 * (CombustivelTier), venha pelo bloco de canos (capability de fluido
 * padrao do Forge, a mesma que o TileEntityCanos usa pra empurrar)
 * ou por item (capability de item / clique direito com o item na mao).
 * Nao drena de volta pros canos: e entrada, nao saida.
 *
 * T6 (fusao) tem dois tanques: deuterio e tritio separados.
 * T4/T5 sao solidos: 4 espacos de item, fluido recusado.
 * T7 aceita item de antimateria e fluido de antimateria, se existir.
 */
public class TileEntityMotor extends TileEntity implements IFluidHandler, IItemHandler, ITickable, IEnergyStorage,
        micdoodle8.mods.galacticraft.api.power.IEnergyHandlerGC {

    public static final int ESPACOS_ITEM = 4;
    public static final int CAPACIDADE_MB = 8000;

    private final int tier;
    private final FluidTank[] tanques;
    private final ItemStack[] itens = new ItemStack[ESPACOS_ITEM];

    public TileEntityMotor(int tier) {
        this.tier = tier;
        int n = (tier == 2 || tier == 3 || tier == 6) ? 2 : 1;
        this.tanques = new FluidTank[n];
        for (int i = 0; i < n; i++) {
            tanques[i] = new FluidTank(CAPACIDADE_MB);
        }
        for (int i = 0; i < ESPACOS_ITEM; i++) {
            itens[i] = ItemStack.field_190927_a;
        }
    }

    public int getTier() {
        return tier;
    }

    // ---------- energia (cano de energia, Tier 3 pra cima) ----------
    public static final int CAPACIDADE_ENERGIA = 500000;
    private int energia = 0;

    @Override public int receiveEnergy(int maximo, boolean simular) {
        int aceito = Math.min(CAPACIDADE_ENERGIA - energia, Math.max(0, maximo));
        if (!simular && aceito > 0) { energia += aceito; func_70296_d(); }
        return aceito;
    }
    @Override public int extractEnergy(int maximo, boolean simular) { return 0; }
    @Override public int getEnergyStored() { return energia; }
    @Override public int getMaxEnergyStored() { return CAPACIDADE_ENERGIA; }
    @Override public boolean canExtract() { return false; }
    @Override public boolean canReceive() { return true; }

    // Fio de aluminio do Galacticraft liga DIRETO no motor (sem bloco
    // conector novo): a rede do fio enxerga o motor como consumidor GC.
    // 1 gJ = 1 FE. Combustivel: cano de fluido GC (galacticraftcore:
    // fluid_pipe, de vidro) liga direto no tanque pela capability
    // IFluidHandler que o motor ja expoe, com filtro do tier.
    public float receiveEnergyGC(micdoodle8.mods.galacticraft.api.power.EnergySource fonte, float amount, boolean simulate) {
        return receiveEnergy((int) amount, simulate);
    }
    public float extractEnergyGC(micdoodle8.mods.galacticraft.api.power.EnergySource fonte, float amount, boolean simulate) {
        return 0;
    }
    public boolean nodeAvailable(micdoodle8.mods.galacticraft.api.power.EnergySource fonte) { return true; }
    public float getEnergyStoredGC(micdoodle8.mods.galacticraft.api.power.EnergySource fonte) { return getEnergyStored(); }
    public float getMaxEnergyStoredGC(micdoodle8.mods.galacticraft.api.power.EnergySource fonte) { return getMaxEnergyStored(); }

    // ---------- capability ----------

    @Override
    public boolean hasCapability(Capability<?> cap, EnumFacing facing) {
        return cap == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY
                || cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY
                || cap == CapabilityEnergy.ENERGY
                || super.hasCapability(cap, facing);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> cap, EnumFacing facing) {
        if (cap == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY
                || cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY
                || cap == CapabilityEnergy.ENERGY) {
            return (T) this;
        }
        return super.getCapability(cap, facing);
    }

    // ---------- fluido (entrada via bloco de canos) ----------

    private FluidTank tanquePara(FluidStack recurso) {
        if (recurso == null || recurso.getFluid() == null) {
            return null;
        }
        String nome = recurso.getFluid().getName();
        if (!CombustivelTier.aceitaFluido(tier, nome)) {
            return null;
        }
        if (tier == 6) {
            int i = CombustivelTier.tanqueFusao(nome);
            return i >= 0 ? tanques[i] : null;
        }
        if (tier == 2 || tier == 3) {
            String n = nome.toLowerCase();
            return (n.indexOf("oxygen") >= 0 || n.equals("oxy")) ? tanques[1] : tanques[0];
        }
        return tanques[0];
    }

    @Override
    public IFluidTankProperties[] getTankProperties() {
        IFluidTankProperties[] props = new IFluidTankProperties[tanques.length];
        for (int i = 0; i < tanques.length; i++) {
            final FluidTank t = tanques[i];
            props[i] = new IFluidTankProperties() {
                public FluidStack getContents() {
                    return t.getFluid();
                }

                public int getCapacity() {
                    return t.getCapacity();
                }

                public boolean canFill() {
                    return true;
                }

                public boolean canDrain() {
                    return false;
                }

                public boolean canFillFluidType(FluidStack recurso) {
                    return tanquePara(recurso) == t;
                }

                public boolean canDrainFluidType(FluidStack recurso) {
                    return false;
                }
            };
        }
        return props;
    }

    @Override
    public int fill(FluidStack recurso, boolean doFill) {
        FluidTank t = tanquePara(recurso);
        if (t == null) {
            return 0;
        }
        int aceito = t.fill(recurso, doFill);
        if (doFill && aceito > 0) {
            func_70296_d(); // markDirty
        }
        return aceito;
    }

    @Override
    public FluidStack drain(FluidStack recurso, boolean doDrain) {
        return null; // entrada apenas: nao devolve combustivel pros canos
    }

    @Override
    public FluidStack drain(int maximo, boolean doDrain) {
        return null;
    }

    // ---------- item (vareta / carga / celula) ----------

    public static String idDoItem(ItemStack stack) {
        if (stack == null || stack.func_190926_b() || stack.func_77973_b() == null
                || stack.func_77973_b().getRegistryName() == null) {
            return "";
        }
        return String.valueOf(stack.func_77973_b().getRegistryName());
    }

    public boolean aceitaItem(ItemStack stack) {
        return CombustivelTier.aceitaItem(tier, idDoItem(stack));
    }

    /**
     * Teto de pilha do item (getMaxStackSize = func_77976_d no runtime
     * 1.12.2; nao esta no stub, entao reflexao). v2.2.5: antes o teto
     * era 64 fixo e item de pilha 1/16 empilhava errado no motor.
     */
    private static int tetoPilha(ItemStack stack) {
        try {
            Object r = stack.getClass().getMethod("func_77976_d").invoke(stack);
            if (r instanceof Number) {
                return Math.max(1, Math.min(64, ((Number) r).intValue()));
            }
        } catch (Throwable t) { /* cai no 64 */ }
        return 64;
    }

    /**
     * Tags NBT iguais (getTagCompound = func_77978_p; reflexao, fora do
     * stub). v2.2.5: antes so id+meta casavam e item com NBT diferente
     * (carga/dano/dado do HBM) fundia na pilha errada, perdendo o NBT.
     * Se a reflexao falhar, NAO funde (seguro: usa outro espaco).
     */
    private static boolean mesmaTag(ItemStack a, ItemStack b) {
        try {
            Object ta = a.getClass().getMethod("func_77978_p").invoke(a);
            Object tb = b.getClass().getMethod("func_77978_p").invoke(b);
            if (ta == null || tb == null) {
                return ta == tb;
            }
            return ta.equals(tb);
        } catch (Throwable t) {
            return false;
        }
    }

    /** Insere o que couber; devolve quantos entraram. */
    public int inserirItem(ItemStack stack, boolean simular) {
        if (!aceitaItem(stack)) {
            return 0;
        }
        int teto = tetoPilha(stack);
        int restante = stack.func_190916_E(); // getCount
        for (int i = 0; i < ESPACOS_ITEM && restante > 0; i++) {
            if (itens[i].func_190926_b()) {
                int entra = Math.min(restante, teto);
                if (!simular) {
                    ItemStack copia = stack.func_77946_l(); // copy
                    copia.func_190920_e(entra);            // setCount
                    itens[i] = copia;
                }
                restante -= entra;
            } else if (idDoItem(itens[i]).equals(idDoItem(stack))
                    && itens[i].func_77960_j() == stack.func_77960_j() // getMetadata
                    && mesmaTag(itens[i], stack)) {
                int entra = Math.min(restante, teto - itens[i].func_190916_E());
                if (entra > 0) {
                    if (!simular) {
                        itens[i].func_190917_f(entra); // grow
                    }
                    restante -= entra;
                }
            }
        }
        int inseridos = stack.func_190916_E() - restante;
        if (!simular && inseridos > 0) {
            func_70296_d(); // markDirty
        }
        return inseridos;
    }

    @Override
    public int getSlots() {
        return ESPACOS_ITEM;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return itens[slot];
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (!aceitaItem(stack)) {
            return stack;
        }
        ItemStack resto = stack.func_77946_l();
        int inseridos = inserirItem(stack, simulate);
        resto.func_190920_e(stack.func_190916_E() - inseridos);
        return resto.func_190916_E() <= 0 ? ItemStack.field_190927_a : resto;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return ItemStack.field_190927_a; // entrada apenas
    }

    @Override
    public int getSlotLimit(int slot) {
        return 64;
    }

    // ---------- NBT ----------

    @Override
    public void func_145839_a(NBTTagCompound nbt) { // readFromNBT
        super.func_145839_a(nbt);
        try { energia = nbt.func_74762_e("energia"); queimaTicks = nbt.func_74762_e("queima"); } catch (Throwable t) {}
        for (int i = 0; i < tanques.length; i++) {
            String chave = "tanque" + i;
            if (nbt.func_74764_b(chave)) { // hasKey
                tanques[i].readFromNBT(nbt.func_74775_l(chave)); // getCompoundTag
            }
        }
        for (int i = 0; i < ESPACOS_ITEM; i++) {
            String chave = "item" + i;
            itens[i] = nbt.func_74764_b(chave)
                    ? new ItemStack(nbt.func_74775_l(chave))
                    : ItemStack.field_190927_a;
        }
    }

    @Override
    public NBTTagCompound func_189515_b(NBTTagCompound nbt) { // writeToNBT
        super.func_189515_b(nbt);
        try { nbt.func_74768_a("energia", energia); nbt.func_74768_a("queima", queimaTicks); } catch (Throwable t) {}
        for (int i = 0; i < tanques.length; i++) {
            NBTTagCompound t = new NBTTagCompound();
            tanques[i].writeToNBT(t);
            nbt.func_74782_a("tanque" + i, t); // setTag
        }
        for (int i = 0; i < ESPACOS_ITEM; i++) {
            if (!itens[i].func_190926_b()) {
                nbt.func_74782_a("item" + i, itens[i].func_77955_b(new NBTTagCompound())); // writeToNBT
            }
        }
        return nbt;
    }

    // Subclasses sem argumento: o Forge instancia a TileEntity assim ao carregar o mundo.
    public static class Tier1 extends TileEntityMotor { public Tier1() { super(1); } }
    public static class Tier2 extends TileEntityMotor { public Tier2() { super(2); } }
    public static class Tier3 extends TileEntityMotor { public Tier3() { super(3); } }
    public static class Sublight extends TileEntityMotor { public Sublight() { super(9); } }
    public static class Tier4 extends TileEntityMotor {
        public Tier4() { super(4); }
    }

    public static class Tier5 extends TileEntityMotor {
        public Tier5() { super(5); }
    }

    public static class Tier6 extends TileEntityMotor {
        public Tier6() { super(6); }
    }

    public static class Tier7 extends TileEntityMotor {
        public Tier7() { super(7); }
    }

    public static class Ionico extends TileEntityMotor {
        public Ionico() { super(CombustivelTier.IONICO); }
    }

    // ---------- Orion (Tier 5): radiacao ao redor quando abastecido ----------

    private int contadorTick = 0;

    public int cargasGuardadas() {
        int total = 0;
        for (int i = 0; i < ESPACOS_ITEM; i++) {
            if (!itens[i].func_190926_b()) {
                total += itens[i].func_190916_E();
            }
        }
        return total;
    }

    @Override
    public void func_73660_a() { // update (tick)
        if (field_145850_b == null || field_145850_b.field_72995_K) {
            return;
        }
        puxarReatorHbmVizinho();
        propulsao();
        if (tier != 5) {
            return;
        }
        if (++contadorTick % 20 != 0) {
            return; // 1x por segundo
        }
        int cargas = cargasGuardadas();
        if (cargas <= 0) {
            return; // sem carga nuclear dentro, sem radiacao
        }
        try {
            double reducaoMotor = reducaoBlindagemMotor();
            double cx = field_174879_c.func_177958_n() + 0.5D; // getX
            double cy = field_174879_c.func_177956_o() + 0.5D; // getY
            double cz = field_174879_c.func_177952_p() + 0.5D; // getZ
            for (int i = 0; i < field_145850_b.field_73010_i.size(); i++) {
                EntityPlayer jogador = field_145850_b.field_73010_i.get(i);
                if (criativo(jogador)) {
                    continue;
                }
                double dx = jogador.field_70165_t - cx;
                double dy = jogador.field_70163_u - cy;
                double dz = jogador.field_70161_v - cz;
                double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (dist > 10.0D) {
                    continue;
                }
                // Muita radiacao: ~10 RAD/s encostado (200 RAD do HBM em
                // ~20s), caindo com a distancia e com a quantidade de cargas.
                double rad = 10.0D * Math.min(4, cargas) / (1.0D + dist * dist * 0.15D);
                rad *= (1.0D - reducaoMotor);
                rad *= (1.0D - SpaceRadiation.blindagem(jogador, field_145850_b));
                if (rad > 0.001D) {
                    SpaceRadiation.aplicar(jogador, (float) rad);
                    if (contadorTick % 100 == 0) {
                        mensagem(jogador, "Radiacao do motor Orion! Afaste-se ou proteja com blocos de chumbo/concreto do HBM.");
                    }
                }
            }
        } catch (Throwable t) {
            // nunca derrubar o jogo por causa da radiacao do Orion
        }
    }

    /** Reator/gerador HBM encostado no motor alimenta direto (HE),
     *  sem bloco no meio. Com fio GC no meio, quem pega do reator e o
     *  cano de energia ja existente e o fio entrega no motor. */
    private void puxarReatorHbmVizinho() {
        int espaco = CAPACIDADE_ENERGIA - energia;
        if (espaco <= 0) return;
        for (EnumFacing lado : EnumFacing.values()) {
            if (espaco <= 0) break;
            TileEntity vizinho = field_145850_b.func_175625_s(field_174879_c.func_177972_a(lado));
            if (vizinho == null) continue;
            int obtido = TileEntityCanoEnergia.puxarHbm(vizinho, Math.min(50000, espaco));
            if (obtido > 0) {
                energia += obtido;
                espaco -= obtido;
                func_70296_d();
            }
        }
    }

    /** 0..0.95: casca 3x3x3 ao redor do motor feita de blindagem do HBM (padrao unico). */
    private double reducaoBlindagemMotor() {
        int peso = 0;
        int total = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) {
                        continue;
                    }
                    total += 3;
                    String nome = nomeBlocoVizinho(dx, dy, dz);
                    peso += SpaceRadiation.pesoBlindagemHbm(nome);
                }
            }
        }
        return total == 0 ? 0.0D : Math.min(0.95D, 0.95D * peso / total);
    }

    private String nomeBlocoVizinho(int dx, int dy, int dz) {
        try {
            Object pos = field_174879_c.func_177982_a(dx, dy, dz); // add
            Object state = field_145850_b.getClass()
                    .getMethod("func_180495_p", pos.getClass()).invoke(field_145850_b, pos);
            Object block = state.getClass().getMethod("func_177230_c").invoke(state); // getBlock
            Object nome = block.getClass().getMethod("getRegistryName").invoke(block);
            return nome == null ? "" : String.valueOf(nome).toLowerCase();
        } catch (Throwable t) {
            return "";
        }
    }

    // ---------- PROPULSAO (v2.0.0): motor pegando de verdade ----------
    // Ligar: sinal de redstone encostado (alavanca/botao/bloco de redstone).
    // Com combustivel/energia do tier: consome, particulas + som no bocal,
    // empurra entidades e move a estrutura conectada (ate 256 blocos) 1 bloco
    // por intervalo, na direcao CONTRARIA ao bocal (bocal pra baixo = sobe).
    private int queimaTicks = 0;
    private int tickPropulsao = 0;
    public boolean ligado = false;

    private int intervaloMovimento() {
        switch (tier) {
            case CombustivelTier.IONICO: return 40;
            case 1: return 20; case 2: return 16; case 3: return 12;
            case 4: return 10; case 5: return 6; case 6: return 4;
            case 7: return 2; case 9: return 8; default: return 20;
        }
    }
    private boolean drenarTanque(int i, int mb) {
        if (i >= tanques.length || tanques[i].getFluidAmount() < mb) return false;
        FluidStack f = tanques[i].getFluid();
        if (f == null) return false;
        FluidStack copia = f.copy(); copia.amount = mb;
        return tanques[i].drain(copia, true) != null;
    }
    private boolean temTanque(int i, int mb) {
        return i < tanques.length && tanques[i].getFluidAmount() >= mb;
    }
    private boolean consumirItemQueima(int ticksPorItem) {
        if (queimaTicks > 0) { queimaTicks--; return true; }
        for (int i = 0; i < ESPACOS_ITEM; i++) {
            if (!itens[i].func_190926_b()) {
                itens[i].func_190918_g(1); // shrink
                queimaTicks = ticksPorItem;
                func_70296_d();
                return true;
            }
        }
        return false;
    }
    /** Consome o combustivel/energia deste tick; true se o motor pode queimar. */
    private boolean consumir() {
        switch (tier) {
            case 1: return drenarTanque(0, 10);                       // combustivel foguete
            case 2: return temTanque(0,8) && temTanque(1,8) && drenarTanque(0,8) && drenarTanque(1,8); // querosene+O2
            case 3: return temTanque(0,6) && temTanque(1,6) && drenarTanque(0,6) && drenarTanque(1,6); // H2+O2
            case 4: return consumirItemQueima(1200);                  // vareta/pellet reator HBM
            case 5: return consumirItemQueima(100);                   // carga nuclear Orion
            case 6: return temTanque(0,5) && temTanque(1,5) && drenarTanque(0,5) && drenarTanque(1,5); // D+T
            case 7: // antimateria: fluido ou item
                if (temTanque(0, 2)) return drenarTanque(0, 2);
                return consumirItemQueima(600);
            case CombustivelTier.IONICO: // gas, bem pouco + energia
                if (energia < 100 || !temTanque(0, 1)) return false;
                if (tickPropulsao % 4 == 0 && !drenarTanque(0, 1)) return false;
                energia -= 100; return true;
            case 9: // sub-luz: so energia
                if (energia < 5000) return false;
                energia -= 5000; return true;
            default: return false;
        }
    }
    private boolean redstoneLigado() {
        try {
            Object r = field_145850_b.getClass().getMethod("func_175640_z", field_174879_c.getClass())
                    .invoke(field_145850_b, field_174879_c); // isBlockPowered
            return Boolean.TRUE.equals(r);
        } catch (Throwable t) { return false; }
    }
    private EnumFacing bocal() {
        try {
            Object state = field_145850_b.getClass().getMethod("func_180495_p", field_174879_c.getClass())
                    .invoke(field_145850_b, field_174879_c);
            Object f = state.getClass().getMethod("func_177229_b", net.minecraft.block.properties.IProperty.class)
                    .invoke(state, BlockMotor.FACING);
            return (EnumFacing) f;
        } catch (Throwable t) { return EnumFacing.DOWN; }
    }
    private static int[] vetor(EnumFacing f) {
        switch (f) {
            case DOWN: return new int[]{0,-1,0}; case UP: return new int[]{0,1,0};
            case NORTH: return new int[]{0,0,-1}; case SOUTH: return new int[]{0,0,1};
            case WEST: return new int[]{-1,0,0}; default: return new int[]{1,0,0};
        }
    }
    private void propulsao() {
        tickPropulsao++;
        ligado = redstoneLigado() && consumir();
        if (!ligado) return;
        func_70296_d();
        EnumFacing b = bocal();
        int[] v = vetor(b);
        particulasESom(v);
        empurrarEntidades(v);
        if (tickPropulsao % intervaloMovimento() == 0) {
            moverEstrutura(-v[0], -v[1], -v[2]);
        }
    }
    private void particulasESom(int[] v) {
        try {
            double x = field_174879_c.func_177958_n() + 0.5D + v[0] * 0.7D;
            double y = field_174879_c.func_177956_o() + 0.5D + v[1] * 0.7D;
            double z = field_174879_c.func_177952_p() + 0.5D + v[2] * 0.7D;
            String tipo = tier == CombustivelTier.IONICO ? "END_ROD" : (tier >= 6 ? "PORTAL" : "FLAME");
            Class<?> ept = Class.forName("net.minecraft.util.EnumParticleTypes");
            Object particula = Enum.valueOf((Class<Enum>) ept, tipo);
            // v2.2.5: particula de SERVIDOR (WorldServer.spawnParticle =
            // func_175739_a), que manda pra todos os jogadores perto.
            // Antes era func_175688_a (World.spawnParticle), que no
            // servidor nao mostra nada pra ninguem. Assinatura do
            // servidor: (tipo, x, y, z, qtd, offX, offY, offZ, velocidade,
            // params...) - sem vetor de velocidade por particula, entao
            // o espalhamento vai no offset, maior no eixo do bocal.
            java.lang.reflect.Method spawn = null;
            for (java.lang.reflect.Method m : field_145850_b.getClass().getMethods()) {
                // 1o parametro = EnumParticleTypes distingue da sobrecarga
                // func_175739_a(EntityPlayerMP, ...) do WorldServer.
                if (m.getName().equals("func_175739_a") && m.getParameterTypes().length >= 9
                        && m.getParameterTypes()[0] == ept) { spawn = m; break; }
            }
            if (spawn != null) {
                spawn.invoke(field_145850_b, particula, x, y, z,
                        Integer.valueOf(6),
                        Double.valueOf(0.15D + Math.abs(v[0]) * 0.35D),
                        Double.valueOf(0.15D + Math.abs(v[1]) * 0.35D),
                        Double.valueOf(0.15D + Math.abs(v[2]) * 0.35D),
                        Double.valueOf(0.05D), new int[0]);
            }
            if (tickPropulsao % 10 == 0) som(x, y, z);
        } catch (Throwable t) { /* particula/som nunca derruba o jogo */ }
    }
    private void som(double x, double y, double z) {
        try {
            Class<?> se = Class.forName("net.minecraft.util.SoundEvent");
            Object registro = se.getField("field_187505_a").get(null); // REGISTRY (tentativa)
            Object evento = null;
            try {
                Class<?> rl = Class.forName("net.minecraft.util.ResourceLocation");
                Object chave = rl.getConstructor(String.class).newInstance(
                        tier == 5 ? "minecraft:entity.generic.explode" : "minecraft:block.fire.ambient");
                evento = registro.getClass().getMethod("func_82594_a", Object.class).invoke(registro, chave);
            } catch (Throwable t) {}
            if (evento == null) return;
            Class<?> sc = Class.forName("net.minecraft.util.SoundCategory");
            Object categoria = Enum.valueOf((Class<Enum>) sc, "BLOCKS");
            for (java.lang.reflect.Method m : field_145850_b.getClass().getMethods()) {
                if (m.getName().equals("func_184133_a") && m.getParameterTypes().length == 8) {
                    m.invoke(field_145850_b, null, x, y, z, evento, categoria, 1.0F, 0.8F);
                    break;
                }
            }
        } catch (Throwable t) {}
    }
    private void empurrarEntidades(int[] v) {
        try {
            java.lang.reflect.Field f = field_145850_b.getClass().getField("field_72996_f"); // loadedEntityList
            java.util.List<?> entidades = (java.util.List<?>) f.get(field_145850_b);
            double cx = field_174879_c.func_177958_n() + 0.5D;
            double cy = field_174879_c.func_177956_o() + 0.5D;
            double cz = field_174879_c.func_177952_p() + 0.5D;
            double forca = 0.08D + tier * 0.02D;
            for (Object e : new java.util.ArrayList<Object>(entidades)) {
                double ex = e.getClass().getField("field_70165_t").getDouble(e);
                double ey = e.getClass().getField("field_70163_u").getDouble(e);
                double ez = e.getClass().getField("field_70161_v").getDouble(e);
                double dx = ex - cx, dy = ey - cy, dz = ez - cz;
                double dist2 = dx*dx + dy*dy + dz*dz;
                if (dist2 > 16.0D) continue;
                double lado = dx*v[0] + dy*v[1] + dz*v[2]; // >0 lado do bocal (exaustao)
                double s = lado > 0 ? forca : -forca * 1.5D; // exaustao empurra pra fora; empuxo puxa/empurra contrario
                if (lado <= 0 && dist2 > 4.0D) continue;
                java.lang.reflect.Field mx = e.getClass().getField("field_70159_w");
                java.lang.reflect.Field my = e.getClass().getField("field_70181_x");
                java.lang.reflect.Field mz = e.getClass().getField("field_70179_y");
                mx.setDouble(e, mx.getDouble(e) + v[0] * s);
                my.setDouble(e, my.getDouble(e) + v[1] * s + (v[1] < 0 && lado <= 0 ? 0.05D : 0));
                mz.setDouble(e, mz.getDouble(e) + v[2] * s);
                try { e.getClass().getField("field_70133_I").setBoolean(e, true); } catch (Throwable t) {}
            }
        } catch (Throwable t) {}
    }
    /** Move a estrutura conectada (BFS, max 256 blocos, sem bedrock) 1 bloco. */
    private void moverEstrutura(int dx, int dy, int dz) {
        try {
            java.util.Set<String> vistos = new java.util.HashSet<String>();
            java.util.List<int[]> blocos = new java.util.ArrayList<int[]>();
            java.util.ArrayDeque<int[]> fila = new java.util.ArrayDeque<int[]>();
            int[] inicio = {field_174879_c.func_177958_n(), field_174879_c.func_177956_o(), field_174879_c.func_177952_p()};
            fila.add(inicio); vistos.add(chave(inicio));
            int[][] dirs = {{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};
            while (!fila.isEmpty()) {
                int[] p = fila.poll();
                if (!solido(p)) continue;
                blocos.add(p);
                if (blocos.size() > 256) return; // grande demais / encostado no chao: nao move
                for (int[] d : dirs) {
                    int[] q = {p[0]+d[0], p[1]+d[1], p[2]+d[2]};
                    if (vistos.add(chave(q)) && solido(q)) fila.add(q);
                }
            }
            if (blocos.isEmpty()) return;
            java.util.Set<String> conjunto = new java.util.HashSet<String>();
            for (int[] p : blocos) conjunto.add(chave(p));
            for (int[] p : blocos) {
                int[] q = {p[0]+dx, p[1]+dy, p[2]+dz};
                if (q[1] < 1 || q[1] > 254) return;
                if (!conjunto.contains(chave(q)) && solido(q)) return; // destino ocupado
            }
            // salva estado + TE, apaga, recoloca
            java.util.List<Object[]> salvos = new java.util.ArrayList<Object[]>();
            for (int[] p : blocos) {
                Object pos = pos(p);
                Object state = estado(pos);
                TileEntity te = field_145850_b.func_175625_s((net.minecraft.util.math.BlockPos) pos);
                NBTTagCompound nbt = te == null ? null : te.func_189515_b(new NBTTagCompound());
                salvos.add(new Object[]{p, state, nbt});
            }
            Object ar = estadoAr();
            for (Object[] s : salvos) {
                // v2.2.5: remove a TE ANTES de apagar o bloco, senao bau/
                // maquina derruba/duplica o conteudo ao virar ar.
                removerTileEntity(pos((int[]) s[0]));
                setEstado(pos((int[]) s[0]), ar);
            }
            for (Object[] s : salvos) {
                int[] p = (int[]) s[0];
                int[] q = {p[0]+dx, p[1]+dy, p[2]+dz};
                Object destino = pos(q);
                setEstado(destino, s[1]);
                if (s[2] != null) {
                    TileEntity te = field_145850_b.func_175625_s((net.minecraft.util.math.BlockPos) destino);
                    if (te != null) {
                        // v2.2.5: x/y/z do NBT tem que ser a posicao NOVA
                        // antes de carregar, senao a TE volta pra antiga.
                        NBTTagCompound nbt = (NBTTagCompound) s[2];
                        nbt.func_74768_a("x", q[0]); // setInteger
                        nbt.func_74768_a("y", q[1]);
                        nbt.func_74768_a("z", q[2]);
                        te.func_145839_a(nbt);
                        te.func_70296_d();
                    }
                }
            }
        } catch (Throwable t) { /* estrutura nao move, motor continua queimando */ }
    }
    private static String chave(int[] p) { return p[0] + "," + p[1] + "," + p[2]; }
    private Object pos(int[] p) throws Exception {
        return Class.forName("net.minecraft.util.math.BlockPos")
                .getConstructor(int.class, int.class, int.class).newInstance(p[0], p[1], p[2]);
    }
    private Object estado(Object pos) throws Exception {
        return field_145850_b.getClass().getMethod("func_180495_p", pos.getClass()).invoke(field_145850_b, pos);
    }
    private Object estadoAr() throws Exception {
        Class<?> blocks = Class.forName("net.minecraft.init.Blocks");
        Object ar = blocks.getField("field_150350_a").get(null); // AIR
        return ar.getClass().getMethod("func_176223_P").invoke(ar); // getDefaultState
    }
    /** World.removeTileEntity = func_175713_t (reflexao, fora do stub). */
    private void removerTileEntity(Object pos) {
        try {
            field_145850_b.getClass().getMethod("func_175713_t", pos.getClass())
                    .invoke(field_145850_b, pos);
        } catch (Throwable t) { /* sem TE ou metodo ausente: segue */ }
    }
    private void setEstado(Object pos, Object state) throws Exception {
        for (java.lang.reflect.Method m : field_145850_b.getClass().getMethods()) {
            if (m.getName().equals("func_175656_a") && m.getParameterTypes().length == 3) {
                m.invoke(field_145850_b, pos, state, 3); return;
            }
        }
    }
    private boolean solido(int[] p) {
        try {
            Object pos = pos(p);
            Object r = field_145850_b.getClass().getMethod("func_175623_d", pos.getClass())
                    .invoke(field_145850_b, pos); // isAirBlock
            if (Boolean.TRUE.equals(r)) return false;
            Object state = estado(pos);
            Object block = state.getClass().getMethod("func_177230_c").invoke(state);
            Object nome = block.getClass().getMethod("getRegistryName").invoke(block);
            String n = nome == null ? "" : String.valueOf(nome);
            return !n.equals("minecraft:bedrock");
        } catch (Throwable t) { return false; }
    }

    private static boolean criativo(EntityPlayer jogador) {
        try {
            java.lang.reflect.Field f = jogador.getClass().getField("field_71075_bZ"); // capabilities
            Object caps = f.get(jogador);
            return Boolean.TRUE.equals(caps.getClass().getField("field_75098_d").get(caps)); // isCreativeMode
        } catch (Throwable t) {
            return false;
        }
    }

    private static void mensagem(EntityPlayer jogador, String texto) {
        try {
            Class<?> tcs = Class.forName("net.minecraft.util.text.TextComponentString");
            Object comp = tcs.getConstructor(String.class).newInstance(texto);
            Class<?> itc = Class.forName("net.minecraft.util.text.ITextComponent");
            jogador.getClass().getMethod("func_145747_a", itc).invoke(jogador, comp);
        } catch (Throwable t) {
            // ignora
        }
    }
}
