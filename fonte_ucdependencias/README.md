# ucdependencias — dependência Galacticraft × HBM (1.12.2)

Addon Forge nosso (Java 8). Placa pesada e conferências por reflection;
blocos dos motores compilados contra stubs com nomes SRG (`func_*`,
conferidos no MCP stable-39 e no bytecode do GC 4.0.7) — os stubs não
vão no jar.

## O que muda (v1.1.1)
- **Placa pesada tier 1** (`galacticraftcore:heavy_plating`), no compressor do GC:
  - Antes: `XYZ/XYZ -> 2 placas`, X = aço comprimido GC (`basic_item` meta 9),
    Y = alumínio comprimido (meta 8), Z = bronze comprimido (meta 10).
  - Depois: `HYZ/HYZ -> 2 placas`, H = `hbm:plate_steel` (placa de aço da
    prensa do HBM), Y/Z iguais. Tier 2/3 herdam.
- **Combustível**: já estava feito pelo `hbmgccompanion-0.1.0.jar`
  (refinaria do GC só aceita querosene do HBM). Este addon só confere e loga.
- **Stamps/moldes da prensa do HBM com itens do GC** (receitas novas em
  `assets/ucdependencias/recipes/stamp_*_gc.json`, originais mantidas):
  - `hbm:stamp_obsidian_flat` = 4x lingote de desh GC (`item_basic_mars` meta 2), shaped `DDD / " D "`
    (stamp de desh NÃO existe nesta build do HBM — dump do registro no log
    mostrou stone/iron/steel/obsidian/titanium/schrabidium + balas 9/44/50/357)
  - `hbm:stamp_titanium_flat` = 4x titânio comprimido (`item_basic_asteroids` meta 6), shaped
  - `hbm:stamp_steel_flat` = 4x aço comprimido GC (`basic_item` meta 9), shaped
  - placa/fio/circuito de obsidiana: stamp_obsidian_flat + desh comprimido (mars 5) /
    vara de desh (mars 1) / wafer avançado (basic 14), shapeless
  - placa/fio/circuito de titânio: stamp_titanium_flat + titânio comprimido /
    fragmento de titânio (asteroids 4) / wafer básico (basic 13), shapeless
  - placa/fio/circuito de aço: stamp_steel_flat + aço comprimido /
    alumínio comprimido (basic 8) / wafer básico, shapeless
- **Motores do GC colocáveis em qualquer superfície** (chão/parede/teto,
  bocal pra fora da face clicada, `facing` = normal da face):
  - `ucdependencias:rocket_engine` ⇄ `galacticraftcore:engine` meta 0 (Tier 1)
  - `ucdependencias:rocket_booster` ⇄ `galacticraftcore:engine` meta 1 (Tier 1 Booster)
  - `ucdependencias:heavy_rocket_engine` ⇄ `item_basic_asteroids` meta 1 (Heavy)
  - Conversão shapeless ida e volta (o item original continua servindo na
    bancada do foguete). Modelo 3D em elements JSON (o OBJ do foguete é da
    entidade, não do motor solto; não é viável como bloco JSON 1.12.2 sem
    loader próprio), textura recortada dos sprites originais do jar do GC
    (`engine.tier1engine.png`, `engine.tier1booster.png`, `engine_t2.png`).
- **Altura 1000**: bloco continua até y=255 (limite da 1.12.2). Cubic
  Chunks NÃO foi instalado: a página oficial diz compatibilidade só
  parcial com Galacticraft, blocos invisíveis acima de certa altura e
  risco de quebrar/corromper com outros mods. Entidade não tem o limite
  de 256 (o foguete do GC sobe até y=1200). Comando `/ucaltura [0-1000]`
  teleporta o próprio jogador pra testar ficar/voar até 1000.

## Segurança / log
Prefixo `[UC-DEPENDENCIAS]`: conferência de IDs (stamps, motores, placa),
dump de todos os itens com "stamp" do registro, receitas
`ucdependencias:*` registradas e contagem do compressor antes/depois.
Se item essencial faltar, a receita original da placa NÃO é removida.

