# Changelog — Moray

## [0.7.0] - 2026-12-28
### Adicionado
- **FAB Primário de 1 Toque (Things 3 Pattern):** toque simples no FAB `+` abre imediatamente a **Captura Rápida**; **long-press** (com feedback háptico) abre o menu rápido flutuante (`Ditar por voz`, `Modo Foco`, `Novo projeto`).
- **Linha do Tempo / Time-Block Calmo & Smart Picker:**
  - Nova faixa de 7 dias (`CalmWeekStrip`), linha de hora atual (`NowTimelineIndicator`), blocos tonais com barra lateral de `3dp` e atalho `+ Bloquear` na visão **Linha do tempo**.
  - `MorayDatePickerDialog` aprimorado com **4 presets rápidos de 1 toque** (`Hoje`, `Amanhã`, `Próx. seg`, `Sábado`) integrados no cabeçalho sem comprimir a grade mensal em telas compactas.
- **Captura por Voz Calma (`VoiceCaptureBottomSheet`):** folha dedicada com onda em cápsulas (`CalmCapsuleWaveform`, respeitando `ReducedMotion`), integração com `SpeechRecognizer` local + fallback do sistema e prévia estruturada em tempo real (data/hora e projeto via NLP PT-BR offline).
- **Offline-First & Resolução de Conflitos Android ↔ Desktop:**
  - Novo motor JVM puro `SyncConflictEngine` (com suíte `SyncConflictEngineTest`) para mesclagem inteligente de JSONs do Moray Desktop sem apagar alterações locais.
  - Indicador discreto não-bloqueante no topo (`• N locais`), ponto âmbar `6dp` em tarefas pendentes e folha humana `ConflictResolutionBottomSheet` com comparação lado a lado e opção **`Salvar ambas como cópia separada`** (zero perda de dados).
- **Widgets Jetpack Glance alinhados às 4 Paletas Autorais:** novo `MorayGlanceTheme` aplicando Papel & Maré, Linho & Terracota, Pedra & Pinho e Grafite & Âmbar no claro e no escuro (inclusive em Android 8–10 / API 26–30), com hairlines inset e captura em 1 toque.

### Melhorado & Corrigido
- **Mais espaço acima da dobra em `Hoje` (~80dp):** cabeçalho editorial compactado unindo data, progresso tabular, acesso inline a `Planejar (N) ›` e `LinearWavyProgressIndicator` de `4dp`, mantendo 4–5 tarefas visíveis logo na abertura.
- **Projetos em destaque:** `SmartListsEditorialSection` agora inicia recolhida por padrão (`Listas inteligentes · 4 ⌄`), trazendo os projetos ativos imediatamente acima da dobra.
- **Multiseleção & `HorizontalFloatingToolbar`:** adicionadas ações diretas de **Concluir**, **Reagendar** (`Hoje`/`Amanhã`/`Próx. seg`), **Mover para projeto**, **Prioridade**, **Focar** e **Excluir**, todas com **Snackbar + Desfazer** e `BackHandler` dedicado para sair da seleção sem fechar o app.
- **Compatibilidade Android 10 (API 29):** substituído `InputStream.readNBytes` (API 33+) por leitura com buffer compatível com API 26+ em `MorayUpdateManager`, eliminando risco de `NoSuchMethodError` na verificação de atualizações.

## [0.6.0] - 2026-12-26
### Adicionado
- **Identidade Editorial Autoral (Anti-AI-Slop + M3 Expressive):**
  - Paleta padrão **Papel & Maré / Carvão & Maré** (com `dynamicColor = false` por padrão e 4 paletas curadas em grade 2×2 com swatches nas Configurações, aposentando o clichê índigo e swatches saturados do M2).
  - Tipografia **Plus Jakarta Sans** embarcada 100% offline (`res/font/`) pareada com Roboto nativo, `MorayHairline`, contraste WCAG calibrado para claro e escuro (`ProjectAccentSwatchesDark` e `outline` >= 3.5:1) e sincronização dinâmica dos ícones da barra de status/navegação via `WindowCompat`.
  - Widgets Glance (`TodayTasksWidget` e `QuickAddWidget`) 100% vetoriais (zero glifos unicode `◉`, `○`, `✓`, `+`), toque separado para concluir no checkbox vs. abrir detalhes no título e adaptação responsiva para larguras compactas.
