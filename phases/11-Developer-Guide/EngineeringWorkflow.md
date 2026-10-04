# Fluxo de engenharia

Status: `draft-reviewed`. Fonte: [DECISIONS](../../DECISIONS.md).

1. Identificar DEC/FR/NFR e pendências afetadas.
2. Resolver decisão necessária ou manter capacidade explicitamente limitada.
3. Alterar contrato/documentação antes ou junto do código.
4. Implementar a menor fatia vertical que satisfaça o requisito real.
5. Executar testes unitários, integração/plataforma e hardware conforme impacto.
6. Medir recursos para mudanças em OBD, áudio, background ou persistência.
7. Registrar resultado, limitações e ADR quando houver decisão arquitetural.

Mudanças não podem promover material legado, esconder dado ausente, misturar Intent/Health, alterar amplitude musical por telemetria ou reduzir retenção de 10 dias. Revisão deve apontar evidência, não apenas ausência de falha aparente.

## Referências
[Constituição](../01-Product-DNA/00_ProjectConstitution.md) · [Testes](TestingGuide.md)
