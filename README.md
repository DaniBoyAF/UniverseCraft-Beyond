# UniverseCraft: Beyond — 1.12.2 (só Galacticraft + HBM originais)

Decisão do Daniel (30/12/2026): esquece titânio e tudo nosso. Nada de item novo,
nada de código nosso por cima. É só juntar os mods originais na Minecraft 1.12.2,
convivendo sem crash/conflito.

Pasta no PC: `C:\Users\danie\OneDrive\Área de Trabalho\web site\Universo_jogo_1.12.2`
(ao lado da `Universo_jogo` 1.21.1, que NÃO foi apagada nem mexida).

Esta pasta é a pasta do jogo (gameDir): `mods\`, `config\`, e o jogo cria
`saves\`, `logs\`, `options.txt` etc. aqui dentro ao abrir.

## O que tem em mods\ (4 jars, copiados da instância `teste` dele)

| Jar | O que é | Tamanho |
|---|---|---|
| `hbm-1.8.4a-G.jar` | HBM's Nuclear Tech Mod 1.8.4a-G | 75.657.429 bytes |
| `Galacticraft-1.12.2-4.0.7.jar` | Galacticraft 4.0.7 UNIFICADO (Core + Planets + MicdoodleCore dentro do mesmo jar; modids `galacticraftcore`, `galacticraftplanets`, `micdoodlecore`) | 15.675.570 |
| `!mixinbooter-10.7.jar` | MixinBooter 10.7 — exigido pelo hbmgccompanion (`required-after:mixinbooter@[10.2,)`) | 2.383.999 |
| `hbmgccompanion-0.1.0.jar` | HBM Galacticraft Companion 0.1.0 (compatibilidade HBM+GC; só exige o MixinBooter e carrega depois de HBM/Galacticraft, então fica) | 21.620 |

Dependências conferidas no `mcmod.info`/anotações dos jars:
- Galacticraft 4.0.7 foi compilado no Forge 14.23.5.2860 e exige
  `forge@[14.23.5.2847,)`.

## GalaxySpace e Galacticraft Compatibility: FORA (pasta `desativados\`)

Correção de 30/12/2026: o `GalaxySpace-1.12.2-2.2.0.jar` exige
`asmodeuscore@[1.0.4,)` (além de `galacticraftcore@[4.0.2.282,)`,
`galacticraftplanets` e `forge@[14.23.5.2847,)`), e o AsmodeusCore NÃO está
embutido no jar do GalaxySpace nem existe na pasta de mods do Daniel — sem
ele o jogo não abre (dependência faltando). Por isso o GalaxySpace saiu de
`mods\` e foi movido pra `desativados\` nesta pasta (não foi apagado, e o
original na instância `teste` não foi mexido).

O `galacticraftcompatibility-1.0.9.jar` saiu junto, também pra
`desativados\`: a anotação dele declara
`required-after:galacticraftcore;required-after:galacticraftplanets;required-before:extraplanets;required-before:galaxyspace;before:moreplanets;before:exoplanets;before:sol`
— ou seja, ele é compatibilidade de addons do Galacticraft (ExtraPlanets/
GalaxySpace), que não estão mais aqui. Sem esses addons ele não tem função
e ainda declara `required-before` pros dois ausentes.

O GalaxySpace (e o Galacticraft Compatibility junto) pode voltar pra
`mods\` se o Daniel mandar baixar o jar original do AsmodeusCore
(versão 1.0.4 ou maior, pra 1.12.2) — aí é só mover os dois de volta de
`desativados\` pra `mods\` e botar o AsmodeusCore junto.

## O que foi DEIXADO DE FORA de propósito (duplicado = crash)

Na instância `teste` estavam juntos, além do unificado 4.0.7:
`GalacticraftCore-1.12.2-4.0.2.280.jar`, `Galacticraft-Planets-1.12.2-4.0.2.272.jar`
e `MicdoodleCore-1.12.2-4.0.2.280.jar`. Isso duplica o coremod
(MicdoodlePlugin injeta duas vezes). O `logs\latest.log` da instância `teste`
mostra exatamente esse crash: "Galacticraft did not complete injection of
bytecode" + `ClassFormatError: Duplicate method name&signature in class file
net/minecraft/entity/monster/EntityGolem` → "Unable to launch".
Por isso aqui entra SÓ o jar unificado 4.0.7, sem os três separados.

Também ficaram fora os outros ~40 mods da `teste` (OptiFine, Flan's, Biomes
O' Plenty, DaVinci's Vessels, gce/Galacticraft Extras etc.): o pedido foi só
Galacticraft + HBM (+ o companheiro de compatibilidade HBM+GC e o
MixinBooter que ele exige). GalaxySpace ficou fora por faltar o
AsmodeusCore, ver seção acima.

## Config

`config\Galacticraft\` e `config\hbm\` foram copiados da instância `teste`
(core.conf, power-GC3.conf, chunkloading.conf, MicdoodleCore.cfg, hbm.cfg,
assemblerConfig.cfg, solinium.cfg), pra manter os ajustes que ele já tinha.

## Como abrir

Ver `COMO_TESTAR.md`. Resumo: renomear `ABRIR_JOGO.bat.txt` pra `ABRIR_JOGO.bat` e dar duplo clique (o Muso não pode gravar .bat direto no PC).
Ele usa o Java 8 do PC, o Forge 1.12.2-14.23.5.2859 e as libraries/assets que
já estão no `.minecraft` dele (instância `teste`), mas com a pasta do jogo
apontada pra cá — ou seja, mods/config/saves/logs são os desta pasta, sem
mexer na instância `teste` nem na `Universo_jogo` 1.21.1.

## Estado do teste

- Montado e conferido por arquivo (jars copiados, tamanhos batendo com a origem).
- NÃO foi aberto/testado jogando ainda: sem shell no PC e a aprovação do
  controle de tela não foi respondida. Falta o Daniel abrir pelo
  `ABRIR_JOGO.bat` (ou aprovar o controle) e confirmar: menu abre, botão
  Mods lista Galacticraft/HBM (SEM GalaxySpace/AsmodeusCore/Galacticraft
  Compatibility), mundo novo em criativo entra sem
  crash e as abas dos dois mods aparecem. Se crashar, o log fica em
  `logs\latest.log` desta pasta — é só mandar/ler esse arquivo.
