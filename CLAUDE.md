# Bloqueador de Reels e Shorts

## Objetivo

App Android de uso pessoal que barra o feed infinito de vídeos curtos sem bloquear o resto dos aplicativos:

- **Instagram:** barrar o feed de Reels. Mensagens, stories, e perfis continuam funcionando. O feed normal para na primeira publicação.
- **YouTube:** barrar o Shorts. Vídeos normais, busca e inscrições continuam funcionando.

O app é só para o celular do usuário. Será instalado por APK, sem publicação na Play Store.

## Regra dos Reels enviados por amigos

Um Reel recebido por mensagem direta deve poder ser assistido.

- Aberto a partir de uma conversa: permitir **aquele** vídeo.
- Se o usuário deslizar para o próximo vídeo: bloquear, porque ali começa o feed infinito.
- Aberto pela aba Reels, pelo Explorar ou pelo feed: bloquear.
- Aberto no feed "Seguindo": permitir aquele vídeo e bloquear ao deslizar (pedido do usuário). A tela é reconhecida pelo título. É o único texto que o app lê; ele só compara, não guarda.
- Aberto no próprio perfil (publicações e reposts): permitir aquele vídeo e bloquear ao deslizar (pedido do usuário). Perfis dos outros: bloquear.
- Feed normal: rola só até o fim da primeira publicação; se passar, volta para ela, sem recarregar (chave própria no app). Não mexer na tela antes disso: a trava antiga, que agia logo no começo, fez o usuário repostar algo sem querer. No "Seguindo" rola normalmente.

Como funciona: o app lembra a tela de origem (conversa, "Seguindo", próprio perfil) e acompanha a posição do vídeo na lista. Validado no aparelho.

## Abordagem técnica

- Kotlin, app Android nativo.
- `AccessibilityService` para detectar a tela aberta e executar `GLOBAL_ACTION_BACK` ao encontrar Reels ou Shorts.
- Limitar o serviço aos pacotes `com.instagram.android` e `com.google.android.youtube`.
- Identificar as telas pelos elementos da interface (IDs, descrições, textos). Descobrir os identificadores reais inspecionando o aparelho; não presumir nomes.
- Manter os identificadores em um único arquivo, pois podem mudar quando os apps atualizam.
- Evitar repetição do "voltar" em sequência, para não fechar o app inteiro.

## Privacidade

- Não declarar a permissão `INTERNET`.
- Não salvar nem registrar conteúdo de mensagens ou textos da tela. Logs de inspeção são só para desenvolvimento e devem ser removidos da versão final.
- Não pedir permissões além das necessárias.

## Etapas

1. Conferir o ambiente no PC (Android Studio ou SDK, JDK, `adb`) e a conexão com o celular.
2. Criar o app mínimo com o serviço de acessibilidade.
3. Bloquear o Shorts.
4. Bloquear a aba Reels.
5. Testar e implementar a exceção para Reels recebidos por mensagem.
6. Criar uma tela simples para ligar e desligar cada bloqueio.

## Situação atual

- Etapa 1: feita. Testado no Android 16 com YouTube 21.35.442 e Instagram 460.0.0.45.74.
- Etapas 2 e 6: feitas (serviço de acessibilidade e tela com as chaves).
- Etapa 3: Shorts bloqueado e validado no celular (YouTube 21.35.442).
- Etapas 4 e 5: implementadas (regra em `RegraReels.kt`, com testes: `./gradlew testDebugUnitTest`). Validadas no celular, inclusive deslize rápido e Reels no "Seguindo".
- Trava do feed normal (`TravaFeed.kt`): para no fim da primeira publicação. Usa rolagem para cima, pois tocar em Início recarrega o feed.
- O Reel recebido por mensagem mostra o remetente no topo; os demais não. Todos usam o mesmo elemento, então a origem é que decide.

Versão final 1.0 (release) em uso; o usuário confirmou em 2027-01-01 que está funcionando bem.

