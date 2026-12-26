# Infinity Nexus Core — setup multi-versão (NeoForge)

Um único projeto Gradle com **uma subpasta por versão do Minecraft**, migrado das pastas
`../NeoForge-Infinity-Nexus-Core-<versão>` / `../Neoforge-Infinity-Nexus-Core-<versão>`
**sem alterar as origens**. A pasta `Neoforge-Infinity-Nexus-Core-26.1.1` (que também
apontava para MC 26.1.2, porém com `8.0.1-Beta-26.1.2`) foi intencionalmente ignorada.

Cada versão tem seu próprio `build/`, `runs/`, `libs/`, `src/generated/resources/`,
`META-INF/neoforge.mods.toml`, dependências e NeoForge — não há interferência entre elas.
`gradlew`, `gradle/`, `gradle.properties`, `common/` e o `build.gradle` central existem uma única vez.

## Versões migradas

| Pasta | Minecraft | NeoForge | Java | Versão do mod | Grupo |
|---|---|---|---|---|---|
| `versions/1.21` | 1.21 | 21.0.167 (+ Parchment) | 21 | 4.0.6-1.21.x | com.nexus |
| `versions/1.21.1` | 1.21.1 | 21.1.235 (+ Parchment) | 21 | 6.0.2-1.21.1 | com.nexus |
| `versions/1.21.5` | 1.21.5 | 21.5.66-beta (+ Parchment) | 21 | 6.0.1-1.21.5 | com.infinity.nexus |
| `versions/1.21.6` | 1.21.6 | 21.6.3-beta (+ Parchment) | 21 | 7.0.0-1.21.6 | com.nexus |
| `versions/26.1.2` | 26.1.2 | 26.1.2.124 | 25 | 8.0.6-26.1.2 | com.infinity.nexus |
| `versions/26.2` | 26.2 | 26.2.0.93 | 25 | 9.0.0-26.2 | com.infinity.nexus |
| `versions/26.3` | 26.3 | 26.3.0.103 | 25 | 10.0.0-26.3 | com.infinity.nexus |
| `versions/26.4` | 26.4 | 26.4.0.9-beta | 25 | 11.0.0-26.4 | com.infinity.nexus |
| `versions/26.4.1` | 26.4.1 | 26.4.1.5-beta | 25 | 12.0.0-26.4.1 | com.infinity.nexus |

## Estrutura

```text
├─ gradlew / gradlew.bat / gradle/wrapper/
├─ settings.gradle              # lista de versões
├─ build.gradle                 # ModDevGradle, toolchains, repos, runs, processResources
├─ gradle.properties            # mod_id, mod_name, mod_license, mod_authors, mod_description
├─ common/src/main/             # 37 arquivos idênticos nas 9 versões (java + resources)
└─ versions/<mc>/
   ├─ gradle.properties         # minecraft_version, neoforge_version, java_version, mod_version, ranges
   ├─ build.gradle              # dependências próprias (CurseMaven / libs locais)
   ├─ libs/                     # jars locais (quando houver)
   └─ src/
      ├─ main/
      │  ├─ java/               # código específico desta versão
      │  └─ resources/
      │     ├─ META-INF/neoforge.mods.toml   # template original (placeholders expandidos)
      │     └─ ...              # assets/data que diferem entre versões
      └─ generated/resources/   # saída de data generation preservada
```

Os **37 arquivos com hash idêntico nas 9 versões** ficam em `common/src/main/` e são
adicionados como `srcDir` de cada subprojeto — cada versão compila o mesmo código contra o
**seu próprio** Minecraft/NeoForge, sem conflito de classpath entre versões. Os demais
arquivos (869 cópias específicas) ficam em `versions/<mc>/src/main/`.

`processResources` expande `META-INF/neoforge.mods.toml` com as propriedades compartilhadas
+ as de cada versão (`minecraft_version_range`, `neo_version_range`, `loader_version_range`,
`mod_version`, etc.), preservando o conteúdo original de cada `mods.toml`.

## Observação sobre `1.21.6`

O código copiado de `Neoforge-Infinity-Nexus-Core-1.21.6` usa APIs que **não existem no
Minecraft 1.21.6 / NeoForge 21.6.3-beta** (`FogParameters`, `GuiRenderState`,
`RenderType.guiTextured`, `GuiGraphics.pose().pushPose()`, `guideme.internal.GuideME`),
além de não declarar a dependência do GuideME no `build.gradle` original. Ou seja, é um
port incompleto na própria origem (não há `build/classes` nem JAR gerado lá). O setup está
preservado fielmente, mas `:versions:1.21.6:compileJava` falha até que esse código seja
ajustado. As outras 8 versões compilam e geram JAR normalmente.

## Comandos

```powershell
.\gradlew.bat :versions:1.21.1:runClient
.\gradlew.bat :versions:26.4.1:runClient
.\gradlew.bat :versions:26.2:build
.\gradlew.bat compileJava          # compila todas as 9
.\gradlew.bat build                # gera os JARs de todas as 9
.\gradlew.bat jar_26.2             # gera apenas o JAR da 26.2
.\gradlew.bat runClient_26.2       # inicia apenas o cliente da 26.2
.\gradlew.bat runServer_26.2       # inicia apenas o servidor da 26.2
.\gradlew.bat runData_26.2         # roda apenas o data gen da 26.2
```

No painel Gradle do IntelliJ, as tasks por versão aparecem em
**InfinityNexusCore > Tasks > jars** (`jar_<versao>`) e
**InfinityNexusCore > Tasks > runs** (`runClient_<versao>`, `runServer_<versao>`,
`runData_<versao>`) — clique em uma para agir só naquela versão,
sem disparar as tasks agregadas de todas.

No IntelliJ: **File > Open** na pasta raiz e importe como projeto Gradle. Cada versão
aparece como um módulo com suas próprias run configurations.

## Adicionar ou atualizar uma versão

- Atualize `neoforge_version` / `mod_version` no `versions/<mc>/gradle.properties`.
- Para uma versão nova: crie `versions/<mc>/gradle.properties`, `build.gradle` (dependências),
  `libs/` e `src/main/`, e adicione `include 'versions:<mc>'` em `settings.gradle`.
- O JDK é provisionado automaticamente (21 e 25); não é preciso trocar `JAVA_HOME`.
- `.gradle/`, `build/` e `runs/` estão no `.gitignore`.
