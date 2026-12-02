# Norte de Bolso

Jogo Android para praticar lógica. Você move um ponto até a bandeira em 12 labirintos divididos em três níveis. As cartas, os caminhos e os desenhos são do projeto, inspirado no [One Card Maze](https://onecardmaze.com/online-mazes).

![Costa, Bosque e Serra no emulador](docs/cenarios.png)

<p>
  <img src="docs/atlas.png" width="190" alt="Atlas com a primeira carta disponível">
  <img src="docs/porta.png" width="190" alt="Uma porta fechada indica a orientação necessária">
  <img src="docs/rastro.png" width="190" alt="Rastro de uma partida com casa, face e orientação">
</p>

## Jogar

Durante a partida, toque em **Tela cheia** para ampliar o labirinto. Em pé, os controles ficam abaixo da carta. Deitado, eles ficam ao lado. Use **Reduzir tela** ou o botão Voltar do Android para retornar à mesma jogada.

![Labirinto em tela cheia com controles laterais](docs/tela-cheia.png)

No celular com Android 7.0 ou superior, baixe e abra o APK assinado na página de [Releases](https://github.com/NicolasPEmm/norte-de-bolso/releases) e escolha **Instalar**. O jogo funciona sem conta e sem internet. O botão **Atlas** volta à lista. O app salva as cartas concluídas, não a jogada em andamento. Para reiniciar os 12 labirintos, use **Zerar progresso** no atlas.

| Nível | Cartas | O que o aluno experimenta |
| --- | --- | --- |
| Primeiros passos | 01–04 | Seguir trilhas, comparar portas, sentir um giro de 90° e voltar a uma porta com outra orientação. |
| Travessias | 05–08 | Virar a primeira carta de duas faces e combinar caminhos das duas faces com portas e giros. |
| Rosa dos ventos | 09–12 | Planejar os últimos giros exigidos pela saída. A primeira carta do nível isola a sequência em uma só face. |

Termine uma carta para liberar a próxima. As setas movem o ponto na direção da tela. Uma porta só abre se a seta dela apontar para cima. Ao pisar no símbolo ↻, a carta gira. No losango, toque em **Virar carta** para passar para o outro lado. Nas últimas cartas, a saída também exige uma ordem de giros.

Use **Desfazer** para voltar um passo. Em **Ver rastro**, dá para ver a casa, a face e o norte de cada passo.

## Abrir e executar no Android Studio

1. Extraia o ZIP, se necessário. Em **File → Open**, selecione a pasta que contém `settings.gradle.kts`.
2. Aguarde a sincronização do Gradle. O projeto foi verificado com Android Studio Rabbit 2, o JDK integrado, Android SDK Platform 37 e Build Tools 36.0.0. No primeiro preparo, o SDK Manager e o Gradle podem precisar de internet.
3. Selecione **app**, escolha um emulador ou celular com Android 7.0 ou superior e pressione **▶ Run**.
4. Para executar os testes locais, abra `RegrasTest.kt` em `app/src/test` e use o triângulo junto ao nome da classe.

O wrapper Gradle acompanha o projeto. No terminal do Android Studio, com o SDK e o JDK configurados, também é possível executar:

```sh
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

No Windows use `gradlew.bat`. O APK de desenvolvimento é gerado em `app/build/outputs/apk/debug/app-debug.apk`. Para gerar outra versão de distribuição, use **Build → Generate Signed App Bundle or APK → APK** e a chave do responsável pela distribuição.

## Onde estão as regras

| Arquivo | Responsabilidade |
| --- | --- |
| `app/src/main/assets/cartas.json` | Catálogo declarativo. A ordem do arquivo determina a progressão. |
| `Carta.kt` | Lê o JSON e transforma trilhas em casas e trechos de um grafo. |
| `Regras.kt` | Funções puras de movimento, virada e desfazer. Conferem porta, orientação e condição da saída. |
| `JogoViewModel.kt` | Expõe um único estado imutável via StateFlow. Grava as cartas concluídas com Preferences DataStore. |
| `MainActivity.kt` e `Aplicativo.kt` | A Activity inicia o Compose. Aplicativo observa o estado e escolhe a tela. |
| `AtlasScreen.kt`, `PartidaScreen.kt` e `ResultadoScreen.kt` | Seleção das cartas, partida e conclusão. Na partida, os botões de direção chamam o ViewModel. |
| `Mapa.kt`, `PartidaAmpliada.kt` e `RastroDialog.kt` | Desenho da carta, modo de tela cheia e histórico de movimentos. |
| `Terreno.kt` | Desenha as três paisagens com formas vetoriais locais. |
| `app/src/test/java/br/edu/nortedebolso/RegrasTest.kt` | Oito testes de unidade. Incluem percurso válido, porta bloqueada, giro que abre a porta e busca de solução para cada carta real. |

Os arquivos Kotlin do aplicativo ficam em `app/src/main/java/br/edu/nortedebolso/`.

## Acrescentar uma carta

Insira um objeto no array de `cartas.json`. O exemplo abaixo é uma carta completa: a porta começa apontando para a esquerda. Para abri-la, o jogador precisa chegar ao giro em C2, voltar a C3 e atravessar. A sequência também exige que o último giro deixe o norte apontando para a direita.

```json
{
  "id": "ponte-lateral",
  "nivel": "Rosa dos ventos",
  "nome": "Ponte lateral",
  "inicio": "A:A3",
  "saida": "A:E3",
  "faces": {
    "A": {
      "trilhas": ["A3 B3 C3 D3 E3", "C3 C2"],
      "portas": [{ "de": "C3", "ate": "D3", "seta": "O" }],
      "giros": { "C2": 1 }
    }
  },
  "sequencia": ["L"]
}
```

| Campo | Como preencher |
| --- | --- |
| `id`, `nivel`, `nome` | Use um identificador único e estável para o progresso. O nível agrupa as cartas no atlas. |
| `inicio`, `saida` | Indique a face e a casa. Em `A:C3`, o primeiro A identifica a face, C a coluna e 3 a linha. A grade vai de A1 a E5. |
| `trilhas` | Cada par consecutivo é uma passagem nos dois sentidos. Use casas vizinhas na horizontal ou vertical. Compartilhe uma casa para criar uma bifurcação. Descreva cada trecho uma vez. |
| `portas` | Opcional. O par deve existir em uma trilha. A seta inicial usa N, L, S ou O. A orientação corrente da carta altera essa seta. |
| `giros` | Opcional. A chave é uma casa da trilha. O valor 1 gira 90° no sentido horário e -1 gira no anti-horário. |
| `virar` | Opcional. Por exemplo, `"virar": ["C3"]`. Declare uma face B com suas trilhas e inclua C3 nas duas faces. |
| `sequencia` | Opcional. Lista das últimas orientações do norte após giros, em ordem, exigidas na saída. Omitir o campo libera a saída ao alcançá-la. |

Depois de editar o catálogo, rode os testes. O teste de estrutura verifica a quantidade mínima de cartas e níveis, os identificadores e as conexões entre faces. A busca de solução usa as mesmas funções que a tela e verifica automaticamente cada mapa do arquivo.

## Autoria, IA e distribuição

Trabalho individual de Nicolas Preisig Emmendoerfer. O escopo de responsabilidade está em [EQUIPE.md](EQUIPE.md).

Foi usado o Codex para ajudar a programar o jogo em Kotlin/Compose, criar os mapas e os desenhos, escrever os testes e organizar este README. A verificação incluiu os testes de regras e a execução no emulador em modo avião: foram conferidas as 12 cartas, as portas, os giros, a virada de face e o progresso depois de reabrir o app.

O código é distribuído sob a [licença MIT](LICENSE). As cartas e a arte originais usam [CC BY 4.0](docs/LICENCA-ARTE-E-CARTAS.md). O APK assinado está na página de [Releases](https://github.com/NicolasPEmm/norte-de-bolso/releases).
