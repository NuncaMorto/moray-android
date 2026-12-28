package com.moray.todo.domain.release

import androidx.compose.runtime.Immutable

@Immutable
data class ReleaseNoteEntry(
    val versionName: String,
    val releaseDate: String,
    val headline: String,
    val highlights: List<String>
)

/**
 * Catálogo offline das novidades por versão, mantido sincronizado com CHANGELOG.md.
 * Em runtime, sempre cruzar com BuildConfig.VERSION_NAME como fonte única de verdade.
 */
object ReleaseNotesCatalog {

    val entries: List<ReleaseNoteEntry> = listOf(
        ReleaseNoteEntry(
            versionName = "0.7.0",
            releaseDate = "2026-12-28",
            headline = "FAB em 1 toque, Time-Block calmo, Captura por Voz, Conflitos Offline-First e Glance nas 4 paletas",
            highlights = listOf(
                "**Captura em 1 toque:** toque simples no botão `+` abre **Nova tarefa** na hora; segure o botão (**long-press**) para acessar **Ditar por voz**, **Modo Foco** e **Novo projeto**.",
                "**Mais espaço acima da dobra:** cabeçalho editorial enxuto em **Hoje** (~80dp extras com acesso inline a *Planejar*) e **Listas inteligentes** recolhidas por padrão em **Projetos**.",
                "**Linha do Tempo & Smart Picker:** faixa semanal de 7 dias, linha de hora atual, blocos tonais com barra lateral limpa e seletor de data com 4 atalhos rápidos (`Hoje`, `Amanhã`, `Próx. seg`, `Sábado`).",
                "**Fluxos avançados refinados:** barra flutuante de multiseleção com **Concluir**, **Reagendar**, **Projeto** e **Desfazer**; folha calma de **Captura por Voz** com onda em cápsulas e prévia NLP; mesclagem **Offline-First** com resolução de conflitos (**Salvar ambas como cópia**); e widgets **Jetpack Glance** fiéis às 4 paletas autorais."
            )
        ),
        ReleaseNoteEntry(
            versionName = "0.6.0",
            releaseDate = "2026-12-26",
            headline = "Identidade editorial autoral, atualizações in-app via GitHub e polimento extremo",
            highlights = listOf(
                "**Design Editorial Autoral:** nova paleta padrão **Papel & Maré / Carvão & Maré** (com **Plus Jakarta Sans** embarcada 100% offline), fim da sopa de pílulas nos cartões com metadados limpos por middots, contraste WCAG calibrado no claro e no escuro e zero glifos unicode nos widgets.",
                "**Progressive Disclosure real:** detalhe da tarefa redesenhado com título direto no canvas e 3 acordeões colapsáveis com resumo inline; Modo Foco e Logbook adaptados tanto para telas grandes quanto para celulares compactos (`360×640dp`).",
                "**Atualizações direto no app (GitHub Releases):** verificação automática/manual com validação obrigatória **SHA-256**, handoff limpo fechando o sheet interno antes da tela nativa do Android (zero conflito de contexto) e preservação integral de tarefas, lembretes e widgets.",
                "**Estabilidade e correções:** timer do Modo Foco ancorado em relógio monotônico sem drift em segundo plano, proteção contra chaves duplicadas no Kanban, persistência de rascunhos pendentes de etapas/tags e alvos táteis corrigidos nos widgets."
            )
        ),
        ReleaseNoteEntry(
            versionName = "0.5.0",
            releaseDate = "2026-12-22",
            headline = "Filtros Inteligentes, Concluídas & Ritmo e 2º Widget de Captura Rápida",
            highlights = listOf(
                "**Filtros Inteligentes (100% offline):** 4 listas prontas (**Alta prioridade**, **Com prazo**, **Recorrentes** e **Sem projeto**) com contagem ao vivo na aba **Projetos** e atalhos rápidos na **Busca**.",
                "**Salve seus próprios filtros:** transforme qualquer busca e combinação de chips/`@tags` em uma Lista Inteligente customizada, com opções para renomear e excluir.",
                "**Concluídas & Ritmo:** nova visão acessível no topo da aba **Hoje** e nas **Configurações** com gráfico acolhedor dos últimos 7 dias (sem streaks punitivos), histórico agrupado por data, reabertura em 1 toque e limpeza opcional de concluídas com mais de 30 dias.",
                "**Novo Widget Compacto (2x1):** adicione o widget **Moray — Captura Rápida** na tela inicial para abrir **Nova tarefa** ou **Modo Foco** em 1 toque com cores Material You."
            )
        ),
        ReleaseNoteEntry(
            versionName = "0.4.0",
            releaseDate = "2026-12-22",
            headline = "Primeiro acesso limpo, novo ícone adaptativo/temático e atalhos nativos",
            highlights = listOf(
                "Primeiro acesso 100% limpo: sem projetos nem tarefas de exemplo pré-criados, com estados vazios acionáveis em Hoje, Inbox, Em breve e Projetos.",
                "Nova opção **Apagar todos os dados** nas Configurações protegida por confirmação explícita, cancelando lembretes ativos e atualizando o widget.",
                "Ícone adaptativo redesenhado com proporções equilibradas e correção definitiva do ícone temático (Android 13+ Material You) com recorte monocromático em espaço negativo.",
                "Atalhos nativos no ícone do launcher (**Nova tarefa** e **Iniciar Modo Foco**) e suporte a compartilhamento de texto/links de outros apps direto na Captura Rápida.",
                "Nova ação **Duplicar tarefa** nos detalhes clonando título, notas, projeto, seção, prioridade, @tags, recorrência e etapas desmarcadas."
            )
        ),
        ReleaseNoteEntry(
            versionName = "0.3.0",
            releaseDate = "2026-12-21",
            headline = "Organização avançada, notas ricas offline e lembretes mais confiáveis",
            highlights = listOf(
                "Gestão completa de @tags no detalhe da tarefa com campo rápido e sugestões em chips das tags já usadas.",
                "Busca com filtros combináveis (Alta prioridade, Com prazo, Com lembrete, Concluídas e @tags) e contador de resultados.",
                "Ordenação rápida por Período, Prioridade ou Prazo final na aba Hoje e na visão Lista de Projetos.",
                "Notas com Markdown leve (**negrito**, *itálico*, listas e links clicáveis) com alternância suave entre Visualizar e Editar.",
                "Movimentação rápida de tarefas entre colunas (ou nova seção) direto no cartão da visão Kanban de Projetos.",
                "Status e atalho para liberar alarmes exatos no Android 14+ nas Configurações, com fallback seguro quando restrito.",
                "Widget de Hoje refinado com horário/prazo resumido e estado acolhedor quando todas as tarefas do dia são concluídas."
            )
        ),
        ReleaseNoteEntry(
            versionName = "0.2.0",
            releaseDate = "2026-12-21",
            headline = "Seletores nativos de data/hora, transições fluidas e backup local",
            highlights = listOf(
                "Seletores nativos Material 3 de data (Quando fazer e Prazo final) e horário 24h com entrada por teclado.",
                "Transições compartilhadas M3 Expressive ao abrir tarefas e alternar o Modo Foco.",
                "Quick Settings Tile nativo para Captura Rápida de qualquer tela do Android.",
                "Backup e restauração 100% offline em JSON via Storage Access Framework."
            )
        ),
        ReleaseNoteEntry(
            versionName = "0.1.0",
            releaseDate = "2026-12-21",
            headline = "Primeira versão nativa Android com Material 3 Expressive",
            highlights = listOf(
                "Design System M3 Expressive com cores dinâmicas, cartões segmentados e checkbox com shape morph.",
                "Captura Rápida com NLP PT-BR 100% offline e entrada por voz.",
                "Abas Hoje (Lista e Linha do tempo), Inbox, Em breve, Projetos (Lista e Colunas) e Modo Foco/Pomodoro.",
                "Persistência Room offline-first, lembretes com ações na notificação e Widget Jetpack Glance."
            )
        )
    )

    fun entryForVersion(versionName: String): ReleaseNoteEntry? =
        entries.firstOrNull { it.versionName == versionName }
}