Compilar: `./gradlew assembleRelease` (final, sem registros) ou `assembleDebug` (com o `Inspetor`). APKs em `app/build/outputs/apk/`.
As duas usam a chave `~/.android/debug.keystore`; sem ela, é preciso desinstalar o app antes de atualizar.
Descobrir identificadores: instalar a versão debug, ligar o serviço e rodar `adb logcat -s Inspetor`. O `Inspetor` só registra IDs e tamanhos, nunca textos, e não faz nada na versão release.
Identificadores ficam em `Identificadores.kt`.

### O que aprendemos testando

- O evento de rolagem pode atrasar mais de 1 segundo num deslize rápido. Por isso o título de "sugerido" também bloqueia.
- O Instagram nem sempre marca a aba Início como selecionada. Para saber se é o feed, conferir que nenhuma outra aba está marcada.
- Tocar em Início estando no topo recarrega o feed. Rolar a lista não recarrega.
- Mexer na tela enquanto a pessoa toca causa toques errados. Agir o mais tarde possível.
- Abas e telas de fundo continuam na árvore de elementos: exigir que o elemento esteja visível e ocupe boa parte da tela.

## Versão para iPhone (iOS)

Leia esta parte antes de começar se o pedido for para iPhone. Nada daqui foi construído nem testado ainda.

**Não tente converter este app.** Ele depende de ler a tela de outro aplicativo e apertar "voltar", e o iOS não permite isso a apps comuns. Não existe equivalente ao `AccessibilityService`. O código Kotlin serve só como referência das regras.

### Caminhos possíveis

1. **Script no Safari (começar por aqui).** Esconde Reels e Shorts nos sites do Instagram e do YouTube. Dá para testar a ideia com um app gerenciador de userscripts da App Store, sem Mac nem Xcode.
2. **Extensão própria para o Safari (Safari Web Extension).** O mesmo script, empacotado num app. Precisa de Mac com Xcode.
3. **API Tempo de Uso (FamilyControls, ManagedSettings, DeviceActivity).** Bloqueia ou limita o aplicativo inteiro; não enxerga Reels separadamente. Conferir na documentação da Apple as exigências atuais de conta e autorização.

Nos caminhos 1 e 2, a pessoa precisa usar os sites no lugar dos apps. Bloquear ou remover os apps nativos evita a volta ao feed e que links abram neles. Com conta gratuita da Apple, apps instalados pelo Xcode costumam vencer em 7 dias.

### Regras a reproduzir

| Origem | O que fazer |
|---|---|
| Aba Reels, Explorar, feed, perfil de outra pessoa | Bloquear |
| Reel recebido em conversa, "Seguindo" ou próprio perfil | Permitir só aquele vídeo |
| Deslizar para o próximo | Bloquear e voltar |
| Feed normal | Parar no fim da primeira publicação |
| Shorts | Bloquear; vídeos normais continuam |

### Pontos de partida para o script

Hipóteses a validar no aparelho, não fatos:

- Os endereços devem ajudar: `/reels/` e `/reel/` no Instagram, `/shorts/` no YouTube.
- Os dois sites trocam de página sem recarregar. Observar mudanças de endereço e do conteúdo, não só o carregamento inicial.
- Guardar a página anterior para saber a origem do Reel, como faz `RegraReels.kt`. Os casos de `RegraReelsTest.kt` servem de roteiro de testes.
- Classes de CSS desses sites mudam com frequência. Preferir endereços, links e atributos de acessibilidade, e manter tudo em um único arquivo.
- Não enviar dados para fora nem guardar conteúdo de mensagens.

### Antes de começar, perguntar

- Aceita usar Instagram e YouTube pelo Safari?
- Tem Mac com Xcode? Tem conta paga de desenvolvedor da Apple?
- Qual a versão do iOS?

## Como trabalhar com o usuário

- Responder em português do Brasil, com linguagem simples.
- Explicar passo a passo o que precisa ser feito no celular.
