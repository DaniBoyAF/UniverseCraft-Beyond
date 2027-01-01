// UniverseCraft: Beyond - bombas termonucleares (Sundial 10 Gt, Leviata 30 Gt e Behemoth 400 Tt)
// CraftTweaker 1.12.2, bancada 3x3. Colocar em Universo_jogo/scripts/bombas_hbm.zs

recipes.addShaped("uc_sundial", <ucdependencias:sundial>, [
    [<ucdependencias:blindagem_suprema>, <hbm:tritium_deuterium_cake>, <ucdependencias:blindagem_suprema>],
    [<hbm:mp_warhead_10_nuclear>, <hbm:warhead_nuclear>, <hbm:mp_warhead_10_nuclear>],
    [<hbm:rod_uranium_fuel>, <hbm:tritium_deuterium_cake>, <hbm:rod_uranium_fuel>]
]);

recipes.addShaped("uc_leviata", <ucdependencias:leviata>, [
    [<ucdependencias:blindagem_suprema>, <hbm:tritium_deuterium_cake>, <ucdependencias:blindagem_suprema>],
    [<hbm:rod_tritium>, <ucdependencias:sundial>, <hbm:rod_tritium>],
    [<hbm:mp_warhead_10_nuclear>, <hbm:tritium_deuterium_cake>, <hbm:mp_warhead_10_nuclear>]
]);

recipes.addShaped("uc_behemoth", <ucdependencias:behemoth>, [
    [<ucdependencias:blindagem_suprema>, <hbm:tritium_deuterium_cake>, <ucdependencias:blindagem_suprema>],
    [<hbm:rod_quad_tritium>, <ucdependencias:leviata>, <hbm:rod_quad_tritium>],
    [<hbm:mp_warhead_10_nuclear>, <hbm:tritium_deuterium_cake>, <hbm:mp_warhead_10_nuclear>]
]);