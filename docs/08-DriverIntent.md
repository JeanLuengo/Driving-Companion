> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Driver Intent

Driver Intent representa quanto o motorista está solicitando do veículo neste instante. Não é velocidade, saúde do motor, nota de condução ou recomendação de segurança.

## Entradas candidatas

`throttle`, `engineLoad`, `boost/MAP`, `rpm` e aceleração. Cada entrada precisa de normalização, qualidade, janela temporal e histerese.

## Saída

`DriverIntent(value: 0..100, confidence, updatedAt, mode)`.

## Uso

Theme e shift lights consomem o estado de intenção. Health e Audio não devem ser usados para alterar a fórmula. Pesos e limiares permanecem pendentes de calibração documentada.
