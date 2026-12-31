// UniverseCraft: Beyond - receitas motores Tier 4-7
// CraftTweaker 1.12.2, bancada 3x3. Colocar em Universo_jogo/scripts/
// Todos os IDs abaixo confirmados OK no log 2.2.4 (21 mods, sem crash).
// Progressao: cada tier usa o motor anterior no centro.

// Tier 4 - Fissao: motor pesado + varetas de uranio + placa aco prensa HBM
recipes.addShaped("uc_tier4_fission_engine", <ucdependencias:tier4_fission_engine>, [
    [<hbm:plate_steel>, <galacticraftcore:basic_item:14>, <hbm:plate_steel>],
    [<hbm:rod_uranium_fuel>, <ucdependencias:heavy_rocket_engine>, <hbm:rod_uranium_fuel>],
    [<hbm:plate_steel>, <ucdependencias:blindagem_titanio>, <hbm:plate_steel>]]);

// Tier 5 - Orion: Tier 4 + warheads nucleares HBM + blindagem desh
recipes.addShaped("uc_tier5_orion_engine", <ucdependencias:tier5_orion_engine>, [
    [<ucdependencias:blindagem_desh>, <galacticraftcore:basic_item:14>, <ucdependencias:blindagem_desh>],
    [<hbm:warhead_nuclear>, <ucdependencias:tier4_fission_engine>, <hbm:warhead_nuclear>],
    [<ucdependencias:blindagem_desh>, <hbm:plate_steel>, <ucdependencias:blindagem_desh>]]);

// Tier 6 - Fusao (mais forte que Orion): Tier 5 + bolo deuterio/tritio + vareta tritio
recipes.addShaped("uc_tier6_fusion_engine", <ucdependencias:tier6_fusion_engine>, [
    [<ucdependencias:blindagem_suprema>, <galacticraftcore:basic_item:14>, <ucdependencias:blindagem_suprema>],
    [<hbm:rod_tritium>, <ucdependencias:tier5_orion_engine>, <hbm:rod_tritium>],
    [<ucdependencias:blindagem_suprema>, <hbm:tritium_deuterium_cake>, <ucdependencias:blindagem_suprema>]]);

// Tier 7 - Antimateria: Tier 6 + pellets + barril de antimateria HBM
recipes.addShaped("uc_tier7_antimatter_engine", <ucdependencias:tier7_antimatter_engine>, [
    [<ucdependencias:blindagem_suprema>, <galacticraftcore:basic_item:14>, <ucdependencias:blindagem_suprema>],
    [<hbm:pellet_antimatter>, <ucdependencias:tier6_fusion_engine>, <hbm:pellet_antimatter>],
    [<ucdependencias:blindagem_suprema>, <hbm:barrel_antimatter>, <ucdependencias:blindagem_suprema>]]);