## Arquivos
- Fonte: `src/uc/dependencias/DependenciasMod.java`, `BlockMotor.java`
- Assets: `assets/ucdependencias/` (blockstates, models, textures, lang, recipes)
- Jar: `ucdependencias-1.12.2-1.1.1.jar` (no PC como `.zip`, mesmo conteúdo)
- Compilar: JDK 8, `javac` com os stubs em `stubs/` no classpath, empacotar
  classes + `mcmod.info` + `assets/`.

## v1.2.0 — radiação espacial (dados reais)
Dose mSv/dia: Terra 0,007; ISS/órbita 0,68; Van Allen (y300-800) 4,0
(taxa jogável; passagem real Artemis I somou 1,8-3,9 mSv); Lua 1,37
(Chang'e-4), órbita lunar 1,55; Marte 0,65 (Curiosity RAD); espaço
profundo 1,8; Mercúrio 2,2 (estimativa); Vênus superfície ~0 (atmosfera
densa). SPE raro x30 por ~2 min com aviso. Escala declarada: 1 mSv =
10 RAD do HBM, dose de 20 dias reais por dia MC (Lua ~0,23 RAD/s).
Dose pelo ContaminationUtil do HBM (hazmat protege); chumbo/concreto
ao redor e teto acima reduzem até 90%. Testado abrindo: 21 mods,
ucdependencias@1.2.0, mundo entrou sem crash (30/12/2026).

## v1.3.0 — motores GalaxySpace + bloco de canos (30/12/2026)
- `ucdependencias:ion_engine` (Motor Ionico) ⇄ `galaxyspace:rocket_modules`
  meta 4; `ucdependencias:sublight_engine` (Motor Sub-Luz) ⇄ meta 6.
  BlockMotor 3D igual aos motores GC, textura recortada dos sprites
  originais do jar GalaxySpace 2.2.0
  (`assets/galaxyspace/textures/items/rocket_modules/ion_engine.png`,
  `sublight_engine.png`), conversão shapeless ida e volta.
- Receita ORIGINAL de fabricação ion/sublight: NÃO existe no jar 2.2.0.
  Bytecode: `CraftingRecipesOverworld.addItemRecipes` só registra
  ROCKET_MODULES meta 0/1/2 (landers) e 8/9/10 (licenças, via
  blank_schematic); nenhuma outra classe de receita referencia
  ROCKET_MODULES. Ion (4) e sublight (6) são loot de dungeon tier 5
  (`SolarSystemBodies`: `addDungeonLoot(5, rocket_modules meta 4/6)`).
- `ucdependencias:bloco_canos` (Bloco de Canos): shaped AAA/PPP/AAA,
  A = `ucdependencias:blindagem_aco`, P = `galacticraftcore:fluid_pipe`
  (ID conferido no GCBlocks do GC 4.0.7 — `oxygen_pipe` NÃO existe).
  Modelo 3D: placas de blindagem cima/baixo + 3 canos no meio,
  textura original `enclosed_fluid_pipe.png` do GC.

## v1.4.0 — motores em qualquer posicao + bloco de canos funcional (30/12/2026)
- Motores: clique direito com mao vazia gira pelas 6 direcoes
  (cima/norte/leste/sul/oeste/baixo; shift = contrario). Colocar
  agachado: bocal aponta pra onde o jogador olha. Colocar normal:
  bocal pra fora da face clicada, como antes.
- Bloco de Canos: modelo refeito sem placas laterais escondendo os
  canos, UV explicito, textura original pipe_oxygen_silver do GC;
  canos visiveis de todos os lados.
- Bloco de Canos conduz combustivel/gas: TileEntityCanos, tanque
  4000 mB, capability IFluidHandler padrao do Forge nos 6 lados,
  iguala nivel com vizinhos ate 100 mB/tick/lado.

## v1.5.0 — motores Tier 4-7 + ionico a gas (30/12/2026)
Combustivel travado pelo Daniel: T1 combustivel de foguete, T2
querosene + oxigenio liquido, T3 hidrogenio + oxigenio liquido
(sem bloco T3 proprio ainda; o pesado existente e o T2), T4 fissao,
T5 Orion, T6 fusao (mais forte que o Orion), T7 antimateria.
- Novos blocos 3D colocaveis na aba UniverseCraft (textura recolorida
  das existentes: T4/T5 do motor pesado verde/laranja, T6 do ionico
  ciano, T7 do sub-luz roxo), nome pt_BR/en_US e tooltip de combustivel:
  `tier4_fission_engine`, `tier5_orion_engine`, `tier6_fusion_engine`,
  `tier7_antimatter_engine`.
- TileEntityMotor: tanque 8000 mB (T6: deuterio e tritio separados) +
  4 espacos de item, capability de fluido/item do Forge; entrada pelo
  bloco de canos ou clique direito com o combustivel na mao. Filtro
  pelo nome de registro real (CombustivelTier): T4 so vareta de uranio,
  T5 so carga nuclear, T6 so deuterio/tritio, T7 so antimateria.
  Nao drena de volta pros canos.
- Tooltip de combustivel tambem nos existentes T1/booster/T2/ionico/
  sub-luz. Ionico virou motor a gas com entrada propria: xenonio/
  argonio se existirem nos mods, senao gas real do HBM/GC (resolvido
  no postInit contra o FluidRegistry e logado); consumo bem menor/
  dura muito mais, empuxo fraco (tooltip).
- Orion abastecido (carga nuclear dentro) solta muita radiacao ao
  redor (raio 10, ~10 RAD/s encostado pelo sistema do HBM, caindo com
  distancia/cargas); blindagem de chumbo ao redor do motor (casca
  3x3x3, ate -95%) e ao redor do jogador reduz a dose. Aviso no chat.
- Log `[UC-DEPENDENCIAS]` despeja candidatos e os IDs reais de item/
  fluido que cada tier aceita nesta build (prova, sem ID inventado).

## v1.6.0 — ordem da aba, colocacao em qualquer posicao, fissao ampla (30/12/2026)
- Aba UniverseCraft ordenada: Tier1, booster, pesado, ionico, sub-luz,
  Tier4 fissao, Tier5 Orion, Tier6 fusao, Tier7 antimateria,
  blindagens, bloco de canos (registro nessa ordem + ordenacao
  explicita na aba).
- Motores colocam em qualquer posicao de verdade: bocal sempre pra
  fora da face clicada (chao/parede/teto; saiu o desvio de colocar
  agachado apontando pro olhar, que enfiava o bocal na parede),
  caixa de colisao virou nucleo central 0.5 (a caixa quase cheia
  fazia o mayPlace recusar encostado no jogador), clique direito de
  mao vazia ou com item que nao e bloco gira pelas 6 direcoes
  (shift inverte).
- Tier 4 aceita QUALQUER combustivel de reator do HBM: varetas
  rod_*/pile_rod_* (ZIRNOX/PWR), rbmk_fuel_*/rbmk_pellet_* (RBMK),
  pellet_rtg_*, pellet_neptunium/schrabidium — 225 itens reais no
  registro desta build. Fora: vazio/gasto/lixo, refrigerante, chumbo,
  litio, boro, agua, tritio (Tier 6). Billet/lingote de combustivel
  nao entra (nao vai direto pro reator).
- Correcoes da 1.5.1 (log da 1.5.0): nuclear_charge NAO existe como
  item; Orion aceita hbm:warhead_nuclear e hbm:mp_warhead_10_nuclear.
  Fusao aceita tambem rod_tritium/tritium_deuterium_cake; antimateria
  aceita o fluido amat; ionico aceita argon/liquidargon/xenon reais.

## v1.7.0/1.7.1 — giro por face, nomes, canos novos, ionico texturizado (30/12/2026)
- Motor: clique direito numa face aponta o bocal pra fora daquela face
  (modelo gira junto); repetir na mesma face gira pelas 6 direcoes;
  agachado gira mesmo segurando bloco. Antes so mao vazia girava.
- Nomes: fluid.exoplanets.pressurizedfluid.name criado (en/pt) em
  assets/exoplanets/lang - nao existia nem no en_us do Interstellar.
- Canos novos (aba ordenada apos bloco de canos): cano_titanio
  (TTT/PPP/TTT blindagem titanio + fluid_pipe, 16000 mB, 400/tick),
  cano_desh_protegido (DDD/PPP/DDD blindagem desh, 16000, 800/tick,
  resistencia 600), cano_energia (DDD/CWC/DDD, C=cano desh,
  W=wafer avancado GC meta14; 200k FE, 10k/tick).
- Cano de energia compativel: Forge Energy, Galacticraft
  IEnergyHandlerGC (conferido no jar/log) e HBM por reflection
  (getPower/usePower/setPower/campo power de reator/gerador/turbina -
  energymk2 NAO existe nesta build, log 30/12). Puxa dos quadrados
  laterais do reator e empurra pro motor de fissao/Tier4-7/ionico
  (TileEntityMotor recebe FE, 500k). Conversao 1 HE = 1 gJ = 1 FE.
- Motor ionico com as 4 imagens do Daniel (16x16 nearest): grade
  ciano no bocal, bobina de cobre, dissipador, casco de titanio atras.
- Teste: 1.7.0 instalado, jogo abriu (21 mods), mundo entrou sem
  crash, log confirma canos/itens/receitas (35). 1.7.1 (campo power
  HBM) compilado, trocar quando fechar o jogo.

## v1.8.0 — blindagem anti-radiacao so do HBM (30/12/2026)
Decisao do Daniel: removida nossa blindagem_chumbo (bloco, item,
receita, modelo, textura, lang, aba). Restam 8 blindagens estruturais.
Padrao unico: radiacao espacial e do Orion so reconhecem bloco do
HBM (hbm:) como escudo - chumbo peso 3, concreto/tijolo de
concreto/ducrete/CMB peso 2, vidro/pedra reforcada peso 1; teto
acima continua reduzindo dose espacial. Inclui a 1.7.1 (campo power
HBM). Compilado; jogo aberto com 1.7.0, 1.8.0 em desativados pra
trocar ao fechar (1.7.0 -> desativados, 1.8.0 -> mods). Mundo com
blindagem_chumbo colocado/no inventario: Forge avisa missing entries
ao abrir - confirmar remocao.

## v1.8.1 — texturas dos canos (30/12/2026)
4 imagens do Daniel 16x16 nearest: pipe_steel (corpo/placas),
pipe_copper_flange (bocais east/west dos 3 canos), pipe_flow_glass
(visor up), pipe_hazard (postes de canto/alerta). Aplicado no
Bloco de Canos e nos canos titanio/desh/energia (mesmo modelo).
Bloco de Canos conduz qualquer fluido Forge (fuel, querosene,
oxigenio, hidrogenio, deuterio, tritio, argonio/xenonio, amat),
um tipo por linha; cada motor so aceita o seu (CombustivelTier).
Empacotado sobre a 1.8.0 (sem JDK local; versao trocada no
mcmod.info e na constante da classe). Instalado em mods com o
jogo fechado (1.7.0 -> desativados); nao testado abrindo.

## v1.8.2 — combustivel desce (30/12/2026)
Foto do Daniel: combustivel nao passava pra baixo. Causa: conducao
so igualava nivel percentual, entao coluna vertical parava no meio.
Agora Bloco de Canos/cano titanio/desh: gravidade - empurra sempre
pra baixo e puxa sempre de cima (taxa cheia), lados igualam nivel;
handler do vizinho com fallback sem face (null) pra maquina que nao
expoe capability em cima/baixo. Cano de energia: empurra pra baixo
sem igualar e puxa do cano de cima; fallback null tambem.
Compilado JDK8 local (Temurin 8 em /tmp), zip 182860 bytes.
Jogo aberto com 1.8.1: 1.8.2 em desativados, trocar ao fechar
(1.8.1 -> desativados, 1.8.2 -> mods). Nao testado abrindo ainda.

## v1.9.0/1.9.1 — conectores de ponta fio GC + combustivel vidro (30/12/2026)
Foto do Daniel: cabo e fio de aluminio do Galacticraft (fechado/switch,
nao HBM). Dois blocos de ponta, um em cada extremidade:
- conector_energia: um encostado no reator pegando (HBM HE/GC gJ/FE),
  outro encostado no motor entregando, fio de aluminio GC no meio.
  TileEntityCanoEnergia.ConectorEnergia 500k FE, 50k/tick; cano de
  energia e conector implementam IEnergyHandlerGC de verdade (rede do
  fio GC enxerga). Textura original enclosed_aluminum_wire/switch do
  jar GC 16x16 nearest. Receita rende 2: FFF/ECE/FFF (F=fio aluminio
  GC data0, E=cano_energia, C=blindagem_aco).
- conector_combustivel: VIDRO transparente (Material.GLASS, CUTOUT),
  um na fonte pegando, outro no motor entregando, bloco de canos no
  meio. 16000 mB, 800/tick, puxa da fonte e empurra pro motor na taxa
  cheia. Receita rende 2: VVV/VCV/VVV (V=vidro, C=bloco_canos).
Teste 1.9.0 no PC: jogo abriu 21 mods, conectores registrados, itens
OK, conector_combustivel receita OK; receita conector_energia falhou
(Missing data aluminum_wire) - corrigida na 1.9.1 (data:0), em
desativados pra trocar ao fechar (1.9.0 mods -> desativados, 1.9.1 ->
mods; conferir log 36 receitas sem Parsing error). Inclui 1.8.2
(combustivel desce). Nao exercitado na mao reator->fio->motor ainda.

## v1.9.2 — correção: sem bloco conector novo (30/12/2026)
Daniel corrigiu: o fio de alumínio GC já está no jogo, não criar outro.
Removidos conector_energia e conector_combustivel (bloco/item/receita/
modelo/textura/lang/aba/TE). TileEntityMotor agora implementa
IEnergyHandlerGC direto: fio de alumínio GC encosta no motor e entrega
energia (1 gJ = 1 FE, 500.000). Reator/gerador HBM encostado no motor
alimenta direto (leitura HE por reflection); com fio no meio, quem pega
do reator é o cano de energia já existente. Combustível: cano de fluido
GC existente (galacticraftcore:fluid_pipe, de vidro, capability
IFluidHandler conferida no jar) liga direto no tanque do motor, filtro
do tier mantido. Aviso: mundo com conector colocado/no inventário dá
missing entries no Forge — confirmar remoção.

## v2.0.0 — motores funcionando + DaVinci (30/12/2026)
Todos motores com TileEntity (T1/T2/T3/sub-luz ganharam). Ligar com redstone/alavanca encostada + combustivel/energia do tier: consome, particulas/som, empurra entidades e move estrutura conectada ate 256 blocos ao contrario do bocal. T2/T3 dois tanques. DaVinci's Vessels 6.355 + MovingWorld 6.353 copiados da pasta teste pro pacote; teste abriu 24 mods, log MOTORES FUNCIONANDO, sem crash ate menu. Helm do DaVinci transforma estrutura em entidade pilotavel; motores dao empuxo como bloco antes/depois.

## v2.1.0 — Manche da Nave proprio, sem DaVinci (30/12/2026)
- DaVinci's Vessels e MovingWorld REMOVIDOS de `mods` (foram pra
  `desativados` no PC). So a logica foi aproveitada, nenhum codigo deles.
