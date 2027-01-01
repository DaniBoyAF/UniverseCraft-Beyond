package uc.dependencias;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Nave propria do UniverseCraft (logica tipo DaVinci, sem DaVinci):
 * estrutura montada bloco a bloco vira esta entidade ao clicar no
 * Manche da Nave com a mao vazia; clique na nave monta pra pilotar
 * (WASD + olhar, espaco sobe); shift+clique desmonta e volta a ser
 * bloco, com estado e TileEntity (combustivel dos motores)
 * restaurados. Motores da estrutura dao empuxo contrario ao bocal
 * QUEIMANDO o combustivel/energia guardados (NBT dos TileEntities).
 *
 * v2.2.0 (pedido do Daniel): parar no meio do espaco NAO e de graca.
 * Gravidade cheia perto do chao e diminuindo com a altura (quase zero
 * acima de y=1000, antes do mapa celeste do GC). Com piloto a bordo,
 * segurar a nave parada (hover) queima os motores de bocal pra baixo;
 * estabilizar deriva/giro queima gas dos motores ionicos (RCS, igual
 * propelente de manobra da vida real). Sem combustivel: cai onde ha
 * gravidade e deriva onde nao ha.
 *
 * v2.2.2 (correcoes depois do teste da 2.2.0 no PC, log 30/12/2026):
 * - passageiros sao o METODO func_184188_bt() (getPassengers), nao um
 *   campo: o campo inventado daria NoSuchFieldError no 1o tick.
 * - W/S e field_191988_bg (moveForward); field_70701_bs e
 *   moveVertical, entao o W nunca moveria a nave.
 * - tier do motor por id exato: "tier4_fission"/"tier6_fusion"
 *   contem "ion" e eram tratados como motor ionico.
 * - chao de verdade: pousada a nave nao queima hover nem afunda pelo
 *   terreno (antes so existia o piso y=1).
 * - forca do Tier 1 acima da gravidade: 1 motor segura hover.
 * - empuxo lateral gira junto com a nave; desmontar gira a estrutura
 *   de 90 em 90 graus e recusa acima de y=255 (bloco nao some).
 * Nomes SRG conferidos no MCP stable-39 e no bytecode do GC 4.0.7.
 */
public class EntityNave extends Entity {

    private static final DataParameter<String> BLOCOS =
            EntityDataManager.func_187226_a(EntityNave.class, DataSerializers.field_187194_d);
    private static final DataParameter<Float> YAW_BASE =
            EntityDataManager.func_187226_a(EntityNave.class, DataSerializers.field_187193_c);

    public static class BlocoNave {
        public String id; public int meta; public int dx, dy, dz;
        public NBTTagCompound te;
    }

    public final List<BlocoNave> blocos = new ArrayList<BlocoNave>();
    private String cacheCliente = null;
    private int tickNave = 0;
    private float yawAnterior = 0.0F;
    private float yawBase = 0.0F; // yaw do piloto ao montar (referencia da estrutura)
    private boolean yawBaseDefinido = false;
    private double derivaX = 0.0D, derivaZ = 0.0D;
    public final List<BlocoNave> blocosCliente = new ArrayList<BlocoNave>();

    public EntityNave(World world) {
        super(world);
        func_70105_a(3.0F, 3.0F);
        field_70145_X = true; // noClip
        func_189654_d(true);  // setNoGravity
    }

    @Override protected void func_70088_a() { // entityInit
        field_70180_af.func_187214_a(BLOCOS, "");
        field_70180_af.func_187214_a(YAW_BASE, Float.valueOf(0.0F));
    }

    public void definirBlocos(List<BlocoNave> lista) {
        blocos.clear();
        blocos.addAll(lista);
        StringBuilder sb = new StringBuilder();
        for (BlocoNave b : lista) {
            if (sb.length() > 0) sb.append(';');
            sb.append(b.id).append('|').append(b.meta).append('|')
              .append(b.dx).append(',').append(b.dy).append(',').append(b.dz);
        }
        // set (func_187227_b) ja marca dirty pra sincronizar.
        // o metodo antigo de marcar dirty NAO existe no runtime 1.12.2 (NoSuchMethodError
        // no clique do manche, log da 2.2.0) - nao chamar.
        field_70180_af.func_187227_b(BLOCOS, sb.toString());
        aplicarTamanho(lista);
    }

    public void definirYawBase(float yaw) {
        yawBase = yaw;
        yawAnterior = yaw;
        yawBaseDefinido = true;
        try { field_70180_af.func_187227_b(YAW_BASE, Float.valueOf(yaw)); } catch (Throwable t) {}
    }

    /** Yaw de montagem sincronizado (render/AABB do cliente usam). */
    public float yawBaseSincronizado() {
        if (!field_70170_p.field_72995_K) return yawBase;
        try {
            Float f = field_70180_af.func_187225_a(YAW_BASE);
            return f == null ? 0.0F : f.floatValue();
        } catch (Throwable t) { return 0.0F; }
    }

    private void aplicarTamanho(List<BlocoNave> lista) {
        float largura = 3.0F, altura = 3.0F;
        for (BlocoNave b : lista) {
            largura = Math.max(largura, Math.max(Math.abs(b.dx), Math.abs(b.dz)) * 2.0F + 1.0F);
            altura = Math.max(altura, Math.abs(b.dy) + 1.0F);
        }
        func_70105_a(Math.min(largura, 16.0F), Math.min(altura, 16.0F));
    }

    /** Lista pro render do cliente, vinda do DataManager sincronizado. */
    public List<BlocoNave> blocosParaRender() {
        if (!field_70170_p.field_72995_K) return blocos;
        String s = field_70180_af.func_187225_a(BLOCOS);
        if (s == null) s = "";
        if (!s.equals(cacheCliente)) {
            cacheCliente = s;
            blocosCliente.clear();
            if (s.length() > 0) {
                for (String parte : s.split(";")) {
                    try {
                        String[] p = parte.split("\\|");
                        String[] c = p[2].split(",");
                        BlocoNave b = new BlocoNave();
                        b.id = p[0]; b.meta = Integer.parseInt(p[1]);
                        b.dx = Integer.parseInt(c[0]); b.dy = Integer.parseInt(c[1]); b.dz = Integer.parseInt(c[2]);
                        blocosCliente.add(b);
                    } catch (Throwable t) { /* ignora bloco malformado */ }
                }
                aplicarTamanho(blocosCliente);
            }
        }
        return blocosCliente;
    }

    @Override public boolean func_70067_L() { return true; } // canBeCollidedWith
    @Override public AxisAlignedBB func_70114_g() { return func_174813_aQ(); }

    @Override
    public AxisAlignedBB func_174813_aQ() { // getEntityBoundingBox: caixa da estrutura
        List<BlocoNave> lista = field_70170_p.field_72995_K ? blocosParaRender() : blocos;
        if (lista == null || lista.isEmpty()) return super.func_174813_aQ();
        double rad = Math.toRadians(field_70177_z - yawBaseSincronizado());
        double cos = Math.cos(rad), sin = Math.sin(rad);
        double minX = 1.0E9D, minY = 1.0E9D, minZ = 1.0E9D;
        double maxX = -1.0E9D, maxY = -1.0E9D, maxZ = -1.0E9D;
        for (BlocoNave b : lista) {
            double rx = b.dx * cos - b.dz * sin;
            double rz = b.dx * sin + b.dz * cos;
            minX = Math.min(minX, rx - 0.5D); maxX = Math.max(maxX, rx + 0.5D);
            minY = Math.min(minY, b.dy - 0.5D); maxY = Math.max(maxY, b.dy + 0.5D);
            minZ = Math.min(minZ, rz - 0.5D); maxZ = Math.max(maxZ, rz + 0.5D);
        }
        return new AxisAlignedBB(field_70165_t + minX, field_70163_u + minY, field_70161_v + minZ,
                field_70165_t + maxX, field_70163_u + maxY, field_70161_v + maxZ);
    }
    @Override public double func_70042_X() { return 1.0D; } // getMountedYOffset

    @Override
    public void func_184232_k(Entity passageiro) { // updatePassenger: assento no manche
        passageiro.func_70107_b(field_70165_t, field_70163_u + 1.0D, field_70161_v);
    }

    private Entity piloto() {
        List<Entity> ps = func_184188_bt(); // getPassengers
        return (ps == null || ps.isEmpty()) ? null : ps.get(0);
    }

    @Override
    public boolean func_184230_a(EntityPlayer jogador, EnumHand mao) { // processInitialInteract
        if (field_70170_p.field_72995_K) return true;
        if (mao != EnumHand.MAIN_HAND) return true; // mao secundaria nao repete a acao
        if (jogador.func_70093_af()) { // shift+clique: desmonta, volta bloco
            desmontar(jogador);
            return true;
        }
        if (piloto() == null) {
            jogador.func_184205_a(this, true); // startRiding
            mensagem(jogador, "Pilotando: W/S frente/tras, A/D lados, espaco sobe, olhar pra baixo + W desce. Parar no ar GASTA combustivel (hover); estabilizar gasta gas do motor ionico (RCS). Sem combustivel a nave cai/deriva. Shift sai; shift+clique desmonta.");
        }
        return true;
    }

    /** Offset (dx,dz) girado pelo giro atual da nave. */
    private double[] offsetGirado(BlocoNave b) {
        double rad = Math.toRadians(field_70177_z - yawBase);
        double cos = Math.cos(rad), sin = Math.sin(rad);
        return new double[] {b.dx * cos - b.dz * sin, b.dx * sin + b.dz * cos};
    }

    /**
     * Altura (posY) em que a nave fica apoiada no bloco solido logo
     * abaixo de algum bloco da estrutura; NaN se nao tem apoio.
     * Serve pro pouso encostar no chao em vez de flutuar.
     */
    private double alturaApoio() {
        double apoio = Double.NaN;
        for (BlocoNave b : blocos) {
            double[] r = offsetGirado(b);
            double fundoY = field_70163_u + b.dy - 0.5D;
            int bx = (int) Math.floor(field_70165_t + r[0]);
            int by = (int) Math.floor(fundoY - 0.55D);
            int bz = (int) Math.floor(field_70161_v + r[1]);
            if (by < 0) return 1.0D - b.dy + 0.5D;
            try {
                if (!field_70170_p.func_175623_d(new BlockPos(bx, by, bz))) { // isAirBlock
                    double desejado = (by + 1.0D) - b.dy + 0.5D;
                    if (Double.isNaN(apoio) || desejado > apoio) apoio = desejado;
                }
            } catch (Throwable t) { /* segue */ }
        }
        return apoio;
    }

    private boolean apoiadaNoChao() {
        return !Double.isNaN(alturaApoio());
    }

    /** Algum bloco da estrutura (na posicao candidata) bate em bloco do mundo? */
    private boolean colide(double nx, double ny, double nz) {
        for (BlocoNave b : blocos) {
            double[] r = offsetGirado(b);
            double cx = nx + r[0], cy = ny + b.dy, cz = nz + r[1];
            int x0 = (int) Math.floor(cx - 0.5D + 0.01D), x1 = (int) Math.floor(cx + 0.5D - 0.01D);
            int y0 = (int) Math.floor(cy - 0.5D + 0.01D), y1 = (int) Math.floor(cy + 0.5D - 0.01D);
            int z0 = (int) Math.floor(cz - 0.5D + 0.01D), z1 = (int) Math.floor(cz + 0.5D - 0.01D);
            for (int bx = x0; bx <= x1; bx++) {
                for (int by = y0; by <= y1; by++) {
                    for (int bz = z0; bz <= z1; bz++) {
                        try {
                            if (!field_70170_p.func_175623_d(new BlockPos(bx, by, bz))) return true;
                        } catch (Throwable t) { /* segue */ }
                    }
                }
            }
        }
        return false;
    }