- **Atualizações Direto no App (GitHub Releases — Zero Conflito com Tela do Android):**
  - Novos módulos `GitHubReleaseParser` (parser JSON 100% JVM puro + SemVer 2.0.0 + whitelist HTTPS estrita), `MorayUpdateManager`, `MorayUpdateReceivers` (`PackageInstaller` + `MY_PACKAGE_REPLACED`) e `MorayUpdateUi` (`MorayUpdateBanner` + `MorayUpdateBottomSheet`).
  - Validação obrigatória **SHA-256** antes de instalar, handoff limpo fechando o sheet interno com detach da Dialog Window antes de abrir o instalador nativo do Android (sem conflito de foco/scrim ou BAL) e canal Beta opcional nas Configurações.
- **Progressive Disclosure & Polimento em Telas Compactas (`360×640dp`) e Flagships (`S23 Ultra`):**
  - `TaskDetailBottomSheet` redesenhado com título editorial direto no canvas, 3 acordeões colapsáveis com teaser inline, controles segmentados no lugar de sopa de `FilterChip`s e flush automático de rascunhos pendentes de etapas/tags.
  - `FocusModeOverlay` responsivo com `BoxWithConstraints` + timer ancorado em `SystemClock.elapsedRealtime()` (zero drift em segundo plano) e `LogbookBottomSheet` com faixa executiva de 3 KPIs tabulares e barras limpas para dias zerados.
- **Corrigido:**
  - Crash de chave duplicada `"Concluídas"` no Kanban (`ProjectViewMode.COLUMNS`) e validação de seções reservadas.
  - Posicionamento do `FloatingActionButtonMenu`, `SnackbarHost` e `MorayUpdateBanner` sem sobrepor cabeçalhos ou tarefas, `SwipeToDismissBox` sem snap-off fantasma, `BackHandler` no FAB menu e limpeza de `sectionName` ao mover para Inbox.
  - Novas suítes de testes JVM em `GitHubReleaseParserTest` cobrindo SemVer 2.0.0, SHA-256, URLs confiáveis e JSON malformado.

## [0.5.0] - 2026-12-22
### Adicionado
- **Filtros Inteligentes (Smart Lists — 100% Offline):**
  - Novo motor JVM puro `SmartListEngine` + `SmartListSerializer` com persistência local via DataStore Preferences e extensão de `TaskSearchFilter` para suportar critérios `Recorrentes` e `Sem projeto`.
  - 4 listas inteligentes prontas (**Alta prioridade**, **Com prazo**, **Recorrentes** e **Sem projeto**) com contagem ao vivo (`tnum`) e abertura filtrada em 1 toque em seção colapsável no topo da aba **Projetos** e como atalhos rápidos na **Busca**.
  - Possibilidade de **salvar qualquer combinação de filtros da Busca (`SearchBottomSheet`) como Lista Inteligente customizada** (preservando texto, prioridade alta, com prazo, com lembrete, recorrentes, sem projeto, concluídas e `@tags`), além de renomear e excluir filtros customizados com opção de desfazer.
- **Histórico de Concluídas (Logbook) & Resumo Semanal Acolhedor (Shame-Free):**
  - Novo motor JVM puro `CompletionInsightsEngine` para agregação da janela móvel de 7 dias, dia mais produtivo, agrupamento cronológico com fallback seguro (inclusive para tarefas sem `completedAtEpochMs`) e seleção de concluídas antigas (> 30 dias).
  - Nova sheet **Concluídas & Ritmo** (`LogbookBottomSheet`) acessível pelo topo da aba **Hoje** e pelas **Configurações**, trazendo card M3 Expressive **Resumo dos últimos 7 dias** (barras suaves com números tabulares `tnum`, sem streaks punitivos), histórico agrupado por data com reabertura em 1 toque, acesso aos detalhes e limpeza segura de concluídas com mais de 30 dias sob confirmação.
