# Como testar — Galacticraft + HBM na 1.12.2

Pasta: `C:\Users\danie\OneDrive\Área de Trabalho\web site\Universo_jogo_1.12.2`

## Jeito 1 (o pronto): ABRIR_JOGO.bat

1. Abre a pasta `Universo_jogo_1.12.2`.
2. Renomeia `ABRIR_JOGO.bat.txt` pra `ABRIR_JOGO.bat` (tira o `.txt` do fim;
   se o Windows esconder a extensão, ativa "Extensões de nomes de arquivos"
   na aba Exibir do Explorador). O Muso não pode gravar .bat direto no PC,
   por isso ele foi como .txt — o conteúdo é o mesmo, dá pra conferir no
   Bloco de Notas antes de renomear.
3. Duplo clique em `ABRIR_JOGO.bat`.
   - Ele usa o Java 8 (`C:\Program Files\Eclipse Adoptium\jdk-8.0.504.1-hotspot`),
     6 GB de RAM, o Forge 1.12.2-14.23.5.2859 e as libraries/assets que já
     estão no seu `.minecraft`. A pasta do jogo é esta, então mods, config,
     saves e logs ficam aqui — não mexe na instância `teste` nem no projeto
     1.21.1.
   - Se o Windows SmartScreen/antivírus perguntar, é um .bat de texto: dá pra
     abrir no Bloco de Notas e conferir antes (só tem o comando do Java).
4. Espera o menu do Minecraft abrir (HBM é pesado, demora um pouco).
5. Confere, nesta ordem:
   - Botão **Mods** no menu: tem que listar Galacticraft, Galacticraft
     Planets, MicdoodleCore, HBM's Nuclear Tech, HBM Galacticraft
     Companion e MixinBooter. GalaxySpace, AsmodeusCore e Galacticraft
     Compatibility NÃO aparecem — o GalaxySpace exige o AsmodeusCore
     (`asmodeuscore@[1.0.4,)`), que não está embutido nele nem existe na
     pasta de mods, então ele e o Galacticraft Compatibility foram movidos
     pra pasta `desativados\` (fora de `mods\`). Eles podem voltar se você
     mandar baixar o jar original do AsmodeusCore.
   - **Singleplayer → Create New World**, modo Creative, entra no mundo.
   - Inventário criativo: abas do Galacticraft (foguete, NASA Workbench,
     oxigênio) E abas do HBM (máquinas, armas, minérios) aparecendo juntas.
   - Coloca um bloco de cada no chão (ex.: NASA Workbench e uma máquina do
     HBM) e abre os dois — sem crash.
6. Fecha o jogo. A janela preta do .bat fica aberta com "pause" — aperta
   qualquer tecla pra fechar.

## Se crashar

- O log fica em `Universo_jogo_1.12.2\logs\latest.log` (e crash em
  `crash-reports\`, se gerar). Manda esse arquivo/print que a gente lê o erro
  exato e itera daí. Não apaga nada da pasta.
- Erro conhecido que NÃO deve voltar: na instância `teste` o jogo crashava
  com "Galacticraft did not complete injection of bytecode" +
  "Duplicate method ... EntityGolem" porque o Galacticraft unificado 4.0.7
  estava junto com Core/Planets/MicdoodleCore separados. Aqui os separados
  ficaram fora de propósito — não coloca eles de volta em `mods\`.

## Jeito 2 (launcher, se preferir)

No launcher que você usa, cria um perfil/instalação Forge 1.12.2
(14.23.5.2859 ou 2860), Java 8, e aponta a pasta do jogo (game directory)
pra `...\web site\Universo_jogo_1.12.2`, com 4–6 GB de RAM. O conteúdo de
`mods\` e `config\` já está pronto nessa pasta.

## O que ainda não foi testado

Abrir o jogo de verdade e entrar num mundo. Isso depende de você rodar o
passos 2–3 (ou aprovar o controle de tela pro Muso abrir e tirar screenshot).
Até lá, o que está confirmado é só a montagem: 4 jars certos em `mods\`
(Galacticraft unificado, HBM, MixinBooter, HBM Galacticraft Companion),
sem duplicado e sem o GalaxySpace (falta o AsmodeusCore dele; ele e o
Galacticraft Compatibility estão guardados em `desativados\`), configs
copiadas, lançador apontando pra pasta nova.
