# Painel Social Media

App Android para social media controlar **clientes**, **quanto ganha**, **quanto gasta** e **o que postar em cada dia**.
Funciona offline: sem login, sem servidor. Os dados ficam salvos só no seu celular.

![Telas do app](docs/telas.png)

- **Início:** lucro do mês em destaque, faturamento, gasto com ferramentas, clientes pagantes e grátis, ganho por hora e um gráfico de barras com a parte de cada cliente.
- **Clientes:** cadastro completo, filtros (Ativos, Grátis, Pausados, Encerrados, Todos), botão do WhatsApp e aviso quando o mês grátis completa 30 dias.
- **Agenda:** calendário com posts (terças e sextas), Reels (2ª e 4ª quarta) e produção (domingo), com caixa de "feito" por cliente. Lembretes no domingo às 18h e nos dias de post às 10h.
- **Ajustes:** preços e horas dos planos, ferramentas e custos, backup (JSON) e exportação dos clientes (CSV).

Feito em Kotlin + Jetpack Compose (Material 3), Room e DataStore. minSdk 26 (Android 8), targetSdk 35.

---

## Passo a passo para iniciantes

Você **não precisa compilar nada no seu PC**. O GitHub compila o app de graça e te entrega o arquivo `.apk` pronto para instalar.

### Caminho A: usar o repositório onde o projeto já está (mais fácil)

O projeto já está no seu repositório do GitHub, na pasta `painel-social-media`. O GitHub compila o app sozinho a cada envio.

1. Entre em **github.com** e abra o seu repositório.
2. Clique na aba **Actions** (no alto da página).
3. Na lista da esquerda, clique em **Gerar APK**.
4. Clique na execução mais recente (a de cima). Se o ícone estiver amarelo, ela ainda está rodando: espere uns 5 minutos e atualize a página. Verde ✅ quer dizer que deu certo.
5. Role até o fim da página, na parte **Artifacts**, e clique em **PainelSocialMedia-apk**. Vai baixar um arquivo `.zip` com o APK dentro.

> Para compilar de novo sem mudar nada: em **Actions → Gerar APK**, clique em **Run workflow** e confirme no botão verde.

### Caminho B: criar um repositório só para o app

Use este caminho se quiser o app num repositório separado.

**1. Crie o repositório**

1. Em **github.com**, clique no **+** (canto superior direito) e depois em **New repository**.
2. Em *Repository name*, digite `painel-social-media`.
3. Deixe como **Private** (só você vê) e clique em **Create repository**.

**2. Envie os arquivos pelo terminal do Linux Mint**

Use o terminal porque o envio pelo navegador às vezes pula a pasta oculta `.github`, que é a que manda o GitHub compilar o app.

Abra o **Terminal** (menu → Terminal) e rode um comando por vez. Troque `SEU-USUARIO` pelo seu nome de usuário do GitHub:

```bash
sudo apt install git                     # instala o git (só na primeira vez)
cd ~/Downloads/painel-social-media       # entre na pasta do projeto (ajuste o caminho se for outro)
git init
git add .
git commit -m "Primeira versão do Painel Social Media"
git branch -M main
git remote add origin https://github.com/SEU-USUARIO/painel-social-media.git
git push -u origin main
```

Quando o terminal pedir a senha, **a senha normal do GitHub não funciona**. Você precisa de um *token*:
GitHub → sua foto → **Settings** → **Developer settings** → **Personal access tokens** → **Tokens (classic)** → **Generate new token (classic)**. Marque a opção **repo** e a opção **workflow**, gere o token e cole no lugar da senha. Guarde o token, porque ele só aparece uma vez.

> O git apenas envia os arquivos. Quem compila é o GitHub, então o seu PC não fica pesado.

**3. Baixe o APK**

Siga os passos 2 a 5 do Caminho A. O workflow `.github/workflows/build.yml` roda sozinho a cada `git push`.

---

### Instalar no celular (Samsung Galaxy A54)