- `ucdependencias:manche_nave` (Manche da Nave, aba UniverseCraft,
  receita blindagem de aco + wafer basico GC + graveto): monte a nave
  bloco a bloco encostada no manche e clique nele; a estrutura conectada
  (max 512 blocos, sem bedrock/fluido) vira a entidade pilotavel
  `ucdependencias:nave`, com estado/meta e TileEntity guardados
  (combustivel/energia dos motores preservados).
- Pilotar: clique na nave monta; WASD + olhar, espaco sobe, olhar pra
  baixo + W desce; motores abastecidos dao empuxo contrario ao bocal
  (forca por tier). Shift sai; shift+clique na nave desmonta e recoloca
  todos os blocos + TileEntities no mundo.
- Render proprio: cubos com sprite do bloco no atlas, sincronizado por
  DataManager. Compilado JDK8 e instalado no PC (2.1.0 em mods, 2.0.0 em
  desativados); abertura/log ainda nao testados nesta leva (PC em uso).

## v2.2.0 — parar no espaco gasta combustivel: hover + RCS (30/12/2026)
Pedido do Daniel: subir da Terra rumo a Venus e poder parar no meio
do espaco antes do mapa celeste do GC, mas parar NAO e de graca.
- Gravidade da nave por altura: cheia (0.04/tick) ate y=64, diminuindo
  ate microgravidade (0.0015) em y=1000+; arrasto do ar some com a
  altura, entao no espaco a nave deriva em vez de frear sozinha.
