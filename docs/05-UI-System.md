> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Sistema de UI

## Superfícies

| Superfície | Propósito | Densidade |
| --- | --- | --- |
| Home | Música e condução em uma olhada | Baixa |
| Performance | Leitura intencional de instrumentos durante uso estacionado/seguro | Média |
| Health | Diagnóstico traduzido, tendências e eventos | Alta |
| Timeline | História de uma viagem ou evento | Média |
| Navegação | Delegação ao app de mapas | Controlada pelo provedor |
| Configurações | Preferências, veículo e conexão | Alta, fora da direção |

## Tokens e composição

`ThemeState` deve produzir tokens semânticos — `intentPalette`, `glowIntensity`, `surfaceContrast`, `shiftLightState` — em vez de cores “soltas” usadas por widgets. A UI usa tokens e não conhece a fórmula de intenção.

O espectro é uma máscara de amplitude: a música define quanto aparece; o tema define a aparência do que aparece. Isso conserva graves/agudos e evita que boost, RPM ou saúde falsifiquem a leitura musical.

## Acessibilidade e estados degradados

Cor nunca é a única confirmação de alerta; a tela de Health fornece texto e severidade. Ausência de FFT, mídia, OBD ou PID não pode criar layout quebrado: o componente troca para estado discreto, é removido, ou mostra motivo conciso de indisponibilidade.

## Proibições

- números grandes de velocidade/RPM na Home;
- elementos com atualização visual contínua fora do visualizador musical;
- excesso de gauges, cards e ícones decorativos;
- alertas de Health incorporados à paleta de Driver Intent;
- qualquer interação que exija leitura longa enquanto o carro estiver em uso.