    @Override
    public void func_70071_h_() { // onUpdate
        super.func_70071_h_();
        if (field_70170_p.field_72995_K) return;
        tickNave++;
        double y = field_70163_u;
        double grav = SaturnRings.ehAneis(field_70170_p) ? 0.006D : gravidade(y); // aneis: microgravidade; senao 0.04 -> ~0 em y=1000
        boolean noChao = apoiadaNoChao() && field_70181_x <= 0.01D;
        Entity piloto = piloto();

        if (piloto instanceof EntityLivingBase) {
            EntityLivingBase p = (EntityLivingBase) piloto;
            if (!yawBaseDefinido) definirYawBase(p.field_70177_z);
            double giro = Math.abs(p.field_70177_z - yawAnterior);
            if (giro > 180.0D) giro = 360.0D - giro;
            yawAnterior = p.field_70177_z;
            field_70177_z = p.field_70177_z;
            double yaw = Math.toRadians(p.field_70177_z);
            double pitch = Math.toRadians(p.field_70125_A);
            double frente = p.field_191988_bg;  // moveForward (W/S)
            double lado = p.field_70702_br;     // moveStrafing (A/D)
            boolean querSubir = p.field_70703_bu; // espaco (isJumping)
            boolean querDescer = frente > 0 && pitch > 0.6D;

            // --- HOVER / SUBIDA: motor de bocal pra baixo queimando ---
            // Pousada: nao queima nada e nao afunda. No ar parado =
            // hover queimando pra segurar a gravidade. Espaco = queima
            // mais forte e sobe. Descer = queima pouco.
            if (noChao && !querSubir) {
                field_70181_x = 0.0D;
                double apoio = alturaApoio();
                if (!Double.isNaN(apoio)) {
                    double diff = apoio - field_70163_u;
                    if (Math.abs(diff) > 0.01D) {
                        field_70163_u += Math.max(-0.2D, Math.min(0.2D, diff)); // encosta, nao flutua
                    }
                }
            } else {
                double empuxoVertical;
                if (querDescer && !noChao) {
                    empuxoVertical = queimarMotores(EnumFacing.DOWN, grav * 0.35D);
                } else {
                    double alvo = querSubir ? grav + 0.055D : grav;
                    empuxoVertical = queimarMotores(EnumFacing.DOWN, alvo);
                    if (empuxoVertical < grav * 0.9D && tickNave % 100 == 0) {
                        mensagem((EntityPlayer) p, grav > 0.004D
                            ? "Sem combustivel/empuxo pra segurar a nave: ela vai cair! Abasteca os motores de bocal pra baixo."
                            : "Quase sem gravidade aqui, mas estabilizar ainda gasta gas do RCS (motor ionico).");
                    }
                }
                field_70181_x += empuxoVertical - grav;
                if (!querSubir && !querDescer && empuxoVertical >= grav * 0.9D) {
                    field_70181_x *= 0.80D; // hover segurado: mata a velocidade vertical
                }
            }

            // --- MOVIMENTO HORIZONTAL: motor na direcao ou RCS a gas ---
            double fx = -Math.sin(yaw), fz = Math.cos(yaw);
            double lx = Math.cos(yaw), lz = Math.sin(yaw);
            double querX = fx * frente + lx * lado;
            double querZ = fz * frente + lz * lado;
            if (!noChao && Math.abs(querX) + Math.abs(querZ) > 0.01D) {
                // empuxo dos motores laterais abastecidos (queimando)
                empuxoMotoresLaterais(p.field_70177_z - yawBase, querX, querZ);
                // RCS/ionico: manobra fina a gas, empurra pra onde o piloto quer
                if (queimarRcs(1)) {
                    field_70159_w += querX * 0.012D;
                    field_70179_y += querZ * 0.012D;
                }
            }

            // --- ESTABILIZACAO (RCS): sem comando, freia a deriva gastando gas ---
            double velH = Math.sqrt(field_70159_w * field_70159_w + field_70179_y * field_70179_y);
            boolean semComando = Math.abs(frente) < 0.01D && Math.abs(lado) < 0.01D;
            if (!noChao && semComando && velH > 0.015D) {
                if (queimarRcs(1)) {
                    field_70159_w *= 0.94D; field_70179_y *= 0.94D; // propelente segurando a nave
                    derivaX = 0.0D; derivaZ = 0.0D;
                } else {
                    // sem gas: continua derivando (nao para de graca)
                    if (tickNave % 100 == 0) mensagem((EntityPlayer) p,
                        "Sem gas no motor ionico (RCS): a nave esta derivando sem estabilizar.");
                }
            }
            // giro rapido sem RCS vira deriva lateral
            if (!noChao && giro > 4.0D && !queimarRcs(1)) {
                derivaX += lx * 0.004D; derivaZ += lz * 0.004D;
            }
            field_70159_w += derivaX; field_70179_y += derivaZ;
            derivaX *= 0.98D; derivaZ *= 0.98D;
            if (noChao) { field_70159_w *= 0.6D; field_70179_y *= 0.6D; }
        } else {
            // sem piloto: ninguem segura a nave
            if (noChao) {
                field_70181_x = 0.0D;
                field_70159_w *= 0.6D; field_70179_y *= 0.6D;
            } else {
                field_70181_x -= grav;
            }
            yawAnterior = field_70177_z;
        }

        // arrasto: atmosfera freia; no espaco (y alto) quase nao freia = deriva
        double arrastoH = SaturnRings.ehAneis(field_70170_p) ? 0.997D : (y < 255.0D ? 0.94D : (y < 600.0D ? 0.985D : 0.997D));
        double arrastoV = SaturnRings.ehAneis(field_70170_p) ? 0.995D : (y < 255.0D ? 0.96D : 0.995D);
        field_70159_w *= arrastoH; field_70179_y *= arrastoH; field_70181_x *= arrastoV;
        limitarVelocidade();
        double novoY = field_70163_u + field_70181_x;
        if (novoY < 1.0D) { novoY = 1.0D; field_70181_x = 0.0D; }
        double nx = field_70165_t + field_70159_w;
        double nz = field_70161_v + field_70179_y;
        // colisao simples por eixo: nao atravessa parede/chao
        if (!colide(nx, novoY, nz)) {
            func_70107_b(nx, novoY, nz);
        } else if (!colide(nx, field_70163_u, nz)) {
            func_70107_b(nx, field_70163_u, nz);
            field_70181_x = 0.0D;
        } else if (!colide(field_70165_t, novoY, field_70161_v)) {
            func_70107_b(field_70165_t, novoY, field_70161_v);
            field_70159_w = 0.0D; field_70179_y = 0.0D;
        } else {
            field_70159_w = 0.0D; field_70179_y = 0.0D; field_70181_x = 0.0D;
        }
        // pousou neste tick: nao atravessa o chao no proximo
        if (field_70181_x < 0.0D && apoiadaNoChao()) field_70181_x = 0.0D;
    }