- Hover: com piloto a bordo e sem comando de subir/descer, os motores
  de bocal pra baixo QUEIMAM o combustivel guardado (NBT) pra segurar
  a gravidade. Espaco queima mais e sobe; olhar pra baixo + W queima
  pouco e desce devagar. Empuxo insuficiente/sem combustivel = cai,
  com aviso no chat. Sem piloto ninguem segura: cai/deriva.
- RCS: estabilizar deriva (soltar WASD) e giro rapido queima gas
  (xenonio/argonio, 1 mB a cada 4 ticks) + energia do motor ionico,
  igual propelente de manobra real. Sem gas, continua derivando.
- Motores laterais queimam de verdade ao manobrar (antes so conferiam
  se estavam abastecidos, sem consumir). Consumo por tier igual ao
  TileEntityMotor, metade na nave (T1 5 mB/tick de hover).
Compilado JDK8 (Temurin 8 em /tmp) e instalado no PC: 2.2.0 em mods,
2.1.0 em desativados, sem duplicado. Abertura/log NAO testados nesta
leva: aprovacao do computer.control expirou sem resposta no PC.
Conferir ao abrir pelo ABRIR_JOGO.bat: log ucdependencias@2.2.0 e
"v2.2.0 MANCHE DA NAVE + HOVER/RCS", sem crash.

