# 🧗 Parkour do Caos

Jogo de parkour 3D em 3ª pessoa (estilo Only Up / Fall Guys) feito pra jogar **ao vivo no TikTok**.
Você sobe uma torre em espiral de **180 plataformas (~200 m)**, saindo do **Inferno**, passando pela **Terra** e chegando ao **Céu**, enquanto o público **ajuda ou atrapalha mandando presentes**.

- `index.html`: o jogo inteiro (Three.js via CDN, física feita à mão, sons sintetizados).
- `server.js`: servidor Node.js que lê os presentes da sua live (`tiktok-live-connector`) e manda pro jogo por WebSocket (`ws`).
- `config.json`: todas as configurações (seu @, faixas de moedas, presentes de coração, durações, volume...).

---

## 1. Instalar (só na primeira vez)

### 1.1 Instalar o Node.js 20 ou mais novo (Linux Mint)

O Node que vem no repositório do Mint é antigo. Abra o **Terminal** e rode:

```bash
sudo apt update
sudo apt install -y curl
curl -fsSL https://deb.nodesource.com/setup_22.x | sudo -E bash -
sudo apt install -y nodejs
node -v
```

O último comando tem que mostrar `v20` ou mais (ex.: `v22.x.x`).

### 1.2 Instalar as dependências do jogo

Entre na pasta do jogo e rode o `npm install`:

```bash
cd caminho/para/parkour-do-caos
npm install
```

Isso cria a pasta `node_modules` com `tiktok-live-connector` e `ws`.

---

## 2. Configurar (`config.json`)

Abra o `config.json` num editor de texto (Xed, que já vem no Mint) e troque **pelo menos o seu @**:

```json
"tiktokUsuario": "@seu_usuario_aqui",
```