    /** Gravidade por altura: cheia ate y=64, cai ate ~0 em y=1000+. */
    static double gravidade(double y) {
        if (y <= 64.0D) return 0.040D;
        if (y >= 1000.0D) return 0.0015D; // microgravidade: ainda nao e zero
        double t = (y - 64.0D) / (1000.0D - 64.0D);
        return 0.040D * (1.0D - t) + 0.0015D * t;
    }

    private void limitarVelocidade() {
        double max = 1.2D;
        field_70159_w = Math.max(-max, Math.min(max, field_70159_w));
        field_70181_x = Math.max(-0.6D, Math.min(max, field_70181_x)); // queda limitada: nao atravessa o chao
        field_70179_y = Math.max(-max, Math.min(max, field_70179_y));
    }

    /** Tier pelo id EXATO (fission/fusion contem "ion": nada de contains). */
    private int tierDoMotor(String id) {
        if (id.endsWith(":ion_engine")) return CombustivelTier.IONICO;
        if (id.endsWith(":tier7_antimatter_engine")) return 7;
        if (id.endsWith(":tier6_fusion_engine")) return 6;
        if (id.endsWith(":tier5_orion_engine")) return 5;
        if (id.endsWith(":tier4_fission_engine")) return 4;
        if (id.endsWith(":sublight_engine")) return 9;
        if (id.endsWith(":heavy_rocket_engine")) return 3;
        if (id.endsWith(":rocket_booster")) return 2;
        return 1;
    }

    private boolean ehMotor(BlocoNave b) {
        return b.id.startsWith("ucdependencias:")
                && (b.id.endsWith("_engine") || b.id.endsWith(":rocket_booster"));
    }

    /**
     * Queima motores com o bocal na direcao dada ate somar o empuxo alvo
     * (aceleracao/tick). Devolve o empuxo realmente conseguido: sem
     * combustivel, devolve menos e a nave cai/nao sobe.
     */
    private double queimarMotores(EnumFacing bocal, double alvo) {
        double conseguido = 0.0D;
        for (BlocoNave b : blocos) {
            if (conseguido >= alvo) break;
            if (!ehMotor(b)) continue;
            if (EnumFacing.func_82600_a(b.meta) != bocal) continue;
            if (!consumirMotor(b)) continue;
            conseguido += forcaMotor(b.id);
        }
        // teto = alvo: com folga, descer (alvo 0.35*grav) passava da
        // gravidade e a nave subia em vez de descer
        return Math.min(conseguido, alvo);
    }