## v2.2.1/v2.2.2 — manche/nave corrigidos de verdade (30/12/2026)
Teste da 2.2.0 no PC (log 18:09-18:28): clicar no manche dava
NoSuchMethodError EntityDataManager (metodo de marcar dirty que nao
existe no runtime 1.12.2) e, com o manche encostado no chao,
"estrutura grande demais" (BFS comia o terreno). A 2.2.1 tirou so
essa linha e nunca foi aberta. Auditoria completa da 2.2.2 contra o
MCP stable-39 + bytecode do Galacticraft 4.0.7 achou mais:
- passageiros sao o METODO getPassengers(), nao campo (crash no
  1o tick da nave);
- W/S e moveForward field_191988_bg (o campo usado era
  moveVertical: W nunca moveria);
- tier por id exato: tier4_fission/tier6_fusion contem "ion" e
  eram tratados como motor ionico;
- render com SRG inventado (Tessellator/tex/draw, formato de
  vertice, getBlockModelShapes): crash no 1o frame;
- terreno natural (grama/terra/pedra/areia...) nao entra nem serve
  de ponte na captura da estrutura;
- chao de verdade: pousada nao queima hover nem afunda pelo
  terreno; queda limitada;
- forca do Tier 1 (0.045) acima da gravidade (0.04): 1 motor
  segura hover; demais tiers reescalados;