- **2º Widget Jetpack Glance — Captura Rápida Compacta (`QuickAddWidget`):**
  - Novo widget Android nativo em **Jetpack Glance** (`QuickAddWidget` + `QuickAddWidgetReceiver` + `quick_add_widget_info.xml`) compacto (2x1 / redimensionável) usando `GlanceTheme` (Material You) com botão principal **Nova tarefa** (`ACTION_QUICK_ADD`) e botão secundário **Modo Foco** (`ACTION_START_FOCUS`), mantendo o widget `TodayTasksWidget` intacto e atualizado.
- **Testes Unitários JVM:**
  - Novas suítes JVM puras `SmartListEngineTest` e `CompletionInsightsEngineTest`, além de novos casos em `TaskQueryEngineTest` e verificação automática de `ReleaseNotesCatalogTest` sincronizada com `BuildConfig.VERSION_NAME` (`0.5.0`).

## [0.4.0] - 2026-12-22
### Adicionado
- **Primeiro Acesso 100% Virgem, Estados Vazios Acionáveis e Limpeza Completa:**
  - Removido o carregamento automático de projetos e tarefas de exemplo (`TaskRepository.ensureInitialSeed()`), garantindo instalações limpas 100% zeradas desde a primeira abertura.
  - Refinados os estados vazios de **Hoje**, **Inbox**, **Em breve** e **Projetos** com botões de ação direta (`Criar primeira tarefa` / `Criar primeiro projeto`) mantendo a identidade visual M3 Expressive limpa e acolhedora.
  - Adicionada opção **Apagar todos os dados** no bloco de dados e backup das Configurações, protegida por diálogo de confirmação explícita, cancelando lembretes ativos no `AlarmManager` e atualizando o widget Jetpack Glance.
- **Atalhos Nativos do Android, Compartilhamento (`ACTION_SEND`) e Duplicação de Tarefas:**
  - Adicionados App Shortcuts estáticos (`shortcuts.xml`) no ícone do launcher para **Nova tarefa** e **Iniciar Modo Foco**.
  - Adicionado suporte nativo a compartilhamento do sistema (`ACTION_SEND` `text/plain`) com normalização via `SharedTextNormalizer`, abrindo a Captura Rápida já preenchida com texto/links compartilhados de outros apps.
  - Adicionada ação **Duplicar tarefa** (`TaskDuplicator`) no `TaskDetailBottomSheet`, clonando título, notas, projeto, seção, agendamento, prioridade, `@tags`, recorrência e subtarefas sempre desmarcadas, com opção de desfazer via `Snackbar`.
- **Testes Unitários JVM:**
  - Novas suítes JVM puras `TaskDuplicatorTest`, `SharedTextNormalizerTest` e `ReleaseNotesCatalogTest` cobrindo duplicação, normalização de compartilhamento e sincronização de `ReleaseNotesCatalog` com `BuildConfig.VERSION_NAME`.

### Corrigido & Melhorado
- **Estabilidade de Animações, Transição de Tarefa e Quebras de Texto em Telas Compactas:**
  - Substituído o `ButtonGroup` alfa do Material 3 (`ButtonGroupMeasurePolicy`, que podia lançar `IllegalArgumentException` dentro de `SharedTransitionLayout`/`LookaheadScope` e espremia rótulos vizinhos durante o bounce) pelo componente próprio `MoraySegmentedButtonGroup`, mantendo morph M3 Expressive de forma/cor com largura estável e rótulos em linha única (`Manhã`, `Tarde`, `Baixa`, `Média`, `Linha do tempo`, `Sistema`, `Escuro`).
  - Corrigido o flash branco e sobreposição de conteúdo ao abrir/fechar detalhes de tarefa adicionando `values-night/themes.xml`, fundo opaco na raiz do `SharedTransitionLayout` e transição opaca M3 Expressive (`KeepUntilTransitionsFinished` + `targetContentZIndex`) em `MorayApp`.
- **Novo Ícone Adaptativo + Correção do Ícone Temático (Android 13+):**
  - Redesenhado o ícone adaptativo do Moray (`ic_launcher_background.xml` e `ic_launcher_foreground.xml`) com emblema expressivo de 4 lóbulos e checkmark opticamente centralizado dentro da safe zone (66dp de 108dp).
  - Criado drawable monocromático dedicado (`ic_launcher_monochrome.xml`) com recorte em espaço negativo (`android:fillType="evenOdd"`) e atualizado `ic_launcher.xml` / `ic_launcher_round.xml`, corrigindo o bug em que o ícone ficava chapado/preto ao ativar ícones temáticos do Material You.