    /** Motores laterais (bocal horizontal) queimando empurram a nave,
     *  com o empuxo girando junto com o giro do piloto. */
    private void empuxoMotoresLaterais(float giroGraus, double querX, double querZ) {
        double rad = Math.toRadians(giroGraus);
        double cos = Math.cos(rad), sin = Math.sin(rad);
        for (BlocoNave b : blocos) {
            if (!ehMotor(b)) continue;
            EnumFacing bocal = EnumFacing.func_82600_a(b.meta);
            if (bocal == EnumFacing.DOWN || bocal == EnumFacing.UP) continue;
            double f = forcaMotor(b.id);
            double tx = 0.0D, tz = 0.0D;
            switch (bocal) {
                case NORTH: tz = f; break;   // bocal pra tras empurra pra frente (sul)
                case SOUTH: tz = -f; break;
                case WEST: tx = f; break;
                case EAST: tx = -f; break;
                default: break;
            }
            double wx = tx * cos - tz * sin;
            double wz = tx * sin + tz * cos;
            // motor oposto ao comando nao queima (antes os dois lados
            // queimavam e se cancelavam)
            if (wx * querX + wz * querZ <= 0.0D) continue;
            if (!consumirMotor(b)) continue;
            field_70159_w += wx;
            field_70179_y += wz;
        }
    }

    // Flag por tick do RCS (v2.2.5): queimarRcs e chamado ate 3x no
    // mesmo tick (manobra, estabilizacao, giro) e antes gastava gas+
    // energia em cada chamada. Agora a 1a chamada do tick decide e
    // gasta; as outras so leem o resultado guardado.
    private int ultimoTickRcs = -1;
    private boolean rcsOkNesteTick = false;

    /**
     * RCS: queima gas (xenonio/argonio) + um pouco de energia de um motor
     * ionico da estrutura. Sem motor ionico abastecido, sem estabilizacao.
     * v2.2.5: energia (>=50) conferida ANTES de drenar o gas - antes o
     * gas saia e, se faltasse energia, sumia sem estabilizar nada, e
     * ainda retornava true de graca so por ter gas.
     */
    private boolean queimarRcs(int intensidade) {
        if (tickNave == ultimoTickRcs) {
            return rcsOkNesteTick;
        }
        ultimoTickRcs = tickNave;
        rcsOkNesteTick = false;
        // gas dura muito: 1 mB + 50 FE a cada 4 ticks de manobra;
        // nos outros ticks so confere se ha gas e energia pra queimar.
        boolean tickDeGasto = (tickNave % 4 == 0);
        for (BlocoNave b : blocos) {
            if (!b.id.endsWith(":ion_engine") || b.te == null) continue;
            if (tanque(b, 0) < intensidade) continue;
            if (energiaGuardada(b) < 50) continue; // antes de drenar!
            if (tickDeGasto) {
                if (!gastarEnergia(b, 50)) continue;
                if (!drenarTanque(b, 0, intensidade)) continue;
            }
            rcsOkNesteTick = true;
            return true;
        }
        return false;
    }

    private int energiaGuardada(BlocoNave b) {
        try {
            return b.te == null ? 0 : b.te.func_74762_e("energia");
        } catch (Throwable t) {
            return 0;
        }
    }

    /** Consome o combustivel/energia de UM tick deste motor (NBT guardado). */
    private boolean consumirMotor(BlocoNave b) {
        if (b.te == null) return false;
        try {
            switch (tierDoMotor(b.id)) {
                case 1: return drenarTanque(b, 0, 5);
                case 2: return drenarDois(b, 4, 4);
                case 3: return drenarDois(b, 3, 3);
                case 4: return queimarItem(b, 1200);
                case 5: return queimarItem(b, 100);
                case 6: return drenarDois(b, 3, 3);
                case 7: return tanque(b, 0) >= 1 ? drenarTanque(b, 0, 1) : queimarItem(b, 600);
                case CombustivelTier.IONICO:
                    // energia conferida antes de drenar o gas (v2.2.5)
                    if (energiaGuardada(b) < 100 || tanque(b, 0) < 1) return false;
                    if (tickNave % 4 == 0 && !drenarTanque(b, 0, 1)) return false;
                    return gastarEnergia(b, 100);
                case 9: return gastarEnergia(b, 5000);
                default: return false;
            }
        } catch (Throwable t) { return false; }
    }