- clique so com mao vazia e mao principal (segurando bloco ou
  agachado constroi encostado; sem mensagem repetida);
- empuxo lateral gira com a nave; desmontar gira a estrutura de
  90 em 90 graus (meta dos motores junto), procura altura livre e
  recusa acima de y=255 (bloco nao some);
- stubs corrigidos (sem SRG inventado) pra o compilador pegar.
Compilado JDK8 (Temurin 8u514), instalado no PC sem duplicado
(2.2.2 em mods, 2.2.1 em desativados). Teste 30/12 18:40-18:44 e
18:46+: jogo abriu, 21 mods, ucdependencias@2.2.2 no log, mundo
criativo entrou sem crash; estrutura de teste montada por comando
(manche + blindagem + motor T1 abastecido bocal pra baixo).
Evidencias em evidencias-2.2.2/. Clique do manche/pilotar/
desmontar: ver relatorio da leva (aprovacao de controle no PC
expirou no meio do teste).

## v2.2.3 / v2.2.4 (30/12/2026, noite) - verificador + teste no jogo
Correcoes do verificador na 2.2.3: winding CCW + disableCull/
disableLighting no render; descer nao vira subir (teto do empuxo =
alvo); rocket_booster entra em ehMotor (antes nunca queimava);
pouso com snap na altura de apoio (nao flutua); yaw visual relativo
ao yawBase sincronizado (DataParameter Float) e fisica/colisao/
apoio com offset girado; AABB real da estrutura (cliente
redimensiona ao receber os blocos, nao fica 3x3); colisao simples
por eixo contra blocos do mundo; aviso no chat quando a camada de
baixo vem grande (base conectada entrou junto); desmontagem conta
recolocados/falhas e avisa no chat/log (sem sucesso silencioso);
motor lateral oposto ao comando nao queima (nao cancela o outro).
Teste no PC com a 2.2.3: estrutura montada (manche -98,90,450 +
blindagem + motor T1 fuel 8000 bocal pra baixo + ionico xenon
4000/energia 400000 + booster lateral fuel 8000), clique de mao
vazia no manche CHEGOU no codigo, mas deu StackOverflowError em
EntityNave.aplicarTamanho (bug de edicao: metodo chamando ele
mesmo) - nave nao spawnou e nenhum bloco sumiu. Corrigido na
2.2.4, compilado JDK8, instalado sem duplicado (2.2.4 em mods;
2.2.2/2.2.3 em desativados), jogo abriu ate o menu com v2.2.4 no
log. Voo (montar/pilotar WASD+espaco/hover/RCS/pousar/desmontar
shift+clique) NAO testado: Daniel negou o controle do PC no meio
(19:52). Evidencias em evidencias-2.2.4/ (log do stackoverflow,
log 2.2.4 no menu, screenshot da estrutura com mira no manche).
Nota: pra testar, Use Item foi remapeado pra tecla R nos Controls
(clique sintetico nao chegava); restaurar com Reset do Use Item
nos Controls ou options-restaurado.txt com o jogo fechado.

