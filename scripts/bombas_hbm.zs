// UniverseCraft: Beyond - receitas das bombas (HBM + Galacticraft)
// CraftTweaker 1.12.2, bancada 3x3. Colocar em Universo_jogo/scripts/bombas_hbm.zs

recipes.addShaped("uc_bomba_nuclear", <ucdependencias:bomba_nuclear>, [
    [<hbm:plate_steel>, <ucdependencias:blindagem_aco>, <hbm:plate_steel>],
    [<hbm:warhead_nuclear>, <galacticraftcore:basic_item:14>, <hbm:warhead_nuclear>],
    [<hbm:plate_steel>, <ucdependencias:blindagem_aco>, <hbm:plate_steel>]
]);

recipes.addShaped("uc_bomba_antimateria", <ucdependencias:bomba_antimateria>, [
    [<ucdependencias:blindagem_suprema>, <hbm:barrel_antimatter>, <ucdependencias:blindagem_suprema>],
    [<hbm:pellet_antimatter>, <galacticraftcore:basic_item:14>, <hbm:pellet_antimatter>],
    [<ucdependencias:blindagem_suprema>, <hbm:plate_steel>, <ucdependencias:blindagem_suprema>]
]);

recipes.addShaped("uc_leviata", <ucdependencias:leviata>, [
    [<ucdependencias:blindagem_suprema>, <hbm:barrel_antimatter>, <ucdependencias:blindagem_suprema>],
    [<hbm:tritium_deuterium_cake>, <ucdependencias:bomba_antimateria>, <hbm:tritium_deuterium_cake>],
    [<hbm:mp_warhead_10_nuclear>, <hbm:warhead_nuclear>, <hbm:mp_warhead_10_nuclear>]
]);