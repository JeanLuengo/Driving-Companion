> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Plataforma Android

## Responsabilidades de plataforma

O aplicativo precisa lidar com Bluetooth, ciclo de vida, mídia, tela, permissões e navegação sem tornar esses detalhes dependências da UI. Essas capacidades pertencem a adaptadores/plataform providers atrás de interfaces testáveis.

## Sessão de direção

Uma sessão possui os estados `IDLE`, `STARTING`, `ACTIVE`, `DEGRADED` e `STOPPING`. A conexão ao rádio pode ser um sinal para iniciar a sessão, mas não deve ser tratada como prova de que OBD, mídia ou permissões estão disponíveis. Cada capacidade reporta seu próprio estado.

```mermaid
stateDiagram-v2
  [*] --> IDLE
  IDLE --> STARTING: gatilho elegível
  STARTING --> ACTIVE: providers essenciais prontos
  STARTING --> DEGRADED: dependência opcional indisponível
  ACTIVE --> DEGRADED: perda parcial
  DEGRADED --> ACTIVE: recuperação
  ACTIVE --> STOPPING: fim de sessão
  DEGRADED --> STOPPING: fim de sessão
  STOPPING --> IDLE
```

## Restrições

- Auto-start, detecção de rádio, DND, tela sempre ativa e brilho são sujeitos a versão Android, permissão e política do fabricante; implementar somente após prova em dispositivos suportados.
- A sessão não deve alterar configurações globais sem tornar a alteração reversível no fim da viagem.
- Navegação abre provedores externos por intent na primeira fase; o produto não deve usar automação de UI de outros aplicativos.
- Falhas de Bluetooth/OBD não podem impedir o uso de música ou navegação.

## Critérios de aceitação

Provider de plataforma precisa ser cancelável, informar indisponibilidade com causa e não manter wake lock, receiver ou conexão após `STOPPING`.