## v2.3.0 — aneis de Saturno navegaveis (31/12/2026)
Pedido do Daniel: navegar pelos aneis de Saturno.
- Dimensao propria -2207 registrada via GalacticraftRegistry +
  corpo celeste `saturn_rings` filho de Saturno (GalaxySpace) no
  mapa celeste, Tier 5, icone original saturn_rings.png do
  GalaxySpace. Foguete Tier 5 seleciona igual lua de Saturno;
  teleporte pousa na plataforma de gelo da origem (y=66).
- Comando /ucaneis vai/volta (guarda ponto de retorno no NBT).
- Gerador: plano de aneis y~64, faixas de gelo/rocha com divisao
  vazia tipo Cassini a cada 512 blocos, aglomerados 1-4 de
  espessura, pedregulho solto raro, plataforma 9x9 na origem.
- Blocos anel_gelo_saturno (escorregadio) e anel_rocha_saturno,
  textura ORIGINAL do GalaxySpace (surface_ice e titan_stone),
  aba UniverseCraft. Captura do manche nao come o anel (terreno):
  pousar e desmontar sobre o gelo funciona.
- Sem atmosfera, frio -6, gravidade provider 0.08, nave
  0.006/tick + arrasto de espaco (deriva, RCS estabiliza),
  radiacao 1.6 mSv/dia declarada (SpaceRadiation).