## [0.3.0] - 2026-12-21
### Adicionado
- **Gestão de `@Tags`, Busca com Filtros Combináveis e Ordenação Rápida:**
  - Novo motor determinístico `TaskQueryEngine` (100% JVM puro) para normalização/sugestão de `@tags`, filtros combináveis e ordenação.
  - Seção completa de `@Tags` no `TaskDetailBottomSheet` com chips removíveis, campo de adição rápida e sugestões em chips das tags já usadas em outras tarefas.
  - `SearchBottomSheet` turbinada com chips combináveis (**Alta prioridade**, **Com prazo**, **Com lembrete**, **Concluídas** e `@tags` existentes), contador de resultados e botão para limpar filtros.
  - Ordenação rápida (**Período**, **Prioridade**, **Prazo final**) na aba **Hoje** e na visão **Lista** dos **Projetos**.
- **Notas com Markdown Leve + Movimentação Rápida no Kanban:**
  - Novo `LightweightMarkdownParser` (100% Kotlin/JVM, zero dependências pesadas) e `MarkdownNotesView` (`AnnotatedString` + `LinkAnnotation.Url`) renderizando **negrito**, *itálico*, `código`, listas (`- ` / `* ` / `• `) e links clicáveis nas notas do `TaskDetailBottomSheet`, com alternância suave entre **Visualizar** e **Editar**.
  - Ação rápida em cada cartão da visão **Colunas (Kanban)** de Projetos para mover a tarefa entre seções existentes, para **Concluídas** ou criando uma nova seção na hora.
- **Confiabilidade de Lembretes (Android 14+), Widget Glance & Novidades da Versão:**
  - `ReminderScheduler` com verificação explícita de `canScheduleExactAlarms()`, fallback seguro para `setAndAllowWhileIdle` (inclusive com captura de `SecurityException`) e reagendamento automático via `ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED`.
  - Card de status de **Alarmes exatos** nas Configurações (e aviso inline no detalhe da tarefa quando restrito no Android 14+) com atalho direto para liberar a permissão no sistema.
  - Widget Jetpack Glance (`TodayTasksWidget`) refinado exibindo resumo de horário/prazo por tarefa e um estado acolhedor celebrando quando todas as tarefas do dia foram concluídas.
  - Diálogo **Novidades da versão** (`WhatsNewDialog`) acessível nas Configurações usando `BuildConfig.VERSION_NAME` como fonte única de verdade, sincronizado com este `CHANGELOG.md`.
- **Testes Unitários JVM:**
  - Novas suítes `TaskQueryEngineTest` e `LightweightMarkdownParserTest` cobrindo normalização/sugestão de `@tags`, filtros combináveis, ordenação, parser de Markdown e consistência do catálogo de novidades com `BuildConfig.VERSION_NAME`.

## [0.2.0] - 2026-12-21
### Adicionado
- **Seletores Nativos Material 3 de Data e Hora (`DatePickerDialog` / `TimePicker`):**
  - Novos diálogos nativos `MorayDatePickerDialog` (conversão segura em UTC sem desvio de fuso) e `MorayTimePickerDialog` (relógio 24h + entrada por teclado `TimeInput`) integrados ao `TaskDetailBottomSheet` e ao `QuickAddBottomSheet`.
  - Escolha de qualquer data exata para **Quando fazer** (`scheduledDate`), qualquer data exata para **Prazo final** (`deadlineDate`) e qualquer horário exato de lembrete (`scheduledTime`), mantendo separação visual e funcional clara entre Quando vs. Prazo.
- **Transições M3 Expressive (`SharedTransitionLayout` / `sharedBounds`) & Quick Settings Tile:**
  - Transição fluida de elemento compartilhado ao abrir/fechar o detalhe da tarefa e ao alternar **Mini-Barra de Foco ↔ Modo Foco tela cheia**, respeitando `LocalReducedMotion` e preservando a posição de rolagem das listas.
  - Novo `QuickCaptureTileService` (Quick Settings Tile nativo do Android) para abrir a Captura Rápida de qualquer tela do sistema.
