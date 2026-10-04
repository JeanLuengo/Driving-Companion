> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Filosofia de produto

## O produto é um intérprete

OBD fornece números. O produto deve responder à pergunta que importa: “o que isso significa agora?” Uma leitura de temperatura só se torna informação quando combinada com contexto, tendência, qualidade do dado e limites conhecidos. Ainda assim, a resposta deve ser prudente: explicar que algo merece atenção não equivale a diagnosticar uma falha.

## O produto respeita a atenção

A prioridade visual é segurança cognitiva. A Home mantém uma hierarquia estável; eventos comuns não interrompem música ou navegação. Alertas relevantes precisam ser perceptíveis, específicos e acionáveis, mas jamais devem induzir comportamento perigoso ou performático.

## O produto é honesto sobre incerteza

Sem PID, baseline, contexto ou confiança suficiente, o estado é `UNKNOWN`/indisponível. Não se infere saúde mecânica a partir de uma amostra isolada. Regras, limiares e explicações devem ser rastreáveis e testáveis.

## O produto prefere pouco e correto

Uma funcionalidade entra quando melhora compreensão, reduz surpresa ou fortalece a experiência musical. Não entra por ser visualmente chamativa, por ter um dado disponível ou por existir em outro dashboard.
