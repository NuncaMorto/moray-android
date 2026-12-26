# Pesquisa de Mercado, Benchmark de UX e Guia de Design Material 3 Expressive para App Nativo Android de To-Do

> **Projeto:** App Nativo Android de Gerenciamento de Tarefas (*Kotlin + Jetpack Compose + Material 3 Expressive*)  
> **Posicionamento Alvo:** *Simples na superfície, poderoso sob demanda* — significativamente mais capaz e estruturado que o **Google Keep / Google Tasks**, mas leve, imediato e sem a fricção/peso cognitivo do **Notion / ClickUp**.  
> **Escopo:** Benchmark profundo de **14 apps de To-Do** (Google Play Store & Apple App Store) + Deep-dive técnico e visual em **Material 3 Expressive (M3E)** + Estudo de casos de **apps reais com M3E** + Playbook prático com **snippets Kotlin/Jetpack Compose** + Blueprint de produto e arquitetura Android.

---

## Sumário Navegável

1. [Panorama do Mercado (2025–2026) & O "Sweet Spot" de Posicionamento](#1-panorama-do-mercado-20252026--o-sweet-spot-de-posicionamento)
2. [Matriz Comparativa Geral (14 Apps × 16 Dimensões)](#2-matriz-comparativa-geral-14-apps--16-dimensões)
3. [Análise Profunda App por App (Prós, Contras, Reviews Reais & Monetização)](#3-análise-profunda-app-por-app-prós-contras-reviews-reais--monetização)
   - [Grupo A — Líderes Mainstream Cross-Platform](#grupo-a--líderes-mainstream-cross-platform)
     - [3.1 Todoist](#31-todoist)
     - [3.2 TickTick](#32-ticktick)
     - [3.3 Microsoft To Do](#33-microsoft-to-do)
     - [3.4 Google Tasks](#34-google-tasks)
     - [3.5 Any.do](#35-anydo)
   - [Grupo B — Padrão-Ouro de UX & Design (App Store / Cross-Platform)](#grupo-b--padrão-ouro-de-ux--design-app-store--cross-platform)
     - [3.6 Things 3](#36-things-3)
     - [3.7 Apple Reminders](#37-apple-reminders)
     - [3.8 Structured](#38-structured)
   - [Grupo C — Design Moderno & O Limite do Bloat](#grupo-c--design-moderno--o-limite-do-bloat)
     - [3.9 Superlist](#39-superlist)
     - [3.10 Notion & ClickUp (Como Apps de To-Do Mobile)](#310-notion--clickup-como-apps-de-to-do-mobile)
   - [Grupo D — Neurodivergência (TDAH), Gamificação & Android Open-Source](#grupo-d--neurodivergência-tdah-gamificação--android-open-source)
     - [3.11 Tiimo](#311-tiimo)
     - [3.12 Finch](#312-finch)
     - [3.13 Habitica](#313-habitica)
     - [3.14 Tasks.org](#314-tasksorg)
4. [Síntese Crítica: Os 12 Maiores Pecados dos Apps Atuais & Lacunas de Ouro no Android](#4-síntese-crítica-os-12-maiores-pecados-dos-apps-atuais--lacunas-de-ouro-no-android)
5. [Deep-Dive em Material 3 Expressive (M3E): Física, Morfologia, Tipografia & Componentes](#5-deep-dive-em-material-3-expressive-m3e-física-morfologia-tipografia--componentes)
6. [Estudo de Casos: Apps Reais que Usam Material 3 Expressive](#6-estudo-de-casos-apps-reais-que-usam-material-3-expressive)
7. [Playbook de UX & Micro-Interações M3E para o Seu App de To-Do (Com Snippets Kotlin/Compose)](#7-playbook-de-ux--micro-interações-m3e-para-o-seu-app-de-to-do-com-snippets-kotlincompose)
8. [Arquitetura de Produto, "Simples mas Poderoso", Roadmap & Monetização Ética](#8-arquitetura-de-produto-simples-mas-poderoso-roadmap--monetização-ética)
9. [Stack Técnica Nativa Android Recomendada & Guia de Performance](#9-stack-técnica-nativa-android-recomendada--guia-de-performance)

---

## 1. Panorama do Mercado (2025–2026) & O "Sweet Spot" de Posicionamento

O mercado de aplicativos de To-Do na Google Play Store e na Apple App Store vive, entre 2025 e 2026, uma **polarização clara que cria uma oportunidade gigantesca para um app nativo Android bem executado**:

1. **Extremo 1 — Minimalistas "rasos demais" (Google Tasks, Google Keep, Microsoft To Do):** são rápidos e gratuitos, mas falham assim que o usuário precisa de filtros inteligentes, prioridades claras, subtarefas organizadas, recorrência flexível, planejamento diário estruturado ou boa gestão de projetos.
2. **Extremo 2 — Suítes pesadas ou hiperinfladas (Notion, ClickUp, TickTick sobrecarregado):** oferecem poder enorme, mas punem o uso cotidiano no celular com *cold start* lento, menus labirínticos, excesso de configurações visíveis e fadiga de manutenção ("você passa mais tempo organizando o app do que fazendo as tarefas").
3. **Extremo 3 — Excelência de UX presa na Apple (Things 3, Apple Reminders):** no iOS/macOS, **Things 3** é tratado quase como obra de arte em micro-interações, hierarquia limpa e prazer tátil; **Apple Reminders** evoluiu drasticamente (seções, colunas Kanban, listas de compras automáticas, alarmes urgentes). **No Android, existe uma lacuna histórica de um app nativo com esse mesmo nível de refinamento visual, fluidez física e arquitetura limpa.**
4. **Fadiga de Assinaturas e Paywalls Agressivos (2025–2026):** com os aumentos recentes — Todoist subindo o Pro para **US$ 60/ano** em dez/2025 (mantendo lembretes customizados pagos) e TickTick unificando o Premium em **US$ 49,99/ano**, além de apps como Structured e Any.do travando funções básicas cedo —, usuários Android estão cada vez mais frustrados com apps que cobram caro por funções essenciais (como lembretes confiáveis ou tarefas recorrentes).

### Onde o Seu App Se Posiciona (O "Sweet Spot")

```mermaid
quadrantChart
    title Mapa de Posicionamento - Simplicidade vs Poder Funcional
    x-axis Friccao Alta --> Captura Instantanea
    y-axis Funcionalidades Basicas --> Poderoso e Estruturado
    quadrant-1 ZONA ALVO (Sweet Spot)
    quadrant-2 Power Tools Pesadas
    quadrant-3 Nicho Visual Especifico
    quadrant-4 Checklists Simples
    SEU APP: [0.86, 0.78]
    Things 3: [0.85, 0.72]
    Todoist: [0.80, 0.76]
    TickTick: [0.58, 0.88]
    Apple Reminders: [0.78, 0.56]
    Microsoft To Do: [0.74, 0.42]
    Google Tasks: [0.84, 0.25]
    Google Keep: [0.88, 0.18]
    Any.do: [0.62, 0.48]
    Superlist: [0.68, 0.62]
    Structured: [0.66, 0.45]
    Tiimo: [0.60, 0.44]
    Finch: [0.72, 0.30]
    Habitica: [0.35, 0.52]
    Tasks.org: [0.46, 0.82]
    Notion: [0.22, 0.94]
    ClickUp: [0.15, 0.96]
```

**Definição do princípio central do seu app — *Progressive Disclosure* (Revelação Progressiva):**
- **Camada 1 (90% do tempo — simplicidade absoluta):** abrir o app em < 300 ms, ver o que importa **Hoje**, capturar uma tarefa em 2 segundos (com reconhecimento natural de data/hora/tag ou botões rápidos táteis), concluir com uma animação M3 Expressive satisfatória e seguir a vida.
- **Camada 2 (10% do tempo — poder sob demanda):** quando o usuário toca para expandir ou ativa recursos opcionais, descobre projetos com seções/subtarefas, distinção entre **Quando fazer (Agendamento)** e **Prazo final (Deadline)**, filtros inteligentes, recorrência avançada, modo Foco/Pomodoro nativo opcional, anexos/notas em Markdown leve e lembretes Android ultra-confiáveis com soneca inteligente.
- **Zero obrigação de configuração:** se o usuário nunca tocar em tags, prioridades ou Pomodoro, a interface continua limpa, arejada e impecável.

---

## 2. Matriz Comparativa Geral (14 Apps × 16 Dimensões)

> **Legenda rápida:** 🟢 Excelente / Destaque de mercado · 🟡 Bom / Mediano ou parcial · 🔴 Fraco / Ausente / Ponto de dor · 🔒 Bloqueado em plano pago.

| App | Plataformas | Captura Rápida & NLP | Hierarquia (Projetos/Subtarefas) | Calendário / Timeblocking | Hábitos / Pomodoro | Recorrência | Lembretes & Alarmes | Widgets Android | Offline-First & Sync | UI, Animações & Polimento | Foco / TDAH-Friendly | Colaboração | Privacidade / Dados | Plano Grátis vs. Pago (2025–2026) | Maior Força | Maior Fraqueza |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **1. Todoist** | Android, iOS, Web, Win, Mac, Linux, Watch | 🟢 Melhor NLP do mercado | 🟢 Projetos, seções, subtarefas aninhadas | 🟡 🔒 Visão calendário no Pro | 🔴 Sem nativos | 🟢 Natural e muito flexível | 🔴 🔒 Lembretes custom/local só no Pro | 🟢 Bons, interativos | 🟢 Excelente offline + sync rápido | 🟢 Limpa e funcional, pouco expressiva | 🟡 Neutro | 🟢 Muito boa | 🟡 Cloud proprietária | Grátis (5 proj.) / Pro **US$ 60/ano** | Velocidade de captura (NLP) + filtros | Paywall em lembretes e aumento de preço |
| **2. TickTick** | Android, iOS, Web, Win, Mac, Linux, Watch | 🟢 Bom NLP (quase Todoist) | 🟢 Pastas, listas, seções, subtarefas, Kanban | 🟢 🔒 Calendário nativo forte | 🟢 Pomodoro, ruído branco, Hábitos, Eisenhower | 🟢 Muito completa | 🟢 Alarme constante ("Annoying Alert") | 🟢 Excelentes e variados | 🟡 Bom, mas com queixas esporádicas de sync | 🟡 Densa / poluída se ativar tudo | 🟡 Bom se configurado, mas sobrecarrega | 🟡 Boa para listas simples | 🟡 Cloud (preocupações de privacidade em fóruns) | Grátis (9 listas, 2 lembretes/tarefa) / **US$ 49,99/ano** | Melhor suíte "tudo-em-um" | Interface cheia/bloat e suporte lento |
| **3. Microsoft To Do** | Android, iOS, Web, Win, Mac | 🔴 NLP fraco | 🔴 Apenas Listas + 1 nível de "Etapas" | 🔴 Sem calendário | 🔴 Sem nativos | 🟡 Básica | 🟡 Básicos (sem soneca avançada) | 🟡 Simples e funcionais | 🟡 Bom offline, sync ocasionalmente lento | 🟡 Limpa, porém estagnada visualmente | 🟢 "Meu Dia" reduz ansiedade | 🟡 Compartilhamento básico | 🟡 Ecossistema Microsoft | 🟢 **100% Gratuito** | "Meu Dia" + 100% grátis sem paywall | Falta de evolução, sem tags/filtros reais |
| **4. Google Tasks** | Android, iOS, Sidebar Web (Gmail/Cal) | 🔴 Zero NLP | 🔴 Listas planas + 1 nível de subtarefa | 🟡 Aparece no Google Calendar | 🔴 Sem nativos | 🟡 Simples | 🟡 Básicos via Calendar/Tasks | 🟡 Muito simples | 🟢 Leve e confiável | 🟢 Adotou M3E básico em 2025–2026 | 🟡 Minimalismo extremo | 🔴 Praticamente nula | 🟡 Ecossistema Google | 🟢 **100% Gratuito** | Integração nativa Gmail/Calendar + leveza | Raso demais (sem tags, prioridade, filtros) |
| **5. Any.do** | Android, iOS, Web, Win, Mac, WhatsApp | 🟡 Bom (e captura via WhatsApp) | 🟡 Listas, subtarefas, quadros no Workspace | 🟢 Visão diária integrada ao calendário | 🔴 Sem Pomodoro/hábitos reais | 🟡 🔒 Recorrência avançada paga | 🟡 Básicos grátis; local 🔒 | 🟡 Bons | 🟡 Regular | 🟡 Bonita, mas poluída por upsells | 🟡 "Moment" ajuda na revisão matinal | 🟢 Boa para família/compras | 🟡 Cloud proprietária | Grátis restrito / **~US$ 60–96/ano** | "Any.do Moment" + integração WhatsApp | Upsells agressivos e preço alto |
| **6. Things 3** | **Só Apple** (iOS, iPadOS, macOS, watchOS) | 🟢 Rápida, Magic Plus Button, ótimo parser de datas | 🟢 Áreas → Projetos → Cabeçalhos → Tarefas → Checklist | 🟡 Mostra eventos do calendário no topo | 🔴 Sem nativos | 🟢 Excelente (When vs. Deadline!) | 🟡 Simples, confiáveis no iOS | 🔴 N/A (sem Android) | 🟢 Sync Things Cloud ultrarrápido | 🟢 **Referência mundial** em UX/animação | 🟢 Calma visual exemplar | 🔴 Zero colaboração | 🟢 Privacidade forte (sem ads/trackers) | Compra única cara (~US$ 80 total p/ todas telas) | UX impecável, *When vs. Deadline*, Magic Plus | Sem Android/Web, sem colaboração, sem Things 4 |
| **7. Apple Reminders** | **Só Apple** (+ iCloud Web básico) | 🟢 Siri + captura nativa rápida | 🟢 Pastas, Listas, Seções, Colunas Kanban, Smart Lists | 🟡 Integração com Apple Calendar | 🔴 Sem nativos | 🟢 Completa | 🟢 **Urgent alarms** (fura modo silencioso) + geofencing | 🔴 N/A (sem Android) | 🟢 iCloud nativo | 🟢 Nativa iOS polida | 🟡 Boa, mas acumula badges vermelhos | 🟢 Excelente p/ família | 🟢 Privacidade Apple | 🟢 **100% Gratuito** (no hardware Apple) | Smart Lists + compras auto-agrupadas + geofencing | Preso no ecossistema Apple; falta *When vs. Deadline* |
| **8. Structured** | iOS, Android, macOS, Web | 🟡 Bom + AI brain-dump 🔒 | 🔴 Apenas tarefas diárias + subtarefas | 🟢 **Timeline visual hora-a-hora** | 🟡 Timer visual por bloco | 🟡 🔒 Bloqueada no grátis | 🟡 Custom 🔒 | 🟢 Bom widget de timeline | 🟡 Sync ok (melhor no iOS) | 🟢 Visual super limpo e amigável | 🟢 Excelente contra *time blindness* | 🔴 Sem colaboração | 🟡 Cloud | Grátis limitado / **~US$ 20/ano** ou Lifetime alto | Timeline visual intuitiva + baixo atrito | Não serve para backlog/projetos; replanejar cansa |
| **9. Superlist** | Android, iOS, macOS, Web | 🟡 Rápida + voz/AI 🔒 | 🟢 Híbrido: listas + documentos/notas ricas | 🟡 Integrações (GCal, Slack, Linear) | 🔴 Sem nativos | 🟡 Boa | 🟡 Básicos | 🟡 Básicos | 🟡 Bom | 🟢 Visual expressivo, lúdico e moderno | 🟡 Bom, mas "solto" demais p/ alguns | 🟢 Excelente (tempo real + convidados) | 🟡 Cloud | Grátis (5 listas) / Basic **US$ 60/ano** / AI **US$ 204/ano** | Mistura elegante de tarefas + notas + design moderno | Limite duro de 5 listas no grátis; IA cara |
| **10. Notion & ClickUp** | Android, iOS, Web, Desktop | 🔴 Lento (*cold start* / vários toques) | 🟢 Infinita (bancos de dados, relações, campos) | 🟢 Completo (no desktop) | 🟡 Via templates/plugins | 🟡 Trabalhosa no Notion / boa no ClickUp | 🔴 Queixas graves de atraso/bugs no Android | 🔴 Pesados ou limitados | 🔴 **Offline mobile fraco/instável** | 🔴 Pesado, lag/flicker no mobile | 🔴 Alta sobrecarga cognitiva | 🟢 Excelente para equipes | 🟡 Cloud corporativa | Freemium / **US$ 8–12+/mês** | Poder e personalização quase infinitos | Bloat extremo e lentidão para captura mobile |
| **11. Tiimo** | Android, iOS, Watch, Web 🔒 | 🟡 Visual + AI Co-planner 🔒 | 🔴 Rotinas/blocos diários + checklists | 🟢 Timeline visual + sync 🔒 | 🟢 Timers visuais circulares | 🟢 Foco em rotinas diárias | 🟢 Lembretes gentis e visuais | 🟡 Melhor no iOS que no Android | 🟡 Algumas queixas de lag no Android | 🟢 Acolhedora, cores suaves, ícones | 🟢 **Padrão-ouro para TDAH/autismo** | 🔴 Pessoal | 🟡 Cloud | Grátis básico / **~US$ 48–54/ano** | Reduz fadiga de decisão e *time blindness* | Paywall em sync de calendário; Android atrás do iOS |
| **12. Finch** | Android, iOS | 🟡 Focado em metas diárias simples | 🔴 Metas agrupadas por jornada (sem projetos complexos) | 🔴 Sem calendário | 🟢 Autocuidado, respiração, foco, humor | 🟢 Foco em hábitos diários | 🟡 Gentis | 🟢 Muito fofos (pet na home) | 🟢 Bom offline local | 🟢 Ilustrativa, acolhedora, micro-recompensas | 🟢 **Zero culpa** (*shame-free*) | 🟡 "Tree Town" social leve | 🟢 Sem anúncios; dados locais/backup | Grátis generoso / Plus **~US$ 69,99/ano** | Retenção emocional sem punir falhas | Não substitui um gerenciador de tarefas sério |
| **13. Habitica** | Android, iOS, Web | 🔴 Captura burocrática | 🔴 Hábitos / Diárias / Afazeres + checklist | 🔴 Sem calendário | 🟡 Sem Pomodoro nativo | 🟡 Boa p/ "Diárias" | 🟡 Básicos | 🟡 Datados | 🟡 Dependente de sync | 🔴 Retrô 8-bit poluído e visual antigo | 🔴 Punir falhas (dano ao grupo) gera ansiedade | 🟢 Guildas e grupos de RPG | 🟢 Open-source | Grátis completo / opcional **~US$ 48/ano** | Gamificação profunda + responsabilidade social | UI poluída e punição que gera desistência |
| **14. Tasks.org** | **Android nativo** (Play Store / F-Droid) | 🟡 Rápida, sem NLP sofisticado | 🟢 Listas, tags, subtarefas infinitas, filtros SQL-like | 🟡 Integração CalDAV | 🔴 Sem nativos | 🟢 **Regra RFC 5545 completa** | 🟢 **Melhor sistema de alarmes/snooze Android** | 🟢 Altamente configuráveis | 🟢 **100% Offline-first** + CalDAV/DAVx5 | 🟡 Utilitária / Material clássico sem charme | 🔴 Curva técnica alta | 🟢 **FOSS / Privacidade máxima** | Grátis (FOSS) / Doação ou tiers baratos | Confiabilidade Android, offline, privacidade e alarmes | Aparência utilitária/técnica demais |

---

## 3. Análise Profunda App por App (Prós, Contras, Reviews Reais & Monetização)

### Grupo A — Líderes Mainstream Cross-Platform

#### 3.1 Todoist
* **Posicionamento & Percepção:** O padrão da indústria em gerenciamento de tarefas multiplataforma (50M+ downloads na Play Store, nota consistente ~4.6–4.7★). Referência absoluta para quem valoriza velocidade de entrada de dados.
* **Modelo de Monetização (2025–2026):**
  * *Beginner (Grátis):* até 5 projetos pessoais ativos, 3 filtros, lembretes básicos/automáticos muito limitados.
  * *Pro:* reajustado em dezembro de 2025 para **US$ 7/mês ou US$ 60/ano** (antes US$ 48/ano) — libera 300 projetos, lembretes customizados e por localização, visão de calendário, durações e ferramentas de IA.
* **Pontos Positivos:**
  * **Processamento de Linguagem Natural (NLP) imbatível:** digitar `"Pagar boleto todo dia 10 às 9h #Finanças p1"` destaca cada token em tempo real e preenche recorrência, projeto e prioridade sem tirar os dedos do teclado.
  * **Captura quase instantânea:** o *Quick Add* (incluindo atalho na barra de notificações/widget no Android) é referência de zero atrito.
  * **Filtros avançados & etiquetas:** usuários intermediários e avançados conseguem criar painéis sob medida (`(hoje | atrasadas) & p1`).
  * **Confiabilidade offline e sincronização:** funciona muito bem no metrô/avião e sincroniza sem conflitos graves.
  * **Ecossistema vasto:** integrações maduras com Google Calendar, Slack, Gmail, Outlook e automações.
* **Pontos Negativos & Reclamações Reais (Play Store / Reddit):**
  * **Paywall em lembretes customizados:** é disparada a reclamação nº 1 em reviews de 1–3 estrelas. Usuários consideram inaceitável um app de tarefas cobrar assinatura anual alta para simplesmente tocar um alerta em hora específica ou por localização.
  * **Aumento de preço em 2025–2026:** o salto para US$ 60/ano gerou ondas de migração de usuários antigos para TickTick, Apple Reminders e apps indie.
  * **Separação fraca entre "Quando vou fazer" e "Prazo final":** até recentemente o Todoist sofria com o "muro de tarefas atrasadas em vermelho" porque a data funcionava ao mesmo tempo como *do-date* e *deadline* (recurso de *Deadlines* só começou a chegar no plano pago).
  * **UI muito conservadora no Android:** limpa, sim, mas fria, genérica e sem personalidade tátil ou animações memoráveis.
* **Lição para o Seu App:**
  * **ADOTAR:** NLP instantâneo com destaque visual dos tokens enquanto digita + *Quick Add* ultrarrápido + sistema limpo de prioridades e filtros.
  * **EVITAR:** Nunca trancar lembretes básicos/customizados atrás de paywall; nunca misturar data de execução com prazo fatal gerando culpa visual.

---

#### 3.2 TickTick
* **Posicionamento & Percepção:** O "canivete suíço" da produtividade. A alternativa favorita de power-users no Android que acham o Todoist caro ou limitado demais.
* **Modelo de Monetização (2025–2026):**
  * *Grátis:* até 9 listas, 99 tarefas por lista, 2 lembretes por tarefa, Pomodoro básico, até 3 hábitos.
  * *Premium:* unificado em **US$ 49,99/ano (ou US$ 4,99/mês)** (com usuários antigos reclamando do aumento frente aos antigos US$ 27,99–35,99/ano). Libera visão completa de calendário, listas/hábitos ilimitados, lembretes constantes e temas.
* **Pontos Positivos:**
  * **Tudo em um só lugar:** tarefas + visão de calendário + **Timer Pomodoro com ruído branco** + **Rastreador de Hábitos** + **Matriz de Eisenhower** + notas rápidas.
  * **Lembretes no Android são muito bons:** inclui o famoso *"Annoying Alert"* (alerta persistente que insiste até você agir) e soneca personalizável.
  * **Widgets Android excelentes:** variedade enorme (lista, calendário mensal, semana, hábitos, Pomodoro, botão de captura).
  * **Plano gratuito bem mais honesto que o Todoist** para testar o fluxo real (inclui lembretes!).
* **Pontos Negativos & Reclamações Reais (Play Store / Reddit):**
  * **Sobrecarga visual e "feature bloat":** se o usuário não desliga manualmente abas nas configurações, o app vira uma cabine de avião — menus cheios, ícones pequenos demais e confusão entre o que é Tarefa, Nota e Hábito.
  * **Polimento de design inconsistente:** parece um híbrido de padrões Android antigos com telas mais novas; animações são meramente funcionais e às vezes secas.
  * **Glitches ocasionais de sincronização e suporte lento:** reclamações recorrentes na Play Store sobre tarefas concluídas voltando em outro dispositivo, atrasos esporádicos de notificação em certas OEMs (Samsung/Xiaomi) e respostas lentas de suporte.
  * **Dúvidas de privacidade:** discussões frequentes em comunidades Android sobre jurisdição dos servidores e falta de criptografia E2E.
* **Lição para o Seu App:**
  * **ADOTAR:** Lembrete persistente opcional (*Alarme Urgente*), widgets Android ricos e um **Modo Foco / Pomodoro nativo opcional** (escondido com elegância até o usuário precisar — exatamente o conceito de *progressive disclosure*).
  * **EVITAR:** Entupir a barra inferior com 5–6 módulos simultâneos por padrão (Hábitos + Eisenhower + Calendário + Notas + Foco). Deixe módulos extras ativáveis sob demanda!

---

#### 3.3 Microsoft To Do
* **Posicionamento & Percepção:** Sucessor espiritual do lendário *Wunderlist*. Referência para quem busca simplicidade absoluta, zero custos e integração com Windows/Outlook.
* **Modelo de Monetização:** **100% gratuito** (mantido pela Microsoft dentro do ecossistema M365).
* **Pontos Positivos:**
  * **Recurso "Meu Dia" (*My Day*):** genial psicologicamente. Toda manhã a tela "Meu Dia" acorda limpa e o app sugere tarefas pendentes/vencidas através de uma lâmpada discreta. Isso elimina a paralisia de abrir o app e ver 47 itens vermelhos atrasados.
  * **Zero paywalls e zero anúncios:** experiência respeitosa e sem interrupções comerciais.
  * **Micro-recompensa sonora:** o "ding" ao concluir uma tarefa (herança do Wunderlist) ainda é adorado pelos usuários.
  * **Integração com Outlook/Planner:** emails sinalizados viram tarefas automaticamente.
* **Pontos Negativos & Reclamações Reais (Play Store / Reddit):**
  * **Sensação de abandono / estagnação:** há anos recebe pouquíssimas melhorias reais de produto; a UI no Android parou no tempo.
  * **Estrutura rasa demais:** sem tags reais (apenas `#texto` manual sem gerenciamento bom), sem filtros combinados, apenas 1 nível de "Etapas" (sem data individual por subtarefa!), sem prioridades além de uma estrela binária ("Importante").
  * **NLP muito fraco:** digitar datas ou recorrências em texto livre frequentemente falha, especialmente em português.
  * **Sincronização inconsistente** em contas corporativas/transição para o novo Microsoft Planner.
* **Lição para o Seu App:**
  * **ADOTAR:** O conceito de **"Planejamento Diário Limpo" (tipo Meu Dia)** com sugestões inteligentes de tarefas pendentes + feedback sonoro/háptico sutil e prazeroso ao completar.
  * **EVITAR:** Estagnar em estrutura rasa (1 estrela + 1 nível de etapa sem metadados). Permita subtarefas reais, prioridades graduadas e filtros!

---

#### 3.4 Google Tasks
* **Posicionamento & Percepção:** O bloco de notas de tarefas embutido no Google Workspace (Gmail, Calendar, Docs).
* **Modelo de Monetização:** **100% gratuito**.
* **Pontos Positivos:**
  * **Zero curva de aprendizado:** qualquer pessoa abre e usa em 5 segundos.
  * **Leveza extrema:** abre instantaneamente, consome quase zero bateria e ocupa pouco espaço.
  * **Integração nativa no Google Calendar e Gmail:** transformar um email em tarefa com link de volta ao email é ótimo.
  * **Adoção recente de Material 3 Expressive (2025–2026):** tela de detalhes com contêineres agrupados bem definidos e ação "Marcar como concluída" destacada em pílula separada.
* **Pontos Negativos & Reclamações Reais (Play Store / Reddit):**
  * **Funcionalidades minimalistas até demais (parecido com o limite do Google Keep):** não tem tags, não tem níveis de prioridade (apenas "com estrela"), não tem filtros personalizados, não tem projetos com seções, não tem anexos nem colaboração real.
  * **Subtarefas limitadas e difíceis de gerir** (não permitem datas/lembretes independentes com fluidez).
  * **Problemas de contraste no modo escuro** apontados após alguns ajustes visuais na integração com o Google Calendar.
* **Lição para o Seu App:**
  * **ADOTAR:** A leveza de abertura, a clareza da tela de detalhes em contêineres M3E e a zero fricção para tarefas simples.
  * **EVITAR:** A pobreza estrutural — o usuário precisa conseguir escalar de uma lista de compras simples para um projeto pessoal de 20 tarefas sem ter que trocar de aplicativo.

---

#### 3.5 Any.do
* **Posicionamento & Percepção:** Focado em vida pessoal, rotina familiar, listas de compras e planejamento diário visual.
* **Modelo de Monetização (2025–2026):** Freemium bastante restritivo; planos pagos entre **US$ 4,99 e US$ 7,99/mês (anual)** ou até **US$ 9,99/mês** dependendo do tier (Premium / Family / Workspace).
* **Pontos Positivos:**
  * **"Any.do Moment":** ritual guiado toda manhã que apresenta suas tarefas uma a uma para você decidir rápido: *Hoje, Mais tarde, Concluir ou Excluir*. Excelente mecânica de triagem.
  * **Captura via WhatsApp:** diferencial prático muito popular no Brasil e na América Latina.
  * **Listas de supermercado inteligentes:** categoriza itens automaticamente por corredor (Laticínios, Hortifrúti, Padaria).
  * **Integração visual com calendário** na tela diária.
* **Pontos Negativos & Reclamações Reais (Play Store / Reddit):**
  * **Upsells extremamente agressivos:** pop-ups constantes empurrando assinatura e tela inicial com cara "vendedora" são o maior motivo de notas 1★ na Play Store.
  * **Custo-benefício ruim:** mais caro que TickTick e equivalente ao Todoist, entregando menos poder organizacional.
  * **Fricção na versão grátis:** recorrências avançadas, lembretes por localização e temas ficam bloqueados muito rápido.
* **Lição para o Seu App:**
  * **ADOTAR:** O ritual de **Triagem Diária rápida** (decidir em 30 segundos o que fica para hoje vs. reagendar) e templates úteis (como lista de compras categorizada opcional).
  * **EVITAR:** Qualquer padrão de *dark pattern* ou pop-up agressivo de assinatura interrompendo o usuário no meio da criação de uma tarefa.

---

### Grupo B — Padrão-Ouro de UX & Design (App Store / Cross-Platform)

#### 3.6 Things 3 (Cultured Code)
* **Posicionamento & Percepção:** O **padrão-ouro absoluto de design e micro-interação** entre todos os apps de tarefas do mundo (vencedor múltiplo do Apple Design Award). É o app que os usuários Android mais invejam do ecossistema Apple — e a maior inspiração direta para a proposta *"simples na superfície, poderoso por dentro"*.
* **Modelo de Monetização:** Compra única por plataforma (sem assinatura, sem teste grátis): iPhone/Watch **~US$ 9,99**, iPad **~US$ 19,99**, Mac **~US$ 49,99** (~US$ 80 para o conjunto completo).
* **Pontos Positivos:**
  * **Hierarquia GTD impecável e natural:** `Áreas` (Vida, Trabalho) → `Projetos` (com anel de progresso circular tipo torta!) → `Cabeçalhos` (Seções dentro do projeto) → `Tarefas` → `Checklists` (subetapas rápidas). Nunca parece pesado.
  * **Separação brilhante entre *When* (Quando pretendo fazer) e *Deadline* (Prazo real):** você pode agendar "Estudar para prova" para *Hoje*, mas o *Deadline* é *Sexta-feira*. Se não fizer hoje, ela não explode em vermelho falso — só avisa quando o prazo real está chegando.
  * **Separação *Hoje* vs. *Esta Noite* (*This Evening*):** reduz a poluição mental dividindo o dia em dois blocos calmos.
  * **Magic Plus Button:** o botão `+` flutuante pode ser tocado normalmente **ou arrastado diretamente para qualquer posição exata da lista** para criar a tarefa já naquele ponto (ou arrastado para a esquerda para enviar à Inbox).
  * **Micro-interações táteis:** expansão inline do card de tarefa, seletores de data super rápidos, animações físicas suaves, tipografia limpa com muito espaço em branco (*whitespace*) e zero poluição.
* **Pontos Negativos & Reclamações Reais (App Store / Reddit):**
  * **Exclusivo Apple (sem Android, Windows ou Web):** quem usa Android ou PC no trabalho fica completamente de fora.
  * **Sem colaboração nem anexos ricos:** é estritamente individual e focado em texto puro.
  * **Custo de entrada alto sem trial** e sensação de evolução lenta (anos sem um "Things 4").
  * **Sem lembretes por localização** e sem visão de calendário completa (apenas lê eventos do calendário no topo da tela Hoje).
* **Lição para o Seu App:**
  * **ADOTAR:** **Quase toda a filosofia de arquitetura de informação!** `Áreas → Projetos (com progresso visual) → Seções → Tarefas → Subtarefas`, separação **`Agendado (Quando)` vs. `Prazo (Deadline)`**, bloco **`Hoje / Mais Tarde (Noite)`**, expansão fluida de card (*Shared Element / Inline Morph*) e o prazer tátil de um **FAB expressivo com gestos**.
  * **SUPERAR NO ANDROID:** Trazer essa calma e excelência de UX para o **Android nativo com Material 3 Expressive**, adicionando o que o Things 3 peca em não ter: lembretes avançados Android, widgets interativos Glance, modo Foco/Pomodoro opcional e anexos leves.

---

#### 3.7 Apple Reminders
* **Posicionamento & Percepção:** Deixou de ser "um app bobinho pré-instalado" para se tornar um concorrente feroz que matou parte da demanda de apps pagos no iOS.
* **Modelo de Monetização:** **100% gratuito** (nativo no iOS/iPadOS/macOS).
* **Pontos Positivos:**
  * **Listas Inteligentes (*Smart Lists*) poderosas:** filtros combináveis por tag, data, prioridade, lista e sinalização, com visual nativo limpo.
  * **Seções e Visão em Colunas (Kanban leve):** alternar uma lista comum para colunas com 1 toque sem precisar de um Trello/Notion.
  * **Listas de Compras com auto-categorização local:** você adiciona "leite" e "maçã" e ele separa automaticamente em *Laticínios* e *Frutas/Verduras*.
  * **Lembretes "Urgentes" (Alarme persistente) + Geofencing + "Ao enviar mensagem":** um lembrete urgente fura o modo silencioso como um despertador real; geofencing dispara ao chegar/sair de casa ou do trabalho.
  * **Compartilhamento familiar sem fricção.**
* **Pontos Negativos & Reclamações Reais:**
  * **Parede de badges vermelhos:** para quem tem 50+ tarefas ou projetos longos, o visual começa a ficar ansioso e poluído.
  * **Falta separação *Quando* vs. *Prazo*:** menos elegante que o Things 3 para projetos médios.
  * **Preso ao ecossistema Apple.**
* **Lição para o Seu App:**
  * **ADOTAR:** **Smart Lists (Filtros salvos fáceis de criar)**, opção de alternar um projeto entre **Lista e Colunas (Kanban leve)**, e o **Alarme Urgente** (no Android, usando `AlarmManager` + canal de notificação de alta prioridade/full-screen intent opcional).
  * **EVITAR:** Badges vermelhos agressivos gritando culpa na tela inteira.

---

#### 3.8 Structured
* **Posicionamento & Percepção:** O fenômeno visual de *time-blocking* diário na App Store, agora também presente no Android e Web. Extremamente popular no TikTok/YouTube de produtividade e entre pessoas com TDAH.
* **Modelo de Monetização (2025–2026):** Freemium bem enxuto no grátis; **Pro ~US$ 19,99/ano** (ou planos mensais de US$ 3–10) ou compra **Lifetime** (que subiu ao longo dos anos para faixa de ~US$ 64,99–99,99).
* **Pontos Positivos:**
  * **Linha do tempo visual hora-a-hora impecável:** transforma tarefas em blocos proporcionais ao tempo de duração, mostrando claramente os "espaços vazios" entre compromissos (combate direto à *time blindness*).
  * **Visual amigável, colorido e humano:** ícones fofos, cantos bem arredondados e hierarquia super legível.
  * **Inbox separada + assistente de IA** para quebrar um despejo mental em blocos no dia.
* **Pontos Negativos & Reclamações Reais (Play Store / App Store):**
  * **Paywall pesado no básico:** **tarefas recorrentes** e importação de calendário são pagas — principal queixa na Play Store.
  * **Péssimo para gerenciar projetos/backlog longo:** é um planejador de dia, não um gerenciador de projetos.
  * **Efeito dominó quando o dia foge do plano:** se uma reunião atrasa 30 minutos, ficar arrastando manualmente 8 blocos de horário vira um trabalho chato.
  * **Paridade Android inferior ao iOS:** usuários Android reclamam que novidades e polimento chegam primeiro no iOS.
* **Lição para o Seu App:**
  * **ADOTAR:** **Duração estimada opcional por tarefa** (ex.: `30 min`) + opção de alternar a tela "Hoje" entre **Lista clássica** e **Timeline visual do dia** (para quem quer enxergar o tempo fluindo sem ser obrigado a fazer *time-blocking* rígido).
  * **EVITAR:** Trancar recorrência no plano pago ou obrigar o usuário a colocar horário em toda tarefa.

---

### Grupo C — Design Moderno & O Limite do Bloat

#### 3.9 Superlist
* **Posicionamento & Percepção:** Criado pelos fundadores originais do *Wunderlist*, aposta numa fusão moderna e expressiva entre **listas de tarefas** e **documentos/notas ricas** (estilo mini-Notion focado em listas).
* **Modelo de Monetização (2025–2026):** Grátis (limite duro de **5 listas** privadas/compartilhadas); Basic **~US$ 5/mês (anual)**; Super (IA/reuniões) **~US$ 17/mês (anual)**.
* **Pontos Positivos:**
  * **Identidade visual arrojada e expressiva:** cores vibrantes (vermelho-coral, tons terrosos, tipografia bold), animações satisfatórias e sensação de app "feito em 2026", não em 2014.
  * **Híbrido fluido de Notas + Tarefas:** dentro de uma lista ou tarefa você pode misturar parágrafos, imagens, cabeçalhos e checkboxes sem mudar de app.
  * **Captura por voz e colaboração moderna** muito bem resolvidas.
* **Pontos Negativos & Reclamações Reais:**
  * **Limite de 5 listas no plano grátis** sufoca quase imediatamente quem testa o app.
  * **Sensação "solta demais" para checklists ultrarrápidos:** quando você só quer anotar 3 coisas e sair, o editor rico às vezes atrapalha mais do que ajuda.
  * **Plano de IA muito caro (US$ 204/ano)** para uso pessoal.
* **Lição para o Seu App:**
  * **ADOTAR:** **Coragem visual e personalidade expressiva** (que casa perfeitamente com **Material 3 Expressive**) + campo de **Notas com Markdown leve** dentro da tarefa (negrito, links, mini-checklist, código) sem transformar a tela principal num editor de documentos.
  * **EVITAR:** Limite mesquinho de listas no uso gratuito e complexidade de editor de texto invadindo a lista rápida.

---

#### 3.10 Notion & ClickUp (Como Apps de To-Do Mobile)
* **Posicionamento & Percepção:** Gigantes de workspace e gestão de projetos que milhões tentam usar como app de To-Do no celular — e acabam abandonando para captura diária. **Estudo de caso essencial sobre o limite exato que você NÃO quer cruzar.**
* **Pontos Positivos:**
  * **Flexibilidade máxima (Notion):** bancos de dados relacionais, fórmulas, views customizadas, tarefas vivendo ao lado de wikis/diários.
  * **Poder de gestão completo (ClickUp):** dependências, campos personalizados, rastreamento de tempo, múltiplas visões.
* **Pontos Negativos & Reclamações Reais no Android (Play Store / Reddit):**
  * **Lentidão mortal no *Cold Start*:** abrir o ClickUp ou uma página pesada do Notion no Android leva de **3 a 15 segundos** — na fila do mercado ou ao ter uma ideia andando na rua, o usuário simplesmente desiste de anotar.
  * **Fricção extrema de captura:** muitos toques até escolher banco de dados, página, propriedade e salvar.
  * **Modo offline mobile quebrado/frágil:** no ClickUp e Notion Android, editar tarefas sem sinal frequentemente gera perda silenciosa de dados, *flicker* de tela ou erro de persistência.
  * **Notificações bugadas (ClickUp):** queixas recorrentes de alertas atrasados ou textos `"Null"` no Android.
  * **Sobrecarga cognitiva ("Produtividade Performática"):** o usuário gasta horas construindo templates em vez de executar tarefas.
* **Lição para o Seu App:**
  * **NUNCA FAZER:** Abrir mão de **velocidade nativa (< 300 ms)** e **arquitetura 100% offline-first (SQLite/Room local)**. Um app nativo Kotlin + Compose destrói wrappers web/híbridos pesados exatamente em fluidez, toque imediato e confiabilidade offline.

---

### Grupo D — Neurodivergência (TDAH), Gamificação & Android Open-Source

#### 3.11 Tiimo
* **Posicionamento & Percepção:** Referência mundial em planejamento visual inclusivo para pessoas neurodivergentes (TDAH / autismo), premiado por acessibilidade.
* **Modelo de Monetização (2025–2026):** Freemium básico; **Tiimo Pro ~US$ 12–14/mês ou ~US$ 48–54/ano**.
* **Pontos Positivos:**
  * **Combate real à paralisia de decisão e *time blindness*:** mostra claramente o que você deve fazer *agora* com um **timer circular visual** que esvazia suavemente, cores calmas e ícones semânticos.
  * **Quebra de tarefas grandes em micro-passos:** reduz o peso emocional de tarefas intimidadoras (ex.: "Limpar a cozinha" → 4 passos de 5 min).
  * **Linguagem gentil e baixa estimulação agressiva.**
* **Pontos Negativos & Reclamações Reais:**
  * **Sync de calendário e versão Web trancados no Pro** (plano caro para o que entrega fora do nicho visual).
  * **Experiência Android atrás do iOS:** relatos de lags de sincronização e widgets menos flexíveis no Android.
* **Lição para o Seu App:**
  * **ADOTAR:** Um **Modo Foco / "Agora"** opcional que isola **uma única tarefa na tela** com suas subtarefas e um **timer circular ondulado (`CircularWavyProgressIndicator`)** — ótimo para qualquer pessoa procrastinando, não só neurodivergentes!
  * **EVITAR:** Prender o usuário exclusivamente a rotinas cronológicas rígidas.

---

#### 3.12 Finch (Self-Care Pet)
* **Posicionamento & Percepção:** Fenômeno de retenção e avaliações altíssimas (~4.8–4.9★ nas duas lojas). Mistura micro-metas diárias com um passarinho virtual de autocuidado.
* **Modelo de Monetização (2025–2026):** Plano gratuito extremamente generoso e **sem anúncios**; **Finch Plus ~US$ 9,99/mês ou US$ 69,99/ano** (com promoções variáveis).
* **Pontos Positivos:**
  * **Design emocional *shame-free* (zero culpa):** se você falhar um dia, o app não pune você nem quebra sua moral; ele acolhe e incentiva recomeçar.
  * **Micro-recompensas deliciosas:** concluir pequenas tarefas gera feedback imediato, caloroso e viciante no bom sentido.
  * **100% livre de anúncios** no plano grátis — gera confiança e amor genuíno dos usuários.
* **Pontos Negativos & Reclamações Reais:**
  * **Não é um gerenciador de tarefas "sério":** falta estrutura de projetos, datas complexas, filtros e visão de trabalho.
  * **Inconsistência de preços** entre contas/plataformas e excesso de foco em cosméticos pagos para o pet irritam parte da base.
* **Lição para o Seu App:**
  * **ADOTAR:** A **psicologia *shame-free***! Em vez de punir tarefas vencidas com vermelhos gritantes e streaks quebrados, oferecer um botão acolhedor de **"Reagendar vencidas com 1 toque"** + **micro-celebrações expressivas sutis** (ex.: morphing da checkbox em estrela/flor + haptic feedback + resumo positivo do dia concluído).
  * **EVITAR:** Infantilizar a interface ou exigir cuidado com pet para usar uma lista de tarefas.

---

#### 3.13 Habitica
* **Posicionamento & Percepção:** Clássico open-source que gamifica tarefas como um RPG 8-bit (XP, ouro, chefões em grupo).
* **Modelo de Monetização:** Core gratuito; assinatura opcional **~US$ 4,99/mês (~US$ 48/ano)** para gemas/itens cosméticos.
* **Pontos Positivos:**
  * **Separação conceitual inteligente em 3 pilares:** *Hábitos* (ações repetíveis sem prazo), *Diárias* (rotinas fixas) e *Afazeres* (tarefas pontuais).
  * **Responsabilidade social forte** (grupos/quests) e base open-source.
* **Pontos Negativos & Reclamações Reais:**
  * **UI visualmente poluída e datada:** parece um jogo antigo apertado em tela mobile, cansativo para uso diário rápido.
  * **Mecânica punitiva:** esquecer uma "Diária" tira HP do seu grupo inteiro, gerando ansiedade social e levando muitos usuários a abandonar o app de vez.
* **Lição para o Seu App:**
  * **ADOTAR:** Se um dia incluir hábitos/rotinas recorrentes, separá-los visualmente das tarefas pontuais para não poluir a lista de trabalho.
  * **EVITAR:** Gamificação punitiva (perder vida/streak) e poluição visual.

---

#### 3.14 Tasks.org
* **Posicionamento & Percepção:** O campeão Android nativo open-source (FOSS, Play Store e F-Droid), sucessor espiritual do lendário *Astrid Tasks*. Queridinho da comunidade Android hardcore e defensora de privacidade.
* **Modelo de Monetização:** Gratuito/FOSS (código aberto), com doação ou assinatura muito acessível para sincronização própria/recursos extras.
* **Pontos Positivos:**
  * **Confiabilidade Android de nível cirúrgico:** offline-first de verdade (Room/SQLite local), nunca perde dados, suporta **CalDAV / DAVx5 / Nextcloud / Google Tasks / EteSync**.
  * **Melhor sistema de alarmes e soneca do Android:** lembretes persistentes, soneca customizável direto na notificação (+15m, +1h, amanhã de manhã), lembretes por localização (geofencing) e regras de recorrência completas (RFC 5545 — inclusive "repetir X dias *após a conclusão*", não só pela data fixa!).
  * **Filtros avançados poderosíssimos** e widgets muito configuráveis.
* **Pontos Negativos & Reclamações Reais:**
  * **Visual utilitário/engenharia:** funcional, mas sem refinamento estético moderno, sem animações expressivas, com telas de configuração densas que intimidam usuários comuns.
  * **Curva de aprendizado inicial** e ausência de NLP fluido no estilo Todoist.
* **Lição para o Seu App:**
  * **ADOTAR:** O **padrão de engenharia Android do Tasks.org!** Arquitetura 100% offline-first local, **"repetir X dias após concluir"** (ouro puro para tarefas domésticas/manutenção como "trocar filtro a cada 30 dias após trocar"), ações ricas na notificação (Concluir / Soneca +15m / +1h / Amanhã) e exportação/backup transparente dos dados do usuário.
  * **SUPERAR:** Envolver esse motor Android rock-solid numa interface **Material 3 Expressive** tão linda e intuitiva quanto o Things 3!

---

## 4. Síntese Crítica: Os 12 Maiores Pecados dos Apps Atuais & Lacunas de Ouro no Android

Ao cruzar milhares de padrões de reclamações na Google Play Store, Apple App Store e comunidades de produtividade, **12 dores recorrentes** aparecem repetidamente. Cada "pecado" dos concorrentes é uma vantagem competitiva direta para o seu app:

| # | O Pecado dos Apps Atuais | Quem Comete Mais | Como o Seu App Resolve com Elegância |
| :-: | :--- | :--- | :--- |
| **1** | **Trancar lembretes ou recorrência atrás de paywall** | Todoist, Structured, Any.do | Lembretes completos (horário, múltiplos, soneca rica) e recorrência flexível **100% livres no core**. |
| **2** | **Abertura lenta (*cold start*) e captura burocrática** | Notion, ClickUp, Habitica | App nativo Kotlin + Compose + Room local: abre em **< 300 ms**; FAB sempre acessível com **NLP em português** + chips táteis de 1 toque. |
| **3** | **Misturar "Quando vou fazer" com "Prazo fatal" (Muro Vermelho)** | Todoist (free), Apple Reminders, Google Tasks | Separar claramente **Agendado (`Quando`)** de **Prazo (`Deadline`)** + botão suave **"Reagendar vencidas"** (*shame-free*). |
| **4** | **Ser simples demais (parece bloco de notas)** | Google Keep, Google Tasks, MS To Do | Oferecer Projetos, Seções, Subtarefas reais, Prioridades, Tags e Filtros Inteligentes — tudo limpo e opcional. |
| **5** | **Ser pesado demais (cabine de avião na tela inicial)** | TickTick (padrão), ClickUp, Notion | ***Progressive Disclosure*:** tela inicial limpa focada em *Hoje*; módulos extras (Pomodoro, Timeline, Kanban) ativáveis ou acessíveis sem poluir. |
| **6** | **Notificações Android que falham ou não têm boa soneca** | ClickUp, TickTick (em OEMs), Any.do | Usar `AlarmManager` exato (`USE_EXACT_ALARM` / `SCHEDULE_EXACT_ALARM`), canal de **Alarme Urgente** opcional e botões de ação rápida na notificação (+15m, +1h, Amanhã, Concluir). |
| **7** | **Recorrência burra (só por data fixa)** | MS To Do, Google Tasks, vários | Suportar **ambos**: *"Todo dia 10"* (data fixa) **E** *"A cada 14 dias após concluir"* (baseada na conclusão!). |
| **8** | **UI fria, genérica ou "port de iOS" no Android** | Structured, Tiimo, Todoist, Superlist | **Android-First com Material 3 Expressive:** Dynamic Color, Predictive Back, fontes variáveis, *spring physics*, shape morphing e háptica calibrada. |
| **9** | **Widgets estáticos, feios ou quebrados** | Notion, Superlist, Google Tasks | **Widgets nativos Jetpack Glance** com tema Material You dinâmico, checkboxes interativos direto na home e botão `+` que abre *Quick Add* instantâneo. |
| **10** | **Modo offline quebrado ou dependente de nuvem obrigatória** | ClickUp, Notion | **Offline-First real (Room/SQLite):** funciona 100% sem internet e sem obrigar criação de conta para começar a usar; backup/sync opcional depois. |
| **11** | **Upsells agressivos e pop-ups interrompendo o fluxo** | Any.do, Structured, Finch (cosméticos) | Zero pop-ups surpresa; nunca interromper captura de tarefa com banner comercial. |
| **12** | **Falta de um "Things 3" nativo para Android** | O mercado inteiro! | Ocupar exatamente esse trono: a calma visual, hierarquia limpa e cuidado obsessivo do Things 3 + a expressividade tátil do **Material 3 Expressive** + confiabilidade Android do **Tasks.org**. |

---

## 5. Deep-Dive em Material 3 Expressive (M3E): Física, Morfologia, Tipografia & Componentes

Lançado pelo Google como a evolução mais significativa do Material Design desde o Material You (consolidado no **Android 16** e nas versões `1.4.0+` / `1.5.0+` do `androidx.compose.material3`), o **Material 3 Expressive** nasce de 46+ estudos de UX com milhares de participantes que provaram uma conclusão contraintuitiva: **interfaces "expressivas" (com contraste visual mais ousado, formas distintas, tipografia forte e física elástica) não são apenas mais bonitas — elas são até 4× mais rápidas para o olho humano localizar a ação principal**, inclusive para usuários de todas as idades!

Enquanto o Material 3 original às vezes parecia "lavado", monótono e excessivamente pastel/quadrado, o **Material 3 Expressive** se apoia em **5 pilares estruturais** que transformam um app de To-Do comum em algo memorável:

---

### 5.1 Pilar 1 — Física de Movimento Baseada em Molas (`MotionScheme`)

No Material tradicional, animações usavam duração fixa em milissegundos e curvas *Bezier* (`tween(300)`). O problema: se o usuário interrompe um gesto no meio (ex.: começa a arrastar uma tarefa e solta), uma curva com tempo fixo dá um "tranco" artificial.

No **Material 3 Expressive**, o sistema migra para **animações baseadas em física de molas (*Spring Physics*)**, centralizadas em um token de tema chamado **`MotionScheme`**:

* **Dois Perfis Globais:**
  * `MotionScheme.expressive()` — **O padrão para o seu app.** Usa molas com *overshoot* (um leve "pulo/elástico" orgânico) em momentos de destaque e interações táteis, fazendo a UI parecer viva e responsiva ao dedo.
  * `MotionScheme.standard()` — Mais utilitário, com mínimo *overshoot*, ideal para telas altamente densas ou modo de movimento reduzido.
* **A Regra de Ouro: *Spatial* vs. *Effects* (Nunca Misture!)**
  * **Spatial Specs** (`fastSpatialSpec()`, `defaultSpatialSpec()`, `slowSpatialSpec()`): usados para **posição, tamanho, escala, rotação e morph de forma**. **PODEM ter bounce/overshoot**, porque objetos físicos no mundo real têm inércia!
    * *Fast Spatial:* micro-interações pequenas (checkbox mudando de forma, botão pressionado, chip selecionado).
    * *Default Spatial:* movimentos médios (expandir um card de tarefa, abrir `FloatingActionButtonMenu`, reordenar item).
    * *Slow Spatial:* transições de tela inteira, *Shared Element Transitions*, bottom sheets grandes.
  * **Effects Specs** (`fastEffectsSpec()`, `defaultEffectsSpec()`, `slowEffectsSpec()`): usados para **cor, opacidade (alpha), elevação tonal**. **NUNCA devem ter bounce/overshoot** (um texto piscando de volta na opacidade ou "passando do ponto" na cor parece bug!).
* **Reação Física em Cadeia (*Neighbor Reaction*):**
  * Inspirado no Android 16 System UI: quando você pressiona um botão dentro de um `ButtonGroup` conectado, ele **se expande ligeiramente** e empurra suavemente os botões vizinhos; quando você arrasta uma tarefa para dispensar ou reordenar, os itens adjacentes reagem elasticamente ao espaço liberado.

---

### 5.2 Pilar 2 — Morfologia & Biblioteca de 35+ Formas (`MaterialShapes` & `Morph`)

A grande revolução visual do M3 Expressive é que **a forma comunica estado, hierarquia e emoção** — não é só decoração.

1. **Biblioteca `MaterialShapes` (35+ formas baseadas em `androidx.graphics.shapes.RoundedPolygon`):**
   * Além de `Circle`, `Square`, `Pill` e `Oval`, o sistema fornece formas orgânicas e geométricas prontas:
     * **Orgânicas/Celebrativas:** `Cookie4Sided`, `Cookie6Sided`, `Cookie7Sided`, `Cookie9Sided`, `Cookie12Sided`, `Clover4Leaf`, `Clover8Leaf`, `Flower`, `Sunny`, `VerySunny`, `SoftBurst`, `Burst`, `SoftBoom`, `Boom`, `Heart`, `Puffy`, `PuffyDiamond`.
     * **Estruturais/Direcionais:** `Arch`, `SemiCircle`, `Slanted`, `Fan`, `Arrow`, `Gem`, `Pentagon`, `Diamond`, `Triangle`, `ClamShell`, `Bun`, `Ghostish`, `PixelCircle`, `PixelTriangle`.
   * Qualquer forma vira um `Shape` nativo do Compose com `.toShape()` (ex.: `Modifier.clip(MaterialShapes.Cookie9Sided.toShape())`).

2. **Shape Morphing em Tempo Real (`Morph(start, end)`):**
   * Como todas as formas da biblioteca são `RoundedPolygon` compatíveis, o objeto `Morph(startPolygon, endPolygon)` interpola os vértices e curvas cúbicas matematicamente entre `0f` e `1f`.
   * **Ouro puro para um app de To-Do:**
     * **Checkbox expressivo:** começa como `Circle` (ou `Square` arredondado) → ao marcar concluído, faz **morph elástico** para `Cookie7Sided` ou `Sunny` com *fastSpatialSpec* e volta ou estabiliza em um selo suave!
     * **Seleção de estado (Pill ↔ Squircle):** um botão em formato de pílula (`CircleShape` / 50% radius) **transforma os cantos para quadrado bem arredondado (`RoundedCornerShape(12.dp)`) quando pressionado ou selecionado** — assinatura clássica do Material 3 Expressive!
     * **Avatares / Ícones de Projeto ou Área:** cada Área (ex.: *Trabalho*, *Casa*, *Saúde*, *Estudos*) pode ter não só uma cor tonal distinta, mas uma **forma morfológica única** (`Clover4Leaf`, `Arch`, `Cookie6Sided`, `Gem`), tornando a lista instantaneamente escaneável mesmo para pessoas daltônicas!

3. **Listas Segmentadas / Cartões Conectados (*Segmented List Items*):**
   * Em vez de listas planas com divisores cinzas de 1dp (padrão antigo de 2015) OU cartões totalmente soltos com bordas iguais que desperdiçam espaço, o M3 Expressive popularizou os **grupos conectados** (`SegmentedListItem` + `ListItemDefaults.segmentedShapes(index, count)`):
     * **1º item do grupo:** cantos superiores grandes (`20.dp–24.dp`), cantos inferiores sutis (`4.dp`).
     * **Itens do meio:** todos os cantos sutis (`4.dp`), separados por um *gap* limpo (`2.dp` — `ListItemDefaults.SegmentedGap`) que revela o fundo da superfície.
     * **Último item do grupo:** cantos superiores sutis (`4.dp`), cantos inferiores grandes (`20.dp–24.dp`).
     * **Item único ou selecionado:** todos os cantos arredondados grandes (`20.dp–24.dp`) — quando um item no meio da lista é selecionado ou arrastado, **seus cantos fazem morph suave de `4.dp` para `24.dp`**, destacando-o fisicamente do grupo!

---

### 5.3 Pilar 3 — Tipografia Expressiva & Fontes Variáveis

O M3 Expressive introduz o conceito de **escala tipográfica enfatizada (*Emphasized*)** em paralelo à escala *Baseline*, combinada com **Fontes Variáveis** (ex.: *Google Sans Flex*, *Roboto Flex*, *Plus Jakarta Sans*, *Instrument Sans* ou *Inter Variable*):

* **Contraste de escala real:** títulos de seção ("Hoje", "Inbox", nome do Projeto) mais largos, marcantes e com peso forte (*Display/Headline Emphasized*), contrastando com metadados discretos e nítidos (*Label Medium*).
* **Eixos variáveis animados no toque (`FontVariation`):** no Jetpack Compose você pode animar os eixos `wght` (peso), `wdth` (largura) e `ROND` (arredondamento) de uma fonte variável (como *Roboto Flex*):
  * Ex.: na barra de filtros ou abas, o item selecionado aumenta o peso (`400 → 700`) e largura suavemente com spring!
  * Ex.: no relógio/contador do Modo Foco (Pomodoro), os números usam `fontFeatureSettings = "tnum"` (números tabulares para nunca "tremerem" horizontalmente a cada segundo!) com eixo visual largo e expressivo como no Google Clock.

---

### 5.4 Pilar 4 — Dinâmica de Cores, Contêineres Tonais & Hierarquia

* **Abandono do "pastel lavado":** o M3 Expressive usa contraste cromático mais intencional entre o fundo (`surfaceContainerLowest` / `surface`) e os grupos de conteúdo (`surfaceContainer` / `surfaceContainerHigh`), criando camadas claras sem precisar de sombras pesadas ou bordas pretas.
* **Dynamic Color (Material You) + Paletas Curadas:** respeitar o papel de parede do usuário por padrão no Android 12+, mas oferecer também **paletas expressivas próprias do app** (para quem quer consistência visual independentemente do wallpaper), garantindo sempre contraste WCAG AA/AAA.
* **Hierarquia semântica para prioridades:** em vez de pintar o card inteiro de vermelho gritante (que gera estresse), usar **acentos contidos** — cor no checkbox/badge de prioridade e leve tintura tonal apenas quando realmente urgente.

---

### 5.5 Pilar 5 — Catálogo de Componentes Novos & Evoluídos (`material3` 1.4/1.5+)

Todos abaixo exigem opt-in `@OptIn(ExperimentalMaterial3ExpressiveApi::class)` enquanto estiverem na trilha experimental/expressive da biblioteca `androidx.compose.material3`:

| Componente Compose M3E | O Que É / Comportamento Expressivo | Onde Brilha no Seu App de To-Do |
| :--- | :--- | :--- |
| **`MaterialExpressiveTheme`** | Substituto/evolução do `MaterialTheme` que injeta `MotionScheme`, tipografia enfatizada e tokens expressivos. | Raiz do app (`AppTheme`). |
| **`SegmentedListItem`** | Item de lista com `ListItemDefaults.segmentedShapes(index, count)` e `SegmentedGap`. | Agrupamento de tarefas por seção (*Manhã*, *Tarde*, *Noite*, *Projeto*) com morph ao selecionar. |
| **`HorizontalFloatingToolbar`** / **`VerticalFloatingToolbar`** | Barra flutuante elevada em formato de pílula sobre o conteúdo, com colapso ao rolar (*scroll behavior*) e FAB acoplável. | Navegação principal limpa na base **OU** barra contextual de ações em lote ao selecionar múltiplas tarefas (Reagendar, Mover, Prioridade, Excluir). |
| **`FloatingActionButtonMenu`** + **`ToggleFloatingActionButton`** | FAB que alterna estado com morph de forma/rotação e abre uma pilha animada de `FloatingActionButtonMenuItem`. | Captura rápida: toque simples = **Nova Tarefa**; segurar/expandir = **Nova Tarefa**, **Capturar por Voz**, **Novo Projeto**, **Iniciar Foco**. |
| **`ButtonGroup`** (Connected) | Grupo horizontal conectado de botões (`toggleableItem` / `clickableItem`) com morph de cantos e expansão elástica ao toque (substitui o antigo `SegmentedButton`). | Seletor de prioridade (`P1 · P2 · P3 · P4`), alternador de visualização (`Lista · Timeline · Colunas`) e filtro rápido (`Hoje · Próximos · Inbox`). |
| **`SplitButtonLayout`** | Botão composto unindo ação primária à esquerda + chevron/ação secundária à direita com morph de cantos entre eles. | Botão **"Salvar tarefa"** + seta para **"Salvar e criar outra / Agendar para Amanhã"**; ou **"Iniciar Foco 25m"** + seta para escolher duração (`15m / 25m / 50m`). |
| **`LinearWavyProgressIndicator`** & **`CircularWavyProgressIndicator`** | Barras e anéis de progresso com linha ondulada animada (determinada e indeterminada). | **Progresso do Projeto / Dia** (barra linear ondulada suave no topo) e **Timer Pomodoro / Modo Foco** (anel circular ondulado hipnótico!). |
| **`LoadingIndicator`** / **`ContainedLoadingIndicator`** | Substitui o spinner circular genérico para esperas curtas (< 5s), fazendo morph contínuo entre polígonos `MaterialShapes`. | Carregamento de backup/sync, processamento de filtro pesado ou transição de tela. |
| **`SharedTransitionLayout`** *(Compose Animation)* | Transição contínua de elemento compartilhado (*container transform* / *clip reveal*). | Tocar numa tarefa na lista expande o próprio card fluidamente na tela/folha de detalhe (como o Things 3, mas com física Android nativa!). |

---

### 5.6 Regras de Contenção: Onde Usar vs. Onde Frear a Expressividade

> [!WARNING]
> O maior erro de quem descobre o Material 3 Expressive é transformar um app de produtividade num "parque de diversões" onde tudo pula, balança e brilha o tempo todo. **Produtividade exige ritmo e clareza.**

* **USE Expressividade Máxima nos "Momentos Herói" (Alto Valor Emocional):**
  1. Concluir uma tarefa (checkbox shape morph + leve spring + háptica tátil).
  2. Abrir o *Quick Add* ou expandir o `FloatingActionButtonMenu`.
  3. Transição da tarefa na lista → detalhe (`SharedTransitionLayout`).
  4. Timer de Foco (`CircularWavyProgressIndicator`) e tela de "Dia 100% Concluído" (*empty state* celebrativo com `MaterialShapes`).
  5. Seleção múltipla (item desconecta do grupo segmentado arredondando cantos + `HorizontalFloatingToolbar` sobe com mola).
* **MODERE a Expressividade nas Zonas de Leitura/Escaneamento:**
  1. **Scroll da lista principal (`LazyColumn`):** zero animações pesadas durante o scroll contínuo; garanta 60/120 fps constantes sem *jank*.
  2. **Digitação de texto:** o campo de captura rápida nunca pode "quicar" ou atrasar o teclado.
  3. **Cores dos títulos das tarefas:** mantenha texto de altíssimo contraste (`onSurface`) sobre superfícies limpas — reserve cores vibrantes para chips, ícones de projeto, badges de prioridade e ações primárias.
  4. **Respeito a acessibilidade (`AnimatorDurationScale` / `ReducedMotion`):** detecte quando o usuário desativa animações no Android e troque *Expressive springs* por transições instantâneas/sutis automaticamente!

---

## 6. Estudo de Casos: Apps Reais que Usam Material 3 Expressive

Analisamos tanto os **apps oficiais do Google / Android 16** quanto **apps de terceiros e projetos open-source (Play Store & GitHub)** que implementaram Material 3 Expressive em 2025–2026 para extrair técnicas concretas de animação e morfologia.

### 6.1 Apps 1st-Party Google & Android 16 System UI

#### 1. **Google Clock** (Referência em Morfologia, Tipografia e Timers)
* **O que implementou em M3E:**
  * Substituiu o FAB circular tradicional por um **FAB quadrado bem arredondado (squircle)** ancorado no canto inferior direito.
  * **Alarmes ativos** agora ganham **preenchimento tonal completo de fundo** (mudança de superfície + forma), em vez de depender só de um switch pequeno — leitura instantânea em 0,2 segundo.
  * **Cronômetro e Timers** usam cartões proeminentes empilhados, botões enormes com rótulos claros e **formas orgânicas/onduladas** nos indicadores de tempo.
  * Tocar em um alarme abre um **bottom sheet deslizante com física elástica** em vez de expandir de forma travada dentro da lista.
* **O que "roubar" para o seu To-Do:**
  * **Destaque tonal integral para o estado ativo** (ex.: tarefa atualmente em Modo Foco ou tarefa fixada no topo recebe superfície `primaryContainer`/`secondaryContainer`, impossível de não ver).
  * **Visual do Timer Pomodoro:** usar tipografia tabular gigante + botões grandes tipo pílula/squircle fáceis de acertar sem olhar direito para a tela.

#### 2. **Gmail** (Referência em Camadas Tonais e Ações Destacadas)
* **O que implementou em M3E:**
  * A lista de mensagens flutua como um **grande contêiner contrastante** acima de um fundo levemente diferente, criando profundidade limpa sem poluição.
  * Barra superior de busca mais generosa e limpa (avatar e menu alinhados externamente).
  * Botões de ação principais ("Responder", "Encaminhar") com contraste alto e forma de pílula logo acima da barra inferior.
* **O que "roubar" para o seu To-Do:**
  * **Separação visual fundo vs. lista:** fundo `surfaceContainerLow` + cartões segmentados da lista em `surfaceContainerLowest` (no tema claro) ou `surfaceContainer` (no tema escuro). Dá cara imediata de app Android 16 nativo de altíssimo nível!

#### 3. **Google Keep & Google Tasks** (Referência Direta em Produtividade M3E)
* **O que implementaram em M3E:**
  * **Google Keep:** barra de busca superior encorpada com texto dinâmico; botões de ação dentro da nota (fixar, lembrete, arquivar) dentro de **squircles individuais**, enquanto ações de formatação na base usam círculos e pílulas bem definidos; no Wear OS, animações expressivas de conclusão de checklist.
  * **Google Tasks:** ao abrir o detalhe de uma tarefa, todos os atributos (título, notas, data, subtarefas) vivem num **contêiner unificado**, enquanto a ação principal **"Marcar como concluída"** fica isolada fora do cartão, numa pílula de contraste forte na base.
* **O que "roubar" para o seu To-Do:**
  * **Tela de Detalhe da Tarefa em Contêineres Agrupados:** agrupar "Título + Notas" num bloco, "Agendamento + Prazo + Recorrência + Lembrete" num segundo bloco segmentado, e "Subtarefas" num terceiro bloco — deixando a ação principal destacada na base!

#### 4. **Google Photos & Fitbit** (Referência em Floating Toolbars & Cartões Adaptativos)
* **O que implementaram em M3E:**
  * **Google Photos:** uso magistral de **`HorizontalFloatingToolbar`** flutuando sobre o conteúdo + transições contínuas de grade para detalhe (*clip reveal* / *shared element*) + loaders morfológicos.
  * **Fitbit:** métricas em **blocos modulares arredondados que mudam de proporção conforme a prioridade**, uso corajoso de paletas vibrantes e gráficos com formas orgânicas.
* **O que "roubar" para o seu To-Do:**
  * **`HorizontalFloatingToolbar`** no modo de edição/seleção múltipla de tarefas e na barra inferior principal (ocupando menos altura vertical que uma NavigationBar cheia de ponta a ponta, deixando mais espaço para a lista de tarefas!).
  * **Cards resumo do Dia / Progresso Semanal** inspirados no Fitbit: um mini-painel modular com anel/onda de conclusão do dia, sem parecer planilha.

#### 5. **Android 16 System UI** (Referência em Física de Molas e Háptica)
* **O que implementou em M3E:**
  * Ao arrastar uma notificação para fora da pilha, **as notificações vizinhas esticam e reagem fisicamente** até o ponto de soltura, acompanhadas por um **clique háptico nítido** (`HapticFeedbackType.GestureThresholdActivate`).
  * Desfoque sutil de profundidade (*background blur*) atrás de menus/painéis flutuantes (Android 12+ `RenderEffect` / blur suave quando suportado).
  * Quick Settings redimensionáveis (pílula longa vs. botão compacto).
* **O que "roubar" para o seu To-Do:**
  * **Swipe-to-Complete / Swipe-to-Snooze com threshold físico + háptica:** ao deslizar uma tarefa para a direita (Concluir) ou esquerda (Reagendar/Adiar), o ícone de fundo faz **morph/escala elástica** exatamente no ponto em que o limite de disparo é cruzado, disparando um pulso háptico curto!

---

### 6.2 Apps 3rd-Party, Open-Source & Referência (Play Store / GitHub)

#### 6. **Material 3 Expressive Catalog** *(App Oficial de Referência — Google Play)*
* **O que demonstra na prática:** implementações vivas em Compose de grades escalonadas (*staggered grids*), `FloatingActionButtonMenu`, transições *clip-reveal* de lista para detalhe, barras flutuantes que reagem ao scroll e seletores com `ButtonGroup`.
* **Lição direta:** use-o como "livro de receitas" visual para calibrar espaçamentos, tamanhos de toque (mínimo 48dp, ideal 56dp em ações primárias) e duração perceptiva das molas.

#### 7. **Easy QR Toolkit** *(Open-Source — GitHub `viveeeeeek/easy_qr_toolkit` & Play Store)*
* **O que implementou em M3E:**
  * Uso exemplar de **Connected Button Groups (`ButtonGroup`)**, **cards conectados/segmentados** e **swatches de cor/opção com shape-morphing Bézier em tempo real** (círculos que se transformam suavemente em *cookie*/*star* quando selecionados!).
* **Lição direta:** aplicar exatamente esse **morph Bézier em tempo real** no seletor de cor/ícone de Projetos e Tags, e no seletor de prioridade/data da barra de captura rápida!

#### 8. **PixelPlay** *(Open-Source — GitHub `theovilardo/PixelPlay`)*
* **O que implementou em M3E:**
  * Estética Pixel/Android 16 pura: cards táteis com resposta elástica ao toque, grids expressivos com tipografia forte e adaptação cromática imediata ao tema dinâmico do sistema.
* **Lição direta:** a tela de **Projetos / Áreas** pode usar um grid expressivo de cartões com cantos generosos (`24.dp`), ícone dentro de uma `MaterialShape` exclusiva e barra de progresso ondulada integrada.

#### 9. **June** (`DenserMeerkat/June`) & **LibreFit** (`LibreFitOrg/LibreFit`) *(Open-Source Jetpack Compose)*
* **O que implementaram em M3E:**
  * **June:** controles fluidos de reprodução, superfícies dinâmicas em camadas e transições contínuas entre mini-player flutuante e tela expandida — **padrão idêntico ao que queremos para um Mini-Timer de Foco (Pomodoro) flutuante acima da lista de tarefas que se expande em tela cheia ao tocar!**
  * **LibreFit:** app offline-first de treino em Jetpack Compose com elementos lúdicos de acompanhamento de progresso e altíssimo contraste legível em movimento.
* **Lição direta:** arquitetura **offline-first em Compose** combinada com **mini-barra flutuante de foco expansível** (sem obrigar o usuário a ficar preso na tela do timer enquanto checa outra tarefa!).

### Resumo Comparativo: O Que Extrair de Cada App M3 Expressive

| App de Referência | Técnica M3E Principal | Aplicação Direta no Seu App de To-Do |
| :--- | :--- | :--- |
| **Google Clock** | Superfície tonal integral em item ativo + timers expressivos + bottom sheets suaves | Destaque da tarefa em foco + tela de Timer Pomodoro |
| **Gmail** | Camadas tonais (`surfaceContainerLow` vs. `surfaceContainerLowest`) | Contraste limpo entre fundo da tela e listas segmentadas |
| **Google Keep / Tasks** | Contêineres agrupados na edição + ação primária em pílula separada | Tela/Sheet de Detalhes da Tarefa |
| **Google Photos** | `HorizontalFloatingToolbar` + Shared Element Transitions | Barra de navegação/ações flutuante + abertura suave de tarefas |
| **Android 16 System UI** | Física de arraste + reação de vizinhos + threshold háptico | Gestos de Swipe (Concluir / Reagendar) e Drag-and-Drop de tarefas |
| **Easy QR Toolkit** | Shape-morphing Bézier em seletores + connected cards/buttons | Seletor de cor/forma de projetos, filtros e prioridades |
| **June / PixelPlay** | Mini-barra flutuante expansível + grid tátil expressivo | Mini-player do Pomodoro + grade de Projetos/Áreas |

---

## 7. Playbook de UX & Micro-Interações M3E para o Seu App de To-Do (Com Snippets Kotlin/Compose)

Esta seção traduz toda a pesquisa de mercado + Material 3 Expressive diretamente para **telas, fluxos e código Kotlin/Jetpack Compose** pensados para o seu posicionamento: *simples na superfície, poderoso sob demanda*.

### Mapa de Navegação Limpo (Arquitetura de Informação)

```mermaid
flowchart LR
    subgraph Nav["Navegação Principal (HorizontalFloatingToolbar ou NavigationBar M3E)"]
        T["Hoje (Tela Inicial)"]
        I["Inbox (Triagem)"]
        P["Projetos & Áreas"]
        U["Em Breve (Agenda)"]
    end

    FAB["FAB Expressivo (+)\nToque: Quick Add\nExpandir: FAB Menu"] --> QA["Bottom Sheet Quick Add\n(NLP PT-BR + Chips 1-toque)"]
    T --> D["Detalhe da Tarefa\n(SharedTransitionLayout)"]
    T --> F["Modo Foco / Pomodoro\n(Mini-barra expansível)"]
    T --> M["Seleção Múltipla\n(FloatingToolbar contextual)"]
    P --> PL["Tela do Projeto\n(Lista / Colunas Kanban)"]
```

---

### 7.1 Configuração do Tema Raiz (`MaterialExpressiveTheme` + `MotionScheme`)

Use `MaterialExpressiveTheme` com `MotionScheme.expressive()` como base global. Assim, todos os componentes M3E (botões, listas segmentadas, toolbars, menus) já herdam automaticamente a física de molas expressiva.

```kotlin
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UltimateTodoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    useReducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> darkColorScheme()
        else -> lightColorScheme()
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        // Respeita acessibilidade: alterna para standard() se o usuário prefere movimento reduzido
        motionScheme = if (useReducedMotion) MotionScheme.standard() else MotionScheme.expressive(),
        content = content
    )
}
```

---

### 7.2 O "Hero Moment": Checkbox com Shape Morphing (`Circle` → `Cookie7Sided`) + Háptica

Marcar uma tarefa como concluída é a ação mais repetida e emocionalmente recompensadora do app. Em vez de um `Checkbox` quadrado estático, fazemos um **morph real de polígono** (`Circle` → `Cookie7Sided`) guiado por `MaterialTheme.motionScheme.fastSpatialSpec()` (com bounce elástico!) + cor animada com `fastEffectsSpec()` (sem bounce!) + feedback háptico tátil.

> **Nota técnica importante sobre coordenadas:** `MaterialShapes` são polígonos normalizados no intervalo `[0f, 1f]`, enquanto polígonos criados manualmente via `RoundedPolygon.circle()` ficam em `[-1f, 1f]`. Chamar `.normalized()` em ambos garante que o espaço seja sempre `[0f, 1f]` e basta escalar pela largura/altura do Canvas!

```kotlin
import android.graphics.Matrix as AndroidMatrix
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveTaskCheckbox(
    checked: Boolean,
    priorityColor: Color,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val motionScheme = MaterialTheme.motionScheme

    // Normaliza ambos para [0f, 1f] para escalar com precisão em qualquer tamanho
    val morph = remember {
        Morph(
            start = MaterialShapes.Circle.normalized(),
            end = MaterialShapes.Cookie7Sided.normalized()
        )
    }

    // Spatial spec (COM mola/overshoot orgânico) para morph e escala
    val morphProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "CheckboxMorph"
    )
    val checkScale by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "CheckIconScale"
    )

    // Effects spec (SEM overshoot) para cor
    val containerColor by animateColorAsState(
        targetValue = if (checked) priorityColor else Color.Transparent,
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "CheckboxColor"
    )

    val androidPath = remember { android.graphics.Path() }
    val matrix = remember { AndroidMatrix() }

    Box(
        modifier = modifier
            .size(48.dp) // Alvo mínimo de acessibilidade (48dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Checkbox
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(26.dp)) {
            androidPath.reset()
            morph.toPath(morphProgress.coerceIn(0f, 1f), androidPath)

            matrix.reset()
            matrix.setScale(size.width, size.height)
            androidPath.transform(matrix)

            val composePath = androidPath.asComposePath()
            if (checked || morphProgress > 0.05f) {
                drawPath(path = composePath, color = containerColor)
            }
            drawPath(
                path = composePath,
                color = priorityColor,
                style = Stroke(width = 2.dp.toPx())
            )
        }

        if (checkScale > 0.01f) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .size(16.dp)
                    .graphicsLayer {
                        scaleX = checkScale
                        scaleY = checkScale
                    }
            )
        }
    }
}
```

---

### 7.3 Lista Agrupada com `SegmentedListItem` (Cartões Conectados M3E)

No lugar de divisores cinzas antigos, agrupamos tarefas por seção (*Manhã*, *Tarde*, *Esta Noite*, ou *Seções de Projeto*) usando **`SegmentedListItem`** com `ListItemDefaults.segmentedShapes(index, count)`. Quando o usuário seleciona uma tarefa (long-press), os cantos dela se desconectam suavemente!

```kotlin
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp

data class TaskUiModel(
    val id: String,
    val title: String,
    val subtitle: String?,
    val completed: Boolean,
    val priorityLevel: Int
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SegmentedTaskSection(
    sectionTitle: String,
    tasks: List<TaskUiModel>,
    selectedIds: Set<String>,
    onToggleComplete: (String) -> Unit,
    onTaskClick: (String) -> Unit,
    onTaskLongClick: (String) -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
    ) {
        Text(
            text = sectionTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 8.dp, bottom = 6.dp)
        )

        tasks.forEachIndexed { index, task ->
            val isSelected = task.id in selectedIds
            SegmentedListItem(
                selected = isSelected,
                onClick = { onTaskClick(task.id) },
                onLongClick = { onTaskLongClick(task.id) },
                // Calcula automaticamente cantos externos grandes e internos sutis
                shapes = ListItemDefaults.segmentedShapes(
                    index = index,
                    count = tasks.size
                ),
                colors = ListItemDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                leadingContent = {
                    ExpressiveTaskCheckbox(
                        checked = task.completed,
                        priorityColor = MaterialTheme.colorScheme.primary,
                        onCheckedChange = { onToggleComplete(task.id) }
                    )
                },
                supportingContent = task.subtitle?.let { sub ->
                    { Text(text = sub, style = MaterialTheme.typography.bodySmall) }
                },
                content = {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.bodyLarge,
                        textDecoration = if (task.completed) TextDecoration.LineThrough else null
                    )
                }
            )
        }
    }
}
```

---

### 7.4 Captura Rápida Expressiva: `FloatingActionButtonMenu` + `SplitButtonLayout`

* **Na tela principal:** `FloatingActionButtonMenu` dá acesso rápido a ações secundárias (Capturar por Voz, Nova Lista/Projeto, Sessão de Foco), enquanto um toque rápido pode abrir direto o *Quick Add* (ou alternar o menu conforme a preferência do usuário).
* **Dentro do Bottom Sheet de *Quick Add*:** `SplitButtonLayout` permite que o botão principal seja **"Salvar"** e a seta ao lado ofereça **"Salvar e adicionar outra"** ou **"Salvar para Amanhã"** sem poluir o formulário com 3 botões separados!

```kotlin
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun QuickCaptureFabMenu(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onNewTask: () -> Unit,
    onVoiceTask: () -> Unit,
    onStartFocus: () -> Unit,
    onNewProject: () -> Unit,
    modifier: Modifier = Modifier
) {
    FloatingActionButtonMenu(
        modifier = modifier,
        expanded = expanded,
        button = {
            ToggleFloatingActionButton(
                checked = expanded,
                onCheckedChange = onExpandedChange
            ) {
                Icon(
                    imageVector = if (checked) Icons.Rounded.Close else Icons.Rounded.Add,
                    contentDescription = if (checked) "Fechar menu" else "Criar"
                )
            }
        }
    ) {
        FloatingActionButtonMenuItem(
            onClick = { onExpandedChange(false); onNewTask() },
            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
            text = { Text("Nova tarefa") }
        )
        FloatingActionButtonMenuItem(
            onClick = { onExpandedChange(false); onVoiceTask() },
            icon = { Icon(Icons.Rounded.Mic, contentDescription = null) },
            text = { Text("Ditar tarefa") }
        )
        FloatingActionButtonMenuItem(
            onClick = { onExpandedChange(false); onStartFocus() },
            icon = { Icon(Icons.Rounded.Timer, contentDescription = null) },
            text = { Text("Iniciar foco") }
        )
        FloatingActionButtonMenuItem(
            onClick = { onExpandedChange(false); onNewProject() },
            icon = { Icon(Icons.Rounded.CreateNewFolder, contentDescription = null) },
            text = { Text("Novo projeto") }
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SaveTaskSplitButton(
    onSave: () -> Unit,
    onSaveAndCreateAnother: () -> Unit,
    onSaveForTomorrow: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    SplitButtonLayout(
        leadingButton = {
            SplitButtonDefaults.LeadingButton(onClick = onSave) {
                Text("Salvar")
            }
        },
        trailingButton = {
            SplitButtonDefaults.TrailingButton(
                checked = menuOpen,
                onCheckedChange = { menuOpen = it }
            ) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Mais opções de salvamento")
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(
                    text = { Text("Salvar e criar outra") },
                    onClick = { menuOpen = false; onSaveAndCreateAnother() }
                )
                DropdownMenuItem(
                    text = { Text("Salvar para amanhã") },
                    onClick = { menuOpen = false; onSaveForTomorrow() }
                )
            }
        }
    )
}
```

---

### 7.5 Seletor de Prioridade / Visão (`ButtonGroup`) + Barra Contextual (`HorizontalFloatingToolbar`)

* **`ButtonGroup` conectado:** substitui o antigo `SegmentedButton`. Ao tocar em `Lista`, `Timeline` ou `Colunas` (ou `P1`, `P2`, `P3`, `P4`), os cantos fazem morph dinâmico e o item selecionado ganha destaque tátil elástico.
* **`HorizontalFloatingToolbar`:** aparece flutuando com física de mola na base da tela quando o usuário entra em **Seleção Múltipla** (Reagendar lote, Mover projeto, Alterar prioridade, Excluir) — economizando espaço vertical e mantendo o polegar em zona confortável!

```kotlin
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ViewModeConnectedGroup(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val views = listOf("Lista", "Timeline", "Colunas")

    ButtonGroup(
        modifier = modifier.fillMaxWidth(),
        overflowIndicator = {}
    ) {
        views.forEachIndexed { index, label ->
            toggleableItem(
                weight = 1f,
                checked = selectedIndex == index,
                onCheckedChange = { if (it) onSelect(index) },
                label = label
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BatchSelectionFloatingToolbar(
    expanded: Boolean,
    onReschedule: () -> Unit,
    onMove: () -> Unit,
    onSetPriority: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    HorizontalFloatingToolbar(
        expanded = expanded,
        modifier = modifier
    ) {
        IconButton(onClick = onReschedule) {
            Icon(Icons.Rounded.CalendarToday, contentDescription = "Reagendar")
        }
        IconButton(onClick = onMove) {
            Icon(Icons.Rounded.DriveFileMove, contentDescription = "Mover para projeto")
        }
        IconButton(onClick = onSetPriority) {
            Icon(Icons.Rounded.Flag, contentDescription = "Definir prioridade")
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Excluir selecionadas")
        }
    }
}
```

---

### 7.6 Progresso do Dia & Modo Foco/Pomodoro (`LinearWavyProgressIndicator` & `CircularWavyProgressIndicator`)

Aqui o Material 3 Expressive entrega um diferencial visual que **nenhum concorrente principal de To-Do no Android explora bem ainda**:
* **No topo da tela Hoje / Projeto:** uma barra `LinearWavyProgressIndicator` fina e serena avança conforme você conclui tarefas — quando todas terminam, a onda suaviza (*amplitude → 0f*) dando sensação física de calma concluída!
* **No Modo Foco (Pomodoro):** um anel `CircularWavyProgressIndicator` grande ao redor do relógio tabular cria um ritmo hipnótico de fluxo (*flow state*) durante a contagem regressiva, e pausa suavemente quando você pausa o timer.

```kotlin
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DailyProgressHeader(
    completedCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    val rawProgress = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "DailyProgress"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "$completedCount de $totalCount concluídas hoje",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        LinearWavyProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FocusPomodoroRing(
    remainingProgress: Float, // 1f -> 0f
    formattedTime: String,
    isRunning: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(240.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularWavyProgressIndicator(
            progress = { remainingProgress },
            // Congela a ondulação quando pausado para feedback visual imediato
            amplitude = { if (isRunning) 1f else 0f },
            modifier = Modifier.size(240.dp)
        )
        Text(
            text = formattedTime,
            style = MaterialTheme.typography.displayLarge.copy(
                fontFeatureSettings = "tnum" // Números tabulares (sem tremer!)
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
```

---

### 7.7 Transição Lista → Detalhe (`SharedTransitionLayout`) + Predictive Back Nativo

Em vez de cortar seco para outra tela ao tocar numa tarefa, envolva o `NavHost` em um `SharedTransitionLayout` e aplique `Modifier.sharedBounds(rememberSharedContentState(key = "task-${task.id}"), animatedVisibilityScope)` no `SegmentedListItem` e no contêiner raiz da tela de detalhe. Combinado com o **Predictive Back Gesture** do Android 14/15/16 (`android:enableOnBackInvokedCallback="true"`), puxar a borda da tela encolhe o detalhe suavemente de volta para a posição exata da tarefa na lista!

---

## 8. Arquitetura de Produto, "Simples mas Poderoso", Roadmap & Monetização Ética

### 8.1 Modelo de Dados Limpo (Poderoso sem Virar Notion)

Para atingir o ponto exato entre simplicidade e poder, a estrutura de dados deve seguir a clareza do **Things 3** combinada à praticidade do **Todoist** e **Tasks.org**:

```mermaid
erDiagram
    AREA ||--o{ PROJECT : "agrupa (opcional)"
    PROJECT ||--o{ SECTION : "divide (opcional)"
    PROJECT ||--o{ TASK : "contém"
    SECTION ||--o{ TASK : "organiza"
    TASK ||--o{ SUBTASK : "quebra em passos"
    TASK }o--o{ TAG : "etiqueta"
    TASK ||--o{ REMINDER : "dispara alertas"

    AREA {
        string id PK
        string name
        string shapeToken
        int colorSeed
    }
    PROJECT {
        string id PK
        string areaId FK
        string name
        string viewMode "LIST | KANBAN"
        string iconName
    }
    TASK {
        string id PK
        string title
        string notesMarkdown
        date scheduledDate "Quando fazer (When)"
        string timeBucket "MORNING | AFTERNOON | EVENING | ANYTIME"
        date deadlineDate "Prazo fatal (Deadline)"
        int durationMinutes "Opcional p/ Timeline e Foco"
        int priority "0=Nenhuma, 1..3"
        string recurrenceRule "RFC 5545 + AFTER_COMPLETION"
        boolean isCompleted
    }
```

**Por que este modelo é o "Sweet Spot":**
1. **Todo campo avançado é opcional (`nullable`):** o usuário pode criar uma tarefa escrevendo apenas `"Comprar café"` e tocar em Salvar.
2. **Separação `scheduledDate` vs. `deadlineDate`:** herda a maior genialidade do Things 3 e elimina o estresse de tarefas falsamente atrasadas.
3. **Recorrência dupla (`FIXED_DATE` e `AFTER_COMPLETION`):** resolve tanto *"Todo dia 5"* quanto *"15 dias após concluir"*.
4. **`timeBucket` opcional (*Manhã / Tarde / Esta Noite*):** permite organizar o dia com calma sem obrigar a colocar horário exato (`14:30`) em tudo.

---

### 8.2 Roadmap Estruturado (MVP → V2 → V3)

| Fase | Foco | Escopo Exato |
| :--- | :--- | :--- |
| **Fase 1 — MVP Impecável** *(Core v1.0)* | **Velocidade, Calma & M3 Expressive** | • Telas: **Hoje**, **Inbox**, **Em Breve (7 dias)**, **Projetos & Áreas**.<br>• **Captura Rápida** com *NLP local em PT-BR* (`amanhã 15h`, `toda segunda`, `#trabalho`, `!alta`) + chips táteis.<br>• `SegmentedListItem`, Checkbox com `Shape Morph`, gestos de swipe (Concluir / Reagendar com háptica), desfazer via Snackbar.<br>• **Quando (`scheduledDate`) vs. Prazo (`deadlineDate`)** + botão acolhedor **"Reagendar vencidas"**.<br>• Subtarefas, notas com Markdown leve, prioridades, tags, busca instantânea.<br>• **Lembretes Android rock-solid** (`AlarmManager` exato + soneca na notificação +15m/+1h/Amanhã + concluir direto na notificação).<br>• Recorrência completa (data fixa + *X dias após concluir*).<br>• **100% Offline-First (Room)** + Backup/Exportação local JSON.<br>• **2 Widgets Jetpack Glance** (Lista de Hoje interativa + Atalho Quick Add). |
| **Fase 2 — Poder Sob Demanda** *(Diferenciação v1.5)* | **Foco, Visões & Automação** | • **Modo Foco / Pomodoro** nativo opcional (`CircularWavyProgressIndicator` + mini-barra flutuante estilo June + ruído ambiente opcional).<br>• **Visão Timeline opcional** na tela Hoje (para tarefas com horário/duração — inspirada no Structured, sem obrigar ninguém).<br>• **Visão Colunas (Kanban leve)** alternável dentro de Projetos via `ButtonGroup` conectado.<br>• **Ritual de Planejamento Diário / Triagem** (30 segundos de manhã, inspirado no *My Day* + *Any.do Moment*).<br>• **Filtros Inteligentes (*Smart Lists*)** customizáveis.<br>• **Alarme Urgente** (estilo Apple Reminders / TickTick *Annoying Alert*) opcional por tarefa.<br>• Tile de **Quick Settings** na barra do Android + captura por voz nativa. |
| **Fase 3 — Ecossistema & Expansão** *(v2.0+)* | **Continuidade & Sincronização** | • **Sync opcional na nuvem** (ou CalDAV / Google Drive criptografado / conta opcional — mantendo offline-first total).<br>• **Integração bidirecional com Google Calendar** (ler eventos no topo de "Hoje" como o Things 3).<br>• **Lembretes por Localização (Geofencing)**.<br>• **Anexos leves** (fotos/PDFs locais) e **Listas de Compras inteligentes**.<br>• **Wear OS** com Material 3 Expressive (captura por voz e checklist no pulso) + layout adaptativo para **Tablets/Foldables** (`ListDetailPaneScaffold` / `NavigationRail`). |

---

### 8.3 Estratégia de Monetização Ética (Se Decidir Publicar na Play Store)

Aprendendo diretamente com o que gerou rejeição massiva no Todoist, Any.do e Structured:
* **NUNCA cobre por:** lembretes básicos/customizados, tarefas recorrentes, limite artificial de 5 listas/projetos, modo escuro, ou uso offline.
* **O que usuários pagam felizes (modelo *Supporter / Pro* honesto — compra única opcional + assinatura acessível):**
  * Sincronização em nuvem multi-dispositivo (que tem custo real de servidor).
  * Temas/paletas artesanais extras, ícones customizados do app e pacotes de formas de projeto.
  * Recursos avançados de produtividade (Filtros ilimitados, Estatísticas históricas profundas, Integração bidirecional com calendários externos, Anexos na nuvem).
  * **Zero anúncios. Zero pop-ups interrompendo a criação de tarefas.**

---

## 9. Stack Técnica Nativa Android Recomendada & Guia de Performance

### 9.1 Dependências Principais (`libs.versions.toml` / `build.gradle.kts`)

| Camada | Tecnologia Recomendada | Por Que Escolher |
| :--- | :--- | :--- |
| **Linguagem & Concorrência** | **Kotlin 2.x** + **Coroutines & Flow** | Reatividade nativa com Room e UI Compose sem travar a Main Thread. |
| **UI & Design System** | **Jetpack Compose** + **`androidx.compose.material3:material3:1.4.0+` / `1.5.0+`** | Acesso completo às APIs Material 3 Expressive (`MaterialExpressiveTheme`, `MotionScheme`, `MaterialShapes`, `SegmentedListItem`, `ButtonGroup`, `FloatingToolbar`, `WavyProgressIndicator`). |
| **Morfologia & Formas** | **`androidx.graphics:graphics-shapes`** | Motor oficial de `RoundedPolygon` e `Morph` por curvas cúbicas. |
| **Navegação & Transições** | **Navigation Compose (Type-Safe)** + **`SharedTransitionLayout`** | Navegação tipada em Kotlin + transições físicas de elemento compartilhado + Predictive Back. |
| **Persistência Offline-First** | **Room (SQLite)** + **DataStore Preferences** | Abertura instantânea (< 300 ms), consultas FTS4/FTS5 para busca instantânea de tarefas, zero dependência de rede. |
| **Injeção de Dependência** | **Hilt** ou **Koin** | Arquitetura limpa MVI/MVVM testável. |
| **Lembretes & Alarmes** | **`AlarmManager` (`setExactAndAllowWhileIdle`)** + **`WorkManager`** (para reagendamentos/boot) | Garante que lembretes disparem no minuto exato mesmo em Doze Mode; `BOOT_COMPLETED` receiver recria alarmes após reiniciar o celular! |
| **Widgets Android** | **Jetpack Glance (`glance-appwidget`)** | Widgets declarativos estilo Compose com Dynamic Color e ações diretas (concluir tarefa sem abrir o app). |
| **NLP Local em Português** | **Parser determinístico leve em Kotlin (Regex + State Machine + `java.time`)** | Zero latência, 100% offline e gratuito! Reconhece `hoje`, `amanhã`, `segunda`, `em 3 dias`, `dia 15`, `às 14h30`, `todo dia`, `toda sexta`, `#projeto`, `@tag`, `!1/!alta`, `~30m` (duração). |
| **Arquitetura de Tela** | **UDF / MVI (Unidirectional Data Flow)** | `StateFlow<UiState>` imutável evita recomposições desnecessárias e garante fluidez 120Hz. |

---

### 9.2 Guia de Performance para Animações M3 Expressive a 120Hz

Animações físicas e shape morphing só parecem "mágica premium" quando rodam **sem nenhum frame drop**:

1. **Nunca aloque `Path` ou `Matrix` dentro de `Canvas { ... }` ou `drawBehind { ... }`:** sempre memorize com `remember { android.graphics.Path() }` / `remember { Matrix() }` ou use `Modifier.drawWithCache { ... }`.
2. **Estabilidade no Compose (`@Immutable` / `@Stable` + Strong Skipping):** anote modelos de UI (`TaskUiModel`) como `@Immutable` e passe lambdas estáveis (`key = { it.id }` na `LazyColumn`) para que marcar 1 checkbox não recomponha os outros 20 itens da tela.
3. **Use `Modifier.graphicsLayer { ... }` para escala/translação/rotação/alpha:** evita relayout na fase de *Measure/Layout* e executa direto na fase de *Draw* (GPU).
4. **Reordenação & Swipe suaves em `LazyColumn`:** use `Modifier.animateItem(fadeInSpec = ..., placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec())` — quando uma tarefa é concluída ou movida, todas as tarefas abaixo deslizam com a mesma mola física do tema!
5. **Baseline Profiles:** gere um **Baseline Profile** antes de lançar na Play Store para reduzir o tempo de *cold start* e eliminar *jank* na primeira compilação JIT das animações.

---

### 9.3 Checklist Prático Antes de Escrever a Primeira Linha de Código

- [ ] **Definir os 3 gestos assinatura do app:** (1) Checkbox morph + háptica, (2) Swipe direita = Concluir / Swipe esquerda = Reagendar com *threshold* háptico, (3) Card da lista → Detalhe via `SharedTransitionLayout`.
- [ ] **Criar um Design System interno (`core/designsystem`)** encapsulando `UltimateTodoTheme`, `ExpressiveTaskCheckbox`, `SegmentedTaskCard`, tokens de prioridade e suporte a `ReducedMotion`.
- [ ] **Projetar o banco Room já com `scheduledDate` e `deadlineDate` separados** desde o dia 1 (mudar isso depois dá trabalho).
- [ ] **Implementar e testar o NLP Parser PT-BR com testes unitários abrangentes** (ex.: 40+ frases reais do dia a dia brasileiro).
- [ ] **Testar notificações e sonecas em dispositivos reais** (incluindo Doze Mode e reinicialização do aparelho).
- [ ] **Validar o fluxo completo em 5 segundos:** abrir app → tocar `+` → digitar `"Comprar remédio amanhã 9h #casa"` → Salvar → ver o item aparecer com mola na lista → marcar concluído com morph. Se isso for delicioso e instantâneo, o coração do app já venceu!