    private int tanque(BlocoNave b, int i) {
        try {
            String chave = "tanque" + i;
            if (b.te != null && b.te.func_74764_b(chave)) return b.te.func_74775_l(chave).func_74762_e("Amount");
        } catch (Throwable t) {}
        return 0;
    }
    private boolean drenarTanque(BlocoNave b, int i, int mb) {
        if (tanque(b, i) < mb) return false;
        b.te.func_74775_l("tanque" + i).func_74768_a("Amount", tanque(b, i) - mb);
        return true;
    }
    private boolean drenarDois(BlocoNave b, int mb0, int mb1) {
        if (tanque(b, 0) < mb0 || tanque(b, 1) < mb1) return false;
        drenarTanque(b, 0, mb0); drenarTanque(b, 1, mb1);
        return true;
    }
    private boolean gastarEnergia(BlocoNave b, int fe) {
        try {
            int atual = b.te.func_74762_e("energia");
            if (atual < fe) return false;
            b.te.func_74768_a("energia", atual - fe);
            return true;
        } catch (Throwable t) { return false; }
    }
    private boolean queimarItem(BlocoNave b, int ticksPorItem) {
        try {
            int queima = b.te.func_74762_e("queima");
            if (queima > 0) { b.te.func_74768_a("queima", queima - 1); return true; }
            for (int i = 0; i < 4; i++) {
                String chave = "item" + i;
                if (!b.te.func_74764_b(chave)) continue;
                NBTTagCompound item = b.te.func_74775_l(chave);
                int count = item.func_74771_c("Count"); // getByte
                if (count <= 0) continue;
                if (count == 1) b.te.func_82580_o(chave); // removeTag
                else item.func_74774_a("Count", (byte) (count - 1)); // setByte
                b.te.func_74768_a("queima", ticksPorItem);
                return true;
            }
        } catch (Throwable t) {}
        return false;
    }

    /** Empuxo por motor; Tier 1 sozinho ja vence a gravidade (0.04). */
    private double forcaMotor(String id) {
        switch (tierDoMotor(id)) {
            case CombustivelTier.IONICO: return 0.010D;
            case 7: return 0.14D;
            case 6: return 0.11D;
            case 5: return 0.09D;
            case 4: return 0.07D;
            case 9: return 0.05D;
            case 3: return 0.060D;
            case 2: return 0.030D;
            default: return 0.045D;
        }
    }