| Campo | O que faz |
|---|---|
| `tiktokUsuario` | Seu @ do TikTok (com ou sem o `@`). |
| `signApiKey` | Opcional. Chave grátis da [Euler Stream](https://www.eulerstream.com) se a conexão com o TikTok começar a falhar por limite de uso. Pode deixar `""`. |
| `porta` | Porta do servidor (padrão `3000`). |
| `faixas.barato` | Moedas do presente barato (padrão 1–9) → **EMPURRÃO** ou **RAJADA DE VENTO**. |
| `faixas.medio` | Moedas do presente médio (padrão 10–99) → **CONTROLES INVERTIDOS**. |
| `faixas.caro` | A partir de quantas moedas é "caro" (padrão 100+) → **VOLTA PRO COMEÇO 😈**. |
| `presentesCoracao` | Lista de nomes de presentes que viram **CHECKPOINT EXTRA** (não importa o valor). Escreva o nome igual aparece no TikTok (maiúsculas/minúsculas não importam). O nome de cada presente aparece no terminal do servidor quando ele chega, então é fácil copiar de lá. |
| `ajudas.puloDuplo` | Presentes que dão **PULO DUPLO 🦘** (pula de novo no ar) por `duracao` segundos. |
| `ajudas.superPulo` | Presentes que dão **SUPER PULO ⚡** (pulo `forca` vezes mais alto, padrão 1.35) por `duracao` segundos. |
| `ajudas.planador` | Presentes que dão **HÉLICE PLANADORA 🚁**: a hélice do gorro cresce e segura a queda (sem quedas contadas) por `duracao` segundos. |
| `ajudas.escudo` | Presentes que dão **ESCUDO DIVINO 😇**: bloqueia **qualquer** sabotagem e cura vento/invertido na hora, por `duracao` segundos. |
| `ajudas.foguete` | Presentes que dão **FOGUETE 🚀**: o boneco voa `plataformas` plataformas pra cima (padrão 4). É o contrário do "volta pro começo". |
| `curtidas.ativo` / `meta` / `efeito` | Barra da **torcida**: a cada `meta` curtidas (padrão 500) a live ganha uma ajuda grátis (`efeito`: `puloDuplo`, `superPulo`, `planador`, `escudo` ou `foguete`). |
| `efeitos.empurraoForca` | Força do empurrão. |
| `efeitos.ventoDuracao` / `ventoForca` | Duração (segundos) e força da rajada de vento. |
| `efeitos.invertidoDuracao` | Segundos de controles invertidos por presente (padrão 10). Vários presentes somam o tempo, até `invertidoMaximo`. |
| `efeitos.protecaoAposComeco` | Segundos de **escudo** depois de um "volta pro começo". Durante o escudo, novos "volta pro começo" são bloqueados (mas continuam contando no ranking). |
| `efeitos.apagarCheckpointAoVoltar` | `true` = o "volta pro começo" também apaga o checkpoint salvo. |
| `efeitos.intervaloFila` | Segundos entre um evento e outro quando chegam muitos presentes juntos. |
| `efeitos.filaMaxima` / `comboMaximo` | Limites de segurança da fila e de um único combo (ex.: Rosa x100). |
| `som.volumeGeral` / `volumeEfeitos` / `volumeGrito` | Volumes de 0.0 a 1.0. |
| `torre.plataformas` | Quantidade de plataformas (padrão 180 ≈ 200 m). Mais plataformas = subida mais longa. |
| `torre.dificuldade` | `1.0` normal. `0.8` = vãos menores (mais fácil), `1.2` = vãos maiores (mais difícil). |
| `torre.semente` | Número que define o "desenho" da torre. Troque (ex.: `7`, `555`) para gerar uma torre diferente com as mesmas regras. |
| `jogo.sensibilidadeMouse` / `inverterMouseY` | Câmera. |
| `jogo.sombras` / `antialias` | Desligue (`false`) se o FPS cair. |
| `jogo.escalaResolucao` | `1.0` = resolução cheia. Use `0.75` se o PC estiver pesado (fica um pouco mais borrado, mas bem mais leve). |
| `jogo.mostrarFPS` | `true` mostra o FPS no canto. |

> **Ajudar ou atrapalhar?** O jogo olha primeiro o **nome** do presente: se estiver em `presentesCoracao` ou em alguma lista de `ajudas`, ele **ajuda**. Se não estiver em nenhuma lista, ele **atrapalha** conforme as moedas (`faixas`). Assim você escolhe quais presentes ajudam e fala pra live: *"manda Sorvete pra me dar pulo duplo, manda Rosa pra me empurrar"*. A API do TikTok costuma mandar os nomes em inglês (ex.: `Ice Cream Cone`, `Doughnut`, `Sunglasses`). Confira o nome exato no terminal do servidor.

> Depois de mudar o `config.json`, basta **recarregar a página do jogo (F5)**. Se mudou o `tiktokUsuario`, `signApiKey` ou `porta`, reinicie o servidor também.

---

## 3. Rodar

### 3.1 Ligar o servidor

**Antes, comece a sua live no TikTok** (o servidor só conecta se você estiver ao vivo; se não estiver, ele tenta de novo a cada 30 segundos sozinho).

```bash
cd caminho/para/parkour-do-caos
npm start
```

Vai aparecer:

```
   🧗  PARKOUR DO CAOS — servidor rodando
   Abra o jogo em:  http://localhost:3000
🟢 [live] Conectado na live de @voce
```

Deixe esse terminal aberto. Cada presente aparece lá, ex.: `🎁 [presente] @joao mandou Rose x10 (1 moedas cada)`.

### 3.2 Abrir o jogo

Abra o **Google Chrome / Chromium** (ou Firefox) e vá em:

```
http://localhost:3000
```

- Aperte **F** (ou F11) para tela cheia em 1920x1080.
- **Clique na tela** para prender o mouse e controlar a câmera (Esc solta o mouse).
- Precisa de internet (o Three.js e a fonte vêm de CDN).

> Se o servidor não estiver rodando ou não conectar na live, o jogo funciona normal e só mostra um aviso pequeno no canto inferior direito. As teclas de teste continuam funcionando.

---

## 4. Colocar no OBS

Como você precisa **jogar** com teclado/mouse, o jeito mais fácil é jogar no navegador e capturar a janela:

1. Abra o jogo no Chrome em `http://localhost:3000` e deixe em tela cheia (F11) no monitor em 1920x1080.
2. No OBS: **Fontes → + → Captura de Janela (Xcomposite)** e escolha a janela do Chrome.
   - Alternativa: **Captura de Tela (XSHM)** se o jogo estiver em tela cheia no monitor.
3. Clique com o botão direito na fonte → **Transformar → Ajustar à tela** (Ctrl+F).
4. **Áudio**: o som sai pelo áudio do PC. No OBS, use **Áudio da área de trabalho** (Configurações → Áudio). Se quiser só o som do jogo, adicione uma fonte **Captura de Áudio de Aplicação** (OBS 30+ com PipeWire) apontando para o Chrome.
5. Em live **vertical** (celular), crie a cena 1080x1920 e use **Transformar → Editar transformação** para cortar/ajustar o centro do jogo; o HUD fica nos cantos, então deixe uma margem.

> Dica: no Chrome, vá em `chrome://settings/system` e deixe **"Usar aceleração gráfica quando disponível"** ligado, senão o jogo fica lento.

---

## 5. Controles

| Ação | Teclado/Mouse | Controle (Xbox / PlayStation) |
|---|---|---|
| Andar | W A S D (ou setas) | Analógico esquerdo |
| Pular | Espaço | A / ✕ |
| Correr | Shift | B / ◯, RB, RT ou clicar o analógico esquerdo |
| Girar câmera | Mouse (clique na tela para prender) | Analógico direito |
| Zoom da câmera | Rodinha do mouse | — |
| Voltar ao checkpoint | R | Y / △ |
| Jogar de novo (após vencer) | Enter | Start |
| Tela cheia | F | — |
| Esconder ajuda | H | — |

### Modo de teste (sem estar ao vivo)

| Tecla | Simula |
|---|---|
| **1** | Presente barato → empurrão ou rajada de vento |
| **2** | Presente médio → controles invertidos |
| **3** | Presente de coração → checkpoint extra |
| **4** | Presente caro → volta pro começo 😈 |
| **5** | Combo "Rosa x10" (testa a fila) |
| **6** | Ajuda → pulo duplo 🦘 |
| **7** | Ajuda → super pulo ⚡ |
| **8** | Ajuda → hélice planadora 🚁 |
| **9** | Ajuda → escudo divino 😇 |
| **0** | Ajuda → foguete 🚀 (+4 plataformas) |
| **L** | +50 curtidas na barra da torcida |

---

## 6. Como o jogo funciona

**A torre**: 180 plataformas em espiral em volta de um pilar, uns 200 m de altura, com dificuldade crescente: vãos maiores, plataformas menores, barras girando mais rápido e plataformas que caem mais depressa.

**As 3 zonas** (o céu, a névoa e a luz mudam conforme você sobe):

| Zona | Altura | Visual |
|---|---|---|
| 🔥 **INFERNO** | 0 – 30% | Ilha vulcânica, mar de lava, vulcões, brasas subindo, pilar de basalto com faixas de lava. Cair na lava = "QUEIMOU NA LAVA!" e volta pro checkpoint. |
| 🌳 **TERRA** | 30 – 66% | Céu azul, ilhas flutuantes com árvores, pilar de pedra com musgo. |
| ☁️ **CÉU** | 66 – 100% | Mar de nuvens, colunas de mármore flutuando, brilhos dourados, pilar de mármore e ouro. No topo, os **Portões do Céu** com troféu e auréola. |

Quando você entra numa zona aparece um aviso na tela. Se cair de volta, também aparece ("VOLTOU PRO INFERNO! 🔥", "CAIU DO CÉU! 😭"), o que rende bons clipes.

**Quanto tempo leva?** Jogos parecidos: *Only Up!* leva de 40 a 120 minutos segundo o desenvolvedor (2,5 a 4 h segundo o HowLongToBeat), e *Getting Over It* tem mediana de ~5 h. A torre padrão foi pensada para uma subida de **uns 45 a 90 minutos** sem sabotagem. Com o público mandando presentes, deve passar disso. Para encurtar ou alongar a live, mude `torre.plataformas` e `torre.dificuldade` no `config.json`.

**Obstáculos:**

- 🟩 Blocos normais e 🟨 plataformas de descanso (com placa de altura)
- 🟨 Plataformas que se mexem (pra frente/trás ou pra cima/baixo)
- 🟧 Plataformas rachadas que **caem** pouco depois de você pisar (e voltam depois)
- 🧊 **Gelo** escorregadio
- 🩷 **Trampolins** que te jogam lá pra cima
- 🟪 **Barras giratórias** que te arremessam longe
- 🪵 **Vigas** finas e 🔩 **canos** onde é preciso equilíbrio
- 👑 No topo, os Portões do Céu com troféu: chegou lá = vitória com fogos de artifício e o "maior ajudante" na tela.

**Quedas**: cair mais de 7 m conta como queda (com grito, texto na tela e, se for muito alto, o boneco fica estatelado no chão). Caiu no chão da ilha e tem checkpoint? Volta pro checkpoint. Caiu na lava? Volta pro checkpoint (ou pro começo).

**Presentes**:
- Cada presente aparece no topo da tela com a foto, o nome de quem mandou, o presente e o efeito.
- Se chegarem muitos ao mesmo tempo, eles entram numa **fila** e são executados um por vez.
- **Combos contam todas as vezes**: Rosa x10 = 10 eventos na fila.
- Ranking dos 5 maiores **sabotadores** e **ajudantes**, por moedas gastas.

**Ajudas** (ideias tiradas de jogos de plataforma e parkour):

| Ajuda | Inspiração | O que faz |
|---|---|---|
| 🚩 Checkpoint extra | Checkpoints do *Fall Guys* e de corridas de obstáculo | Salva onde você está. Caiu? Volta pra lá. |
| 🦘 Pulo duplo | Pulo duplo clássico de *Celeste*, *Hollow Knight*, *Mario* | Um pulo extra no ar, pra salvar um pulo curto. |
| ⚡ Super pulo | Mola/cogumelo de plataforma, *Pogostuck* | Pulo bem mais alto (com faíscas nos pés). |
| 🚁 Hélice planadora | Paraglider de *Zelda*, guarda-chuva de *Mario Odyssey* | A hélice do gorro gira forte e você cai devagar: errar o pulo não é tragédia. |
| 😇 Escudo divino | Estrela de invencibilidade do *Mario* | Bloqueia qualquer sabotagem e limpa os efeitos ruins. |
| 🚀 Foguete | O "atalho" que *Only Up!* e *Jump King* nunca te dão | Voa algumas plataformas pra cima. O contrário do "volta pro começo". |
| ❤️ Barra da torcida | Metas de curtidas comuns em lives | A cada 500 curtidas (configurável) a live ganha uma ajuda. |

Ajudas iguais somam o tempo (até 4x a duração). Os efeitos ativos aparecem no canto inferior esquerdo.
- Contador de quedas e de "voltas pro começo", altura atual, recorde da sessão e barra de progresso.

---

## 7. Problemas comuns

| Problema | Solução |
|---|---|
| `Configure seu @ do TikTok no config.json` | Coloque seu @ em `tiktokUsuario` e reinicie o servidor. |
| `@voce não está ao vivo agora` | Comece a live primeiro. O servidor tenta de novo sozinho a cada 30 s. |
| Conecta mas para de funcionar / erro de "rate limit" ou "sign" | Crie uma chave grátis em eulerstream.com e coloque em `signApiKey`. |
| `A porta 3000 já está em uso` | Feche o outro servidor (Ctrl+C) ou mude `porta` no `config.json`. |
| Tela preta no jogo | Verifique a internet (Three.js vem de CDN) e se a aceleração gráfica do navegador está ligada. |
| Jogo lento | No `config.json`: `"escalaResolucao": 0.75`, depois `"sombras": false`, depois `"antialias": false`. Feche outras abas. |
| Sem som | Clique na tela ou aperte uma tecla uma vez (o navegador só libera o áudio depois de uma interação). |
| Um presente que era pra ajudar virou sabotagem | Confira o nome exato do presente no terminal do servidor e adicione em `presentesCoracao` ou na lista certa de `ajudas`. |
