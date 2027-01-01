package uc.dependencias;

/**
 * Combustivel travado por tier (decisao do Daniel, 30/12/2026):
 * T1 combustivel de foguete (GC), T2 querosene + oxigenio liquido,
 * T3 hidrogenio + oxigenio liquido, T4 vareta de uranio (HBM),
 * T5 cargas nucleares pequenas (HBM), T6 deuterio + tritio (fusao,
 * mais forte que o Orion), T7 antimateria (HBM).
 *
 * O filtro casa pelo NOME DE REGISTRO real do item/fluido (ex.:
 * "hbm:rod_uranium_fuel"), sem inventar ID: no postInit o mod varre
 * o registro, loga quais IDs reais cada tier aceita e quais nao
 * existem. Se um nome esperado nao existir nesta build, o log mostra
 * e o filtro continua valendo pros IDs reais que casam o padrao.
 */
public final class CombustivelTier {

    /** Tier interno do motor ionico (gas, consumo bem menor, empuxo fraco). */
    public static final int IONICO = 8;

    /**
     * Gases reais aceitos pelo ionico, resolvidos no postInit contra o
     * FluidRegistry: xenonio/argonio se existirem nos mods; senao outro
     * gas nobre real; senao hidrogenio/oxigenio do HBM/GC.
     */
    private static java.util.List<String> gasesIonicos = null;

    public static void resolverGasesIonicos(java.util.List<String> fluidosReais) {
        String[][] prioridade = {
            {"xenon", "argon"},
            {"helium", "neon", "krypton", "nitrogen"},
            {"hydrogen", "oxygen", "oxy"}
        };
        gasesIonicos = new java.util.ArrayList<String>();
        for (int i = 0; i < prioridade.length && gasesIonicos.isEmpty(); i++) {
            for (int j = 0; j < fluidosReais.size(); j++) {
                String nome = fluidosReais.get(j).toLowerCase();
                for (int k = 0; k < prioridade[i].length; k++) {
                    if (nome.indexOf(prioridade[i][k]) >= 0 && !gasesIonicos.contains(fluidosReais.get(j))) {
                        gasesIonicos.add(fluidosReais.get(j));
                    }
                }
            }
        }
    }

    public static java.util.List<String> gasesIonicos() {
        return gasesIonicos;
    }

    private CombustivelTier() {
    }

    private static String caminho(String id) {
        if (id == null) {
            return "";
        }
        int i = id.indexOf(':');
        return (i >= 0 ? id.substring(i + 1) : id).toLowerCase();
    }

    private static boolean tem(String s, String trecho) {
        return s.indexOf(trecho) >= 0;
    }

    /** Item aceito como combustivel do tier (nome de registro completo). */
    public static boolean aceitaItem(int tier, String id) {
        String p = caminho(id);
        if (id != null && id.startsWith("ucdependencias:")) {
            return false; // nossos proprios blocos nao sao combustivel
        }
        if (p.length() == 0 || tem(p, "empty") || tem(p, "depleted") || tem(p, "waste")) {
            return false;
        }
        switch (tier) {
            case 4: // QUALQUER combustivel que entra nos reatores do HBM
                    // (pedido do Daniel): varetas ZIRNOX/PWR (rod_*,
                    // pile_rod_*), combustivel e pellets RBMK
                    // (rbmk_fuel_*, rbmk_pellet_*), pellets RTG e de
                    // neptunio/schrabidium. Fora: vazio, gasto, lixo,
                    // refrigerante, chumbo, litio, boro, agua e tritio
                    // (tritio e combustivel do Tier 6).
                if (p.startsWith("rbmk_fuel_") && !tem(p, "crafting")) {
                    return true;
                }
                if (p.startsWith("rbmk_pellet_") || p.startsWith("pellet_rtg_")
                        || p.equals("pellet_neptunium") || p.equals("pellet_schrabidium")) {
                    return true;
                }
                if (p.startsWith("rod_") || p.startsWith("pile_rod_")) {
                    return !tem(p, "coolant") && !tem(p, "lead") && !tem(p, "lithium")
                            && !tem(p, "boron") && !tem(p, "water") && !tem(p, "tritium")
                            && !tem(p, "discord");
                }
                return false;
            case 5: // carga nuclear pequena do HBM: nesta build nuclear_charge
                    // NAO existe como item (conferido no log); os reais sao
                    // hbm:warhead_nuclear e hbm:mp_warhead_10_nuclear
                return ((tem(p, "nuclear") && tem(p, "charge")) || tem(p, "nuke_charge")
                        || (tem(p, "warhead") && tem(p, "nuclear")))
                        && !tem(p, "large") && !tem(p, "warhead_15") && !tem(p, "shark");
            case 6: // fusao queima SO dos tanques (deuterio/tritio separados).
                    // v2.2.5 (auditoria): item solido/celula NAO entra mais
                    // nos espacos de item - antes entrava e ficava preso,
                    // porque consumir() nunca queimava item no T6. Celula
                    // de fluido entra pelo clique com FluidUtil (converte
                    // pro tanque e devolve a celula vazia, ver BlockMotor);
                    // por hopper/cano de item e recusada, sem prender nada.
                return false;
            case 7: // antimateria do HBM (cell_antimatter...)
                return tem(p, "antimatter");
            case IONICO: // idem T6: ionico queima SO gas do tanque (+energia).
                    // Item de gas recusado nos espacos de item (ficava
                    // preso); celula/galao converte pelo clique FluidUtil.
                return false;
            default:
                return false;
        }
    }

    /** Fluido aceito como combustivel do tier (nome do fluido no FluidRegistry). */
    public static boolean aceitaFluido(int tier, String nomeFluido) {
        String p = caminho(nomeFluido);
        if (p.length() == 0) {
            return false;
        }
        switch (tier) {
            case 1:
                return p.equals("fuel") || p.equals("fuelgc");
            case 2:
                return tem(p, "kerosene") || ehOxigenio(p);
            case 3:
                return (tem(p, "hydrogen") && !tem(p, "helium")) || ehOxigenio(p);
            case 6:
                return ehDeuterioTritio(p);
            case 7:
                return tem(p, "antimatter") || p.equals("amat"); // amat = fluido de antimateria do HBM
            case IONICO:
                if (gasesIonicos != null) {
                    return gasesIonicos.contains(nomeFluido);
                }
                return tem(p, "xenon") || tem(p, "argon") || tem(p, "helium");
            default: // T4/T5 sao solidos (item), nao aceitam fluido
                return false;
        }
    }

    private static boolean ehOxigenio(String p) {
        return p.equals("oxygen") || p.equals("oxy") || tem(p, "liquid_oxygen")
                || tem(p, "oxygen_liquid") || tem(p, "liquidoxygen");
    }

    private static boolean ehDeuterioTritio(String p) {
        return tem(p, "deuterium") || tem(p, "tritium")
                || p.equals("deut") || p.equals("trit")
                || tem(p, "_deut") || tem(p, "deut_") || tem(p, "_trit") || tem(p, "trit_");
    }

    /** Qual tanque do T6 recebe o fluido: 0 = deuterio, 1 = tritio, -1 = nenhum. */
    public static int tanqueFusao(String nomeFluido) {
        String p = caminho(nomeFluido);
        if (tem(p, "deuterium") || p.equals("deut") || tem(p, "_deut") || tem(p, "deut_")) {
            return 0;
        }
        if (tem(p, "tritium") || p.equals("trit") || tem(p, "_trit") || tem(p, "trit_")) {
            return 1;
        }
        return -1;
    }
}
