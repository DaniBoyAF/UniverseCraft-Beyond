package uc.dependencias;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidTankProperties;

/**
 * Bloco de Canos: tanque de 4000 mB que conduz combustivel e gas
 * (fluido do Forge, ex. fuel do Galacticraft e oxigenio) entre os
 * vizinhos dos 6 lados, pela capability padrao IFluidHandler - a
 * mesma que canos/tanques do GC e maquinas compativeis usam.
 * A cada tick iguala o nivel com vizinhos (empurra pra quem esta
 * mais vazio, puxa de quem esta mais cheio), ate 100 mB/tick/lado.
 */
public class TileEntityCanos extends TileEntity implements ITickable {

    protected int capacidade() { return 4000; }
    protected int taxa() { return 100; }
    protected final FluidTank tanque = new FluidTank(capacidade());

    /** Cano de Titanio: mais capacidade e vazao. */
    public static class Titanio extends TileEntityCanos {
        @Override protected int capacidade() { return 16000; }
        @Override protected int taxa() { return 400; }
    }

        /** Cano de Desh Protegido: vazao maior ainda. */
    public static class Desh extends TileEntityCanos {
        @Override protected int capacidade() { return 16000; }
        @Override protected int taxa() { return 800; }
    }

    @Override
    public boolean hasCapability(Capability<?> cap, EnumFacing facing) {
        return cap == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY
                || super.hasCapability(cap, facing);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> cap, EnumFacing facing) {
        if (cap == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) {
            return (T) tanque;
        }
        return super.getCapability(cap, facing);
    }

    @Override
    public void func_73660_a() { // update (tick)
        if (field_145850_b == null || field_145850_b.field_72995_K) {
            return;
        }
        // Baixo primeiro (gravidade), depois cima, depois lados.
        EnumFacing[] ordem = { EnumFacing.DOWN, EnumFacing.UP, EnumFacing.NORTH,
                EnumFacing.SOUTH, EnumFacing.WEST, EnumFacing.EAST };
        for (EnumFacing lado : ordem) {
            TileEntity vizinho = field_145850_b.func_175625_s(field_174879_c.func_177972_a(lado));
            if (vizinho == null) {
                continue;
            }
            IFluidHandler outro = handlerVizinho(vizinho, lado);
            if (outro == null) {
                continue;
            }
            if (lado == EnumFacing.DOWN) {
                // Gravidade: combustivel/gas sempre desce, sem igualar
                // nivel (era isso que travava a passagem pra baixo).
                transferir(tanque, outro, taxa());
            } else if (lado == EnumFacing.UP) {
                // v2.2.5: motor (ou vizinho nao-drenavel) EM CIMA recebe
                // empurrado pra cima; antes o cano so puxava de cima e
                // motor em cima do cano nunca abastecia. Vizinho
                // drenavel em cima: puxa pra completar a descida.
                if (ehDestinoSemDreno(vizinho, outro)) {
                    transferir(tanque, outro, taxa());
                } else {
                    transferir(outro, tanque, taxa());
                }
            } else if (ehDestinoSemDreno(vizinho, outro)) {
                // (v2.2.6: fill-only vale mesmo com tanque de saida
                // drenavel de outro fluido - ver ehDestinoSemDreno)
                // v2.2.5: motor/nao-drenavel do lado recebe SEM comparar
                // percentual - antes, motor com tanque grande e mais
                // cheio (em %) que o cano bloqueava a entrada mesmo
                // cabendo fluido. O fill do destino ja recusa o que
                // nao cabe / fluido errado.
                transferir(tanque, outro, taxa());
            } else {
                // Igualacao so contra o tanque COMPATIVEL do vizinho
                // (mesmo fluido, ou vazio que aceita o meu); antes
                // somava TODOS os tanques dele e maquina de 2 tanques
                // (ex. oxigenio cheio) travava o combustivel.
                double meuNivel = nivel(tanque.getFluidAmount(), tanque.getCapacity());
                int[] dados = dadosTanqueCompativel(outro);
                if (dados == null) {
                    continue; // nenhum tanque compativel: nada a igualar
                }
                double nivelOutro = nivel(dados[0], dados[1]);
                if (meuNivel > nivelOutro) {
                    transferir(tanque, outro, taxa());
                } else if (nivelOutro > meuNivel) {
                    transferir(outro, tanque, taxa());
                }
            }
        }
    }