- **Backup e Restauração Local em JSON (100% Offline):**
  - Novo `BackupSerializer` (JVM puro, sem dependências `android.*`) com schema versionado cobrindo projetos, tarefas, subtarefas, tags e regras de recorrência (`FIXED_DATE` e `AFTER_COMPLETION`).
  - Integração via Storage Access Framework (`CreateDocument` / `OpenDocument`) nas Configurações com confirmação via `Snackbar`.
  - Nova suíte JVM `BackupSerializerTest` validando round-trip completo, campos opcionais, escapes Unicode e rejeição de formatos/versões inválidas.

### Corrigido & Polido
- Removido o warning de depreciação de `rememberSwipeToDismissBoxState(confirmValueChange = ...)` em `ExpressiveComponents.kt`, preservando o gesto de deslizar (Direita = Concluir, Esquerda = Amanhã) com feedback háptico suave.
- Corrigida compatibilidade das expressões regulares do `PortugueseTaskNlpParser` no motor ICU do Android (remoção da flag inline `(?U)` incompatível com ICU, substituída por fronteiras Unicode `\p{L}\p{N}`).
- Trocado `@Insert(onConflict = REPLACE)` por `@Upsert` em `ProjectDao` e `TaskDao`, evitando que atualizar o modo de exibição de um projeto (`Lista` ↔ `Colunas`) disparasse `ON DELETE SET NULL` nos vínculos de tarefas.
- Polimento visual após inspeção no emulador (`Pixel_9_Pro_XL_API_34`): rótulo de prioridade em linha única no `ButtonGroup` e títulos de até 2 linhas na Linha do tempo de Hoje.

## [0.1.0] - 2026-12-21
### Adicionado
- **Primeira versão nativa Android (`Kotlin + Jetpack Compose + Material 3 Expressive 1.5.0`)**:
  - **Design System M3 Expressive:** `MaterialExpressiveTheme` com `MotionScheme.expressive()` (e respeito automático a `ReducedMotion`), cores dinâmicas Android 12+ + 4 paletas curadas, `ExpressiveTaskCheckbox` com shape morphing (`Circle` → `Cookie7Sided`) e háptica, cartões segmentados (`SegmentedTaskCard`) com gestos de deslizar (Concluir / Amanhã) e badges morfológicos (`MaterialShapes`).
  - **Captura Rápida com NLP PT-BR 100% Offline:** reconhece datas (`hoje`, `amanhã`, `em 3 dias`, `dia 10`, `25/04`, dias da semana), horários (`às 14h30`), períodos (`manhã`, `tarde`, `esta noite`), prazos (`prazo ...`), recorrência (`todo dia`, `toda sexta`, `a cada 30 dias após concluir`), `#projeto`, `@tag`, `!alta`/`p1` e duração (`~25m`), com `SplitButtonLayout` e captura por voz nativa.
  - **Telas & Fluxos:** **Hoje** (Lista segmentada + Linha do tempo visual + `LinearWavyProgressIndicator` + reagendamento acolhedor de vencidas + Ritual "Planejar meu dia"), **Inbox** com triagem em 1 toque, **Em breve** (faixa interativa de 7 dias), **Projetos** (grade expressiva + visão Lista por seções e Colunas Kanban via `ButtonGroup`), **Seleção Múltipla** com `HorizontalFloatingToolbar` e **Busca instantânea**.
  - **Modo Foco / Pomodoro Nativo:** `CircularWavyProgressIndicator`, números tabulares, etapas marcáveis ao vivo e mini-barra flutuante minimizável.
  - **Persistência & Lembretes Confiáveis:** Room 100% offline-first, DataStore Preferences, `AlarmManager` exato (`setExactAndAllowWhileIdle`) com ações direto na notificação (Concluir, +15 min, Amanhã 9h) e `WorkManager` + `BOOT_COMPLETED` receiver.
  - **Widget Android Jetpack Glance:** lista de tarefas de Hoje na tela inicial com conclusão direta e atalho `+` para Captura Rápida.
  - **Testes Unitários JVM:** cobertura de `PortugueseTaskNlpParser`, `RecurrenceEngine` (`FIXED_DATE` e `AFTER_COMPLETION`) e regras de domínio (`scheduledDate` vs. `deadlineDate`).
