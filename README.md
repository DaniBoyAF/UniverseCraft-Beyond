# UniverseCraft: Beyond

Mod espacial para **Minecraft Java 1.21.1 + NeoForge**, feito do zero por
**Daniel (DaniBoyAF)** — inspirado no clássico Galacticraft, com mais coisas:
sistema solar completo, estações modulares, naves montadas bloco a bloco,
satélites, mineração em asteroide, robôs, alienígenas, bosses e missões.

## Estado atual — Fase 1 (v0.1.0)

A base do mod, já jogável:

- **Minério de Titânio** e **Minério de Titânio de Ardósia Profunda**
  gerando nas cavernas do Overworld (veios de até 6, entre Y=-64 e Y=48;
  precisa de picareta de ferro ou melhor; Fortuna funciona, Toque Suave também)
- **Titânio Bruto** → fornalha/alto-forno → **Lingote de Titânio**
- **Placa de Titânio** (2 lingotes = 2 placas) — a base do casco do foguete
- **Bloco de Titânio** (9 lingotes)
- Aba própria no criativo, nomes em português e inglês
- Texturas provisórias, feitas pra trocar depois

## Como rodar no seu PC

Pré-requisito: **JDK 21** instalado (o Minecraft 1.21.1 exige Java 21).

1. Extraia o zip numa pasta sua, por exemplo `D:\ADM\Área de Trabalho\universecraft-beyond`
2. Abra a pasta no VS Code ou IntelliJ IDEA
3. No terminal da pasta, rode o jogo de teste:

   ```
   gradlew.bat runClient
   ```

   A primeira vez demora: o Gradle baixa o Minecraft, o NeoForge e as
   dependências. Nas próximas é rápido.

4. Sinal de sucesso: no log aparece
   `UniverseCraft: Beyond carregado - rumo as estrelas!`
   e no jogo, no menu criativo, existe a aba **UniverseCraft: Beyond**
   com o minério, o titânio bruto, o lingote, a placa e o bloco.
5. Pra testar a geração do minério, crie um **mundo novo** (mundo antigo não
   ganha minério em chunk já gerado) e cave entre Y=-64 e Y=48.

## Como gerar o .jar do mod

```
gradlew.bat build
```

O arquivo sai em `build\libs\universecraft_beyond-0.1.0.jar` — é esse que
vai na pasta `mods` de uma instalação NeoForge 1.21.1.

## Estrutura

- `src/main/java/com/daniboyaf/universecraftbeyond/` — código Java
  - `UniverseCraftBeyond.java` — classe principal
  - `registry/` — registro de blocos, itens e aba do criativo
- `src/main/resources/assets/universecraft_beyond/` — texturas, modelos e idiomas
- `src/main/resources/data/` — receitas, drops, tags e geração de minério
- `gradle.properties` — versões e identidade do mod (nome, id, versão)

## Roteiro

1. **Base** — titânio e progressão inicial ✅
2. **Lua** — dimensão, pedra lunar, gravidade baixa, céu estrelado
3. **Oxigênio** — traje espacial, tanque, sufocar sem proteção
4. **Foguete tier 1** — plataforma, combustível, Terra → Lua → Terra
5. **Máquinas e energia** — gerador, compressor, refinaria, cabos
6. **Mais coisas** — Marte, Vênus, Júpiter, Saturno e luas, estação
   modular, nave montada bloco a bloco, satélite, asteroide, robô,
   alienígena, boss e missões