1. **Leve o APK para o celular.** Você pode abrir o GitHub no navegador do próprio celular, já logado, e baixar o artefato direto. Também pode baixar no PC e mandar o `.zip` para você mesmo pelo WhatsApp/Telegram ou copiar pelo cabo USB.
2. Abra o app **Meus Arquivos** da Samsung, vá em **Downloads** e toque no arquivo `.zip`. Escolha **Extrair**. Vai aparecer o arquivo `app-debug.apk`.
3. Toque no `app-debug.apk`.
4. Na primeira vez, o Android avisa que não pode instalar apps desconhecidos. Toque em **Configurações**, ligue **Permitir desta fonte** e volte.
5. Toque em **Instalar**. Se aparecer um aviso do **Play Protect**, toque em **Mais detalhes** e depois em **Instalar mesmo assim**. O aviso aparece porque o app não veio da Play Store. O app é seu.
6. Abra o **Painel Social Media**. Quando ele pedir permissão para **notificações**, toque em **Permitir**. É ela que libera os lembretes de domingo e dos dias de post.

**Para atualizar o app depois**, gere um novo APK e instale por cima, do mesmo jeito. Os dados continuam lá, porque todos os APKs usam a mesma assinatura (arquivo `app/debug.keystore`).

> **Dica do Samsung:** para os lembretes chegarem na hora, vá em Configurações → Aplicativos → Painel Social Media → Bateria e escolha **Sem restrições**.

---

## Como o app calcula

| Item | Regra |
|---|---|
| Faturamento | Soma do "valor que recebo" dos clientes **ativos e pagantes**. Grátis, pausados e encerrados não entram. |
| Verba de anúncios | Os R$ 150/mês que o cliente paga direto à Meta via Pix **não entram** no faturamento. |
| Ferramentas | Soma dos custos da lista em Ajustes (padrão: R$ 134,89). |
| Lucro do mês | Faturamento − ferramentas. |
| Ganho por hora | Lucro ÷ horas estimadas dos clientes ativos (Posts = 8 h, Posts + Anúncios = 10 h, grátis = 8 h). |
| Mês grátis | Aviso ao completar 30 dias e alerta quando houver mais de 3 ao mesmo tempo. O botão "Cliente aceitou" passa o cliente para o 1º mês com desconto (R$ 199). |
| 1º mês com desconto | Depois de 30 dias, o app avisa e oferece um botão para voltar a R$ 249. |

### Agenda

| Dia | O que fazer |
|---|---|
| Terças | Post: apresentação do negócio → dica útil → equipe ou dono → pergunta ou enquete |
| Sextas | Post: produto/serviço principal → promoção ou oferta → produto em destaque → convite para o fim de semana |
| Quarta da 2ª semana | Reels de bastidores |
| Quarta da 4ª semana | Reels do produto sendo feito ou usado |
| Domingos | Produção: fazer e agendar os posts da semana |

Horário sugerido para publicar: **11h–13h ou 18h–21h**.

---

## Backup

Em **Ajustes → Exportar backup (JSON)** você escolhe onde salvar o arquivo. Pode ser o Google Drive, por exemplo.
Faça um backup de vez em quando. Se trocar de celular, instale o app no novo e use **Importar backup**.

**Exportar clientes (CSV)** gera uma planilha que abre no Excel e no Google Planilhas.

---

## Para quem programa

```bash
./gradlew testDebugUnitTest   # testes das regras (cálculos, agenda, formato, backup)
./gradlew assembleDebug       # APK em app/build/outputs/apk/debug/app-debug.apk
```

Estrutura de `app/src/main/java/br/com/painelsocialmedia/`:

```
data/           Room (entidades, DAOs, banco), DataStore (ajustes), cálculos, agenda, backup/CSV
viewmodel/      um ViewModel por tela + fábrica
ui/             tema, navegação, componentes e as telas
notificacoes/   lembretes (AlarmManager + BroadcastReceiver) e reagendamento após reiniciar
util/           formatação em reais/datas e link do WhatsApp
```