    /** Desmonta: recoloca os blocos no mundo e some com a entidade. */
    public boolean desmontar(EntityPlayer jogador) {
        int ox = (int) Math.floor(field_70165_t);
        int oy = (int) Math.floor(field_70163_u);
        int oz = (int) Math.floor(field_70161_v);
        // giro da estrutura em passos de 90 graus desde a montagem
        int passos = (int) Math.round((field_70177_z - yawBase) / 90.0D);
        passos = ((passos % 4) + 4) % 4;
        int minDy = 0, maxDy = 0;
        for (BlocoNave b : blocos) {
            minDy = Math.min(minDy, b.dy);
            maxDy = Math.max(maxDy, b.dy);
        }
        if (oy + maxDy > 255 || oy + minDy < 0) {
            if (jogador != null) mensagem(jogador, "Nao da pra desmontar aqui: bloco so existe ate y=255. Desce a nave primeiro (olhar pra baixo + W).");
            return false;
        }
        // procura uma altura livre (a atual e ate 5 acima) pra nao travar
        int oyLivre = -1;
        for (int tentativa = 0; tentativa <= 5 && oyLivre < 0; tentativa++) {
            if (oy + tentativa + maxDy > 255) break;
            boolean livre = true;
            for (BlocoNave b : blocos) {
                int[] r = girar(b.dx, b.dz, passos);
                BlockPos destino = new BlockPos(ox + r[0], oy + tentativa + b.dy, oz + r[1]);
                if (!NaveUtil.ehAr(field_70170_p, destino)) { livre = false; break; }
            }
            if (livre) oyLivre = oy + tentativa;
        }
        if (oyLivre < 0) {
            if (jogador != null) mensagem(jogador, "Nao da pra desmontar aqui: tem bloco no caminho da estrutura.");
            return false;
        }
        List<Entity> ps = func_184188_bt();
        if (ps != null) {
            for (Entity e : new ArrayList<Entity>(ps)) e.func_184210_p(); // dismountRidingEntity
        }
        int recolocados = 0, falhas = 0;
        for (BlocoNave b : blocos) {
            int[] r = girar(b.dx, b.dz, passos);
            BlockPos destino = new BlockPos(ox + r[0], oyLivre + b.dy, oz + r[1]);
            int meta = b.meta;
           if (ehMotor(b) && passos != 0) {
             EnumFacing f = EnumFacing.func_82600_a(meta);
             for (int i = 0; i < passos; i++) {
           if (f != EnumFacing.UP && f != EnumFacing.DOWN) f = f.func_176746_e();
           }
            meta = f.func_176745_a();
           }
           BlocoNave copia = new BlocoNave();
            copia.id = b.id; copia.meta = meta; copia.te = b.te;
            if (NaveUtil.colocar(field_70170_p, destino, copia)) recolocados++;
            else falhas++;
        }
        func_70106_y(); // setDead
        if (jogador != null) {
            mensagem(jogador, falhas == 0
                ? "Nave desmontada: " + recolocados + " blocos de volta no mundo."
                : "Nave desmontada com ERRO: " + recolocados + " blocos recolocados, " + falhas + " FALHARAM (ver log).");
        }
        System.out.println("[UC-DEPENDENCIAS] nave desmontada: " + recolocados + " recolocados, " + falhas + " falhas.");
        return true;
    }

    /** Gira (dx,dz) em passos de 90 graus no sentido do giro do piloto. */
    private static int[] girar(int dx, int dz, int passos) {
        int x = dx, z = dz;
        for (int i = 0; i < passos; i++) {
            int nx = -z, nz = x;
            x = nx; z = nz;
        }
        return new int[] {x, z};
    }

    @Override
    protected void func_70014_b(NBTTagCompound nbt) { // writeEntityToNBT
        NBTTagList lista = new NBTTagList();
        for (BlocoNave b : blocos) {
            NBTTagCompound c = new NBTTagCompound();
            c.func_74778_a("id", b.id);
            c.func_74768_a("meta", b.meta);
            c.func_74768_a("dx", b.dx); c.func_74768_a("dy", b.dy); c.func_74768_a("dz", b.dz);
            if (b.te != null) c.func_74782_a("te", b.te);
            lista.func_74742_a(c);
        }
        nbt.func_74782_a("blocosNave", lista);
        nbt.func_74776_a("yawBase", yawBase);
    }

    @Override
    protected void func_70037_a(NBTTagCompound nbt) { // readEntityFromNBT
        NBTTagList lista = nbt.func_150295_c("blocosNave", 10);
        List<BlocoNave> lidos = new ArrayList<BlocoNave>();
        for (int i = 0; i < lista.func_74745_c(); i++) {
            NBTTagCompound c = lista.func_150305_b(i);
            BlocoNave b = new BlocoNave();
            b.id = c.func_74779_i("id"); b.meta = c.func_74762_e("meta");
            b.dx = c.func_74762_e("dx"); b.dy = c.func_74762_e("dy"); b.dz = c.func_74762_e("dz");
            if (c.func_74764_b("te")) b.te = c.func_74775_l("te");
            lidos.add(b);
        }
        definirBlocos(lidos);
        if (nbt.func_74764_b("yawBase")) definirYawBase(nbt.func_74760_g("yawBase"));
    }

    static void mensagem(EntityPlayer jogador, String texto) {
        try {
            Class<?> tcs = Class.forName("net.minecraft.util.text.TextComponentString");
            Object comp = tcs.getConstructor(String.class).newInstance(texto);
            Class<?> itc = Class.forName("net.minecraft.util.text.ITextComponent");
            Method m = jogador.getClass().getMethod("func_145747_a", itc);
            m.invoke(jogador, comp);
        } catch (Throwable t) {
            System.out.println("[UC-DEPENDENCIAS] " + texto);
        }
    }
}