    /**
     * Handler do vizinho pela face oposta; se a maquina nao expoe
     * capability naquela face (comum em cima/baixo), tenta sem face
     * (null), que e o padrao Forge pra "qualquer lado".
     */
    protected static IFluidHandler handlerVizinho(TileEntity vizinho, EnumFacing lado) {
        try {
            if (vizinho.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY,
                    lado.func_176734_d())) {
                IFluidHandler h = vizinho.getCapability(
                        CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, lado.func_176734_d());
                if (h != null) return h;
            }
            if (vizinho.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, null)) {
                return vizinho.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, null);
            }
        } catch (Throwable t) {
            // vizinho com capability quebrada: ignora
        }
        return null;
    }

    private static double nivel(int qtd, int cap) {
        return cap <= 0 ? 0.0D : (double) qtd / (double) cap;
    }

    private static String nomeFluido(FluidStack s) {
        return s == null || s.getFluid() == null ? null : s.getFluid().getName();
    }

    private static boolean mesmoFluido(FluidStack a, FluidStack b) {
        String na = nomeFluido(a);
        return na != null && na.equals(nomeFluido(b));
    }

    /**
     * Destino que so recebe o MEU fluido (motor nosso, ou handler
     * cujos tanques compativeis com o meu tipo sao fill-only):
     * empurrar sem comparar nivel, porque ele nunca devolve o meu
     * fluido e o percentual dele nao e referencia valida.
     * v2.2.6: maquina de 2 tanques (entrada fill-only + saida
     * drenavel de OUTRO fluido) tambem e sem-dreno pro meu fluido -
     * antes o tanque de saida anulava a regra, a igualacao comparava
     * com a entrada cheia e o cano tentava puxar em vez de empurrar.
     * Tanque compativel drenavel do mesmo fluido continua fonte.
     * Cano vazio nao e destino sem-dreno: ele puxa da saida.
     */
    private boolean ehDestinoSemDreno(TileEntity vizinho, IFluidHandler h) {
        if (vizinho instanceof TileEntityMotor) {
            return true;
        }
        try {
            FluidStack meu = tanque.getFluid();
            if (meu == null || meu.amount <= 0 || meu.getFluid() == null) {
                return false;
            }
            IFluidTankProperties[] props = h.getTankProperties();
            if (props == null || props.length == 0) {
                return false;
            }
            boolean algumCompativelRecebe = false;
            for (IFluidTankProperties p : props) {
                if (p == null) continue;
                FluidStack dentro = p.getContents();
                boolean mesmo = mesmoFluido(dentro, meu);
                boolean aceitaTipo = p.canFill() && p.canFillFluidType(meu);
                if (!mesmo && !aceitaTipo) {
                    continue; // tanque de outro fluido: nao conta
                }
                if (p.canDrain() && p.canDrainFluidType(meu)) {
                    return false; // compativel drenavel: e fonte
                }
                if (aceitaTipo) algumCompativelRecebe = true;
            }
            return algumCompativelRecebe;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * {qtd, capacidade} SO do tanque do vizinho compativel com o meu
     * fluido. v2.2.6: entre varios compativeis vale o que ACEITA
     * (canFill + canFillFluidType + espaco livre, nivel mais baixo),
     * nao o primeiro da lista - antes um primeiro tanque compativel
     * cheio escondia o segundo com espaco e travava a passagem.
     * Sem nenhum que aceite, vale o compativel drenavel mais cheio
     * (fonte pra puxar na igualacao). Se eu estou vazio, o
     * compativel e o tanque drenavel mais cheio dele. null = nenhum.
     */
    private int[] dadosTanqueCompativel(IFluidHandler h) {
        try {
            FluidStack meu = tanque.getFluid();
            IFluidTankProperties[] props = h.getTankProperties();
            if (props == null) {
                return null;
            }
            int[] melhorAceita = null;
            int[] melhorDrenavel = null;
            for (IFluidTankProperties p : props) {
                if (p == null) continue;
                FluidStack dentro = p.getContents();
                int qtd = dentro == null ? 0 : Math.max(0, dentro.amount);
                if (meu != null && meu.amount > 0 && meu.getFluid() != null) {
                    boolean mesmo = mesmoFluido(dentro, meu);
                    boolean vazio = dentro == null || dentro.amount <= 0;
                    if (!mesmo && !vazio) continue;
                    int espaco = p.getCapacity() - qtd;
                    if (p.canFill() && p.canFillFluidType(meu) && espaco > 0) {
                        if (melhorAceita == null
                                || nivel(qtd, p.getCapacity())
                                        < nivel(melhorAceita[0], melhorAceita[1])) {
                            melhorAceita = new int[] { qtd, p.getCapacity() };
                        }
                    }
                    if (mesmo && qtd > 0 && p.canDrain() && p.canDrainFluidType(meu)) {
                        if (melhorDrenavel == null
                                || nivel(qtd, p.getCapacity())
                                        > nivel(melhorDrenavel[0], melhorDrenavel[1])) {
                            melhorDrenavel = new int[] { qtd, p.getCapacity() };
                        }
                    }
                } else {
                    // eu vazio: fonte = tanque drenavel com fluido
                    if (dentro != null && dentro.amount > 0 && p.canDrain()
                            && p.canDrainFluidType(dentro)) {
                        if (melhorDrenavel == null || dentro.amount > melhorDrenavel[0]) {
                            melhorDrenavel = new int[] { dentro.amount, p.getCapacity() };
                        }
                    }
                }
            }
            return melhorAceita != null ? melhorAceita : melhorDrenavel;
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * Fluido do tanque drenavel mais cheio do handler (fonte segura
     * pro cano vazio puxar): so tanque canDrain + canDrainFluidType.
     * null se nenhum tanque drenavel com fluido.
     */
    private static FluidStack fluidoFonteDrenavel(IFluidHandler h, int maximo) {
        try {
            IFluidTankProperties[] props = h.getTankProperties();
            if (props == null) return null;
            FluidStack melhor = null;
            for (IFluidTankProperties p : props) {
                if (p == null) continue;
                FluidStack dentro = p.getContents();
                if (dentro != null && dentro.amount > 0 && dentro.getFluid() != null
                        && p.canDrain() && p.canDrainFluidType(dentro)) {
                    if (melhor == null || dentro.amount > melhor.amount) {
                        melhor = dentro;
                    }
                }
            }
            return melhor == null ? null
                    : new FluidStack(melhor.getFluid(), maximo);
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean temPropriedades(IFluidHandler h) {
        try {
            IFluidTankProperties[] props = h.getTankProperties();
            if (props == null) return false;
            for (IFluidTankProperties p : props) {
                if (p != null) return true;
            }
        } catch (Throwable t) { /* sem propriedades legiveis */ }
        return false;
    }

    /**
     * Transfere drenando POR TIPO, nunca generico quando da pra
     * escolher: empurrando vale o meu fluido; puxando com fluido no
     * cano, so o mesmo tipo; puxando com cano vazio, so o fluido de
     * tanque drenavel (nunca o da entrada fill-only de maquina de 2
     * tanques). Se o handler ignora o tipo na simulacao, aborta
     * antes de drenar; se drenar fluido errado mesmo assim,
     * devolve pra origem e nao contamina o cano (v2.2.6). Handler
     * sem propriedades de tanque: dreno generico simulado, que e o
     * que ele proprio oferece.
     */
    protected void transferir(IFluidHandler de, IFluidHandler para, int maximo) {
        if (maximo <= 0) return;
        try {
            FluidStack meu = tanque.getFluid();
            FluidStack pedido = null;
            boolean generico = false;
            if (de == tanque) {
                if (meu == null || meu.amount <= 0 || meu.getFluid() == null) return;
                pedido = new FluidStack(meu.getFluid(), maximo);
            } else if (para == tanque && meu != null && meu.amount > 0
                    && meu.getFluid() != null) {
                pedido = new FluidStack(meu.getFluid(), maximo);
            } else if (para == tanque) {
                pedido = fluidoFonteDrenavel(de, maximo);
                if (pedido == null) {
                    if (temPropriedades(de)) return; // nada drenavel: nao puxar errado
                    generico = true;
                }
            } else {
                generico = true;
            }
            FluidStack simulado = generico ? de.drain(maximo, false)
                    : de.drain(pedido, false);
            if (simulado == null || simulado.amount <= 0) {
                return;
            }
            if (pedido != null && !mesmoFluido(simulado, pedido)) {
                return; // handler ignorou o tipo: nao drenar o errado
            }
            int aceito = Math.min(para.fill(simulado, false), simulado.amount);
            if (aceito <= 0) {
                return;
            }
            FluidStack tirado;
            if (generico) {
                tirado = de.drain(aceito, true);
            } else {
                pedido.amount = aceito;
                tirado = de.drain(pedido, true);
            }
            if (tirado == null || tirado.amount <= 0) {
                return;
            }
            if (pedido != null && !mesmoFluido(tirado, pedido)) {
                de.fill(tirado, true); // devolve o fluido errado
                return;
            }
            int preenchido = para.fill(tirado, true);
            if (preenchido < tirado.amount) {
                // destino aceitou menos que o simulado: resto volta
                FluidStack resto = tirado.copy();
                resto.amount = tirado.amount - Math.max(0, preenchido);
                de.fill(resto, true);
            }
            if (preenchido > 0) {
                func_70296_d(); // markDirty
            }
        } catch (Throwable t) {
            // handler quebrado do vizinho: ignora neste tick
        }
    }

    @Override
    public void func_145839_a(NBTTagCompound nbt) { // readFromNBT
        super.func_145839_a(nbt);
        tanque.readFromNBT(nbt);
    }

    @Override
    public NBTTagCompound func_189515_b(NBTTagCompound nbt) { // writeToNBT
        super.func_189515_b(nbt);
        tanque.writeToNBT(nbt);
        return nbt;
    }
}