- v2.3.1 (verificacao): biome adaptativo (sem NPE ao entrar),
  WorldUtil.registerPlanet no serverStarting (DimensionManager +
  destino do foguete), corpo sempre criado, fallback planet.saturn,
  /ucaneis com ITeleporter proprio (sem portal do Nether), orbita
  do icone 35, biome array do chunk preenchido, sem meteoro.
- v2.3.2: /ucaneis quebrado na 2.3.0/2.3.1 (NoSuchMethodException
  changeDimension, foto do Daniel 31/12): chamava func_184185_a
  (playSound) e "changeDimension" (nome MCP). Nome SRG real e
  func_184204_a(int, ITeleporter); agora busca robusta por assinatura
  (int, ITeleporter) na hierarquia + log do metodo usado.
- v2.3.3: crash 31/12 16:47 foguete Tier 6 a y=1200 (Daniel: ~1400m,
  fechou): ao abrir o mapa celeste o GC inicializa todas as dimensoes
  possiveis; a da lua ROXS (-1100, StarMaker) deu NPE em
  WorldProviderBody.genSettings:282 (getDimData() null, fallback
  "Init WE for: moon" no log). Reparo no addon: postInit e
  serverStarting conferem MakerUtils.bodies (log das chaves); DimData
  da ROXS estava em bodies[-1100], entao alias 0/-28 garantidos (so o
  provider do StarMaker le esse mapa); se faltar, recria com valores do
  celestialpack (stone/biomas/mapSize etc.) e reinsere. Compilado
  JDK8, instalado sem duplicado (2.3.3 em mods, 2.3.2 em desativados),
  jogo reabriu e mundo carregou sem crash (log 16:53-16:54, bodies
  postInit=[-1100], serverStarting=[0,-1100,-28]). Repetir o lancamento
  Tier 6 ate o mapa: ainda NAO provado jogando. Textura preta da Terra
  vista de cima na foto: chunks fora do render a y~1200, nao e o crash.

## v2.3.4 — destino errado / textura estranha corrigidos (31/12/2026)
Daniel: planeta fora do sistema ok, volta pra Lua (radiacao), volta
pro mesmo planeta e texturas bugam (foto ceu/plataforma), aperta
asteroide e vai Marte sem clicar. Log 17:05-17:13: transfer servidor
certo (-1100 ROXS, -28 Lua, -30 Asteroides), provider cliente do
corpo ANTERIOR na lista (barnarda_c1, roxs_42bb_i + textura
starsources sol/sun faltando, mars/BiomeProviderMars).
Causa nossa: SaturnRings registrava o DimensionType dos aneis no
preInit via GalacticraftRegistry.registerDimension e o
registerPlanet manual no serverStarting. O GC casa
dimensao->DimensionType no cliente por POSICAO
(decodePlanetsListClient/registerPlanetClient, offset 2*satelites)
entre dimensionTypeIDs e registeredPlanets; -2207 cedo numa lista e
no fim da outra deslocava todos os corpos seguintes em 1 (aneis
nasciam com provider da Lua: moon.moon no log).
Correcao: corpo saturn_rings autoRegister=true (igual lua do
StarMaker), sem registerDimension/registerPlanet manuais; GC
registra tipo no postInit e dimensao no serverStarting na mesma
posicao. Provider resolve tipo preguiçosamente
(WorldUtil.getDimensionTypeById). Alias StarMaker bodies[0/-28]
removido (mascarava provider trocado na Lua, ceu da ROXS); reparo
bodies[-1100] mantido. Textura assets/starsources/.../sol/sun.png
incluida (sun.png original do GC) pro ceu da ROXS nao dar checker.
Compilado --release 8 (major 52), zip 253274 bytes, instalado no PC
sem duplicado (2.3.4 em mods, 2.3.3 em desativados), jogo fechado
na troca. Abertura/log e viagem Lua->fora->Lua->mesmo->Asteroides:
conferir ao abrir (Registered Dimension -2207 na sequencia das luas,
Init WE roxs em -1100, sem Init WE mars em -30).
Nota: Mercurio -1005 carregando/descarregando a cada ~2s no log
(91x) nao foi a causa; investigar se continuar (launch controller?).
