# Mapa de execução contra o roadmap

## Resumo

Atualizado em 2026-10-01 para 0.1.9. As 12 fases documentais estão `draft-reviewed`, não implementadas. Android é um protótipo nativo com telemetria e diagnóstico genérico simulados por USB, espectro digital experimental e melhorias de UI/reconexão. Nenhuma integração física/cross-platform está aceita como concluída. Estado e evidência versionada: [IMPLEMENTATION_PROGRESS.md](IMPLEMENTATION_PROGRESS.md). Decisões de produto: [DECISIONS.md](DECISIONS.md).

| Frente | Estado real | Próximo marco |
| --- | --- | --- |
| Produto/arquitetura | MVP Android recente+iOS/música digital conforme DEC-033/034; decisões OPEN restantes preservadas | Fechar escolhas de hardware, fórmulas, privacidade e distribuição, sem inferir aprovação da documentação |
| Android | 0.1.9 instalada no POCO Android 16; Compose/process state/FGS; build/unit/lint | 60 minutos, Bluetooth real, background/process kill/OEM e outros aparelhos |
| OBD | Gateway Classic, descoberta/PIDs qualificados, scheduler e reconexão limitada implementados; USB/TCP simulados | Adaptador/veículo identificados, 20 ciclos de bancada e CP-2B estacionário |
| Diagnóstico | Sob demanda: MIL/protocolo/DTC de emissões confirmados; somente leitura | Ampliar conforme PIDs/modos aprovados; hardware e respostas não vazias reais |
| Saúde/Economia/Coach | Monitoramento e cobertura de leituras; nenhuma fórmula/score calculado | Aprovar fórmulas versionadas, limites por veículo e dados de referência |
| Música/espectro | FFT de mixagem digital correlacionada a Spotify no POCO; controles/metadados ainda indisponíveis | Integração autorizada de mídia, isolamento Spotify/compatibilidade, termos e iPhone |
| Navegação | Destino/provedor com confirmação, deep link e mensagem de resultado | Aceitação Maps/Waze em aparelho; GPS/mapa/ETA se aprovados |
| Persistência | Android salva apenas layout; web usa localStorage de fixtures | Room, retenção de 10 dias/exceções e exportação consentida |
| Design/telas | Home horizontal corrigida; BOOST suplementar; duas composições compactas; monitoramento útil | Paridade restante, fontes/acessibilidade/movimento reduzido/touch e distração |
| Recursos | Método documentado; métricas 0.1.6 mistas, não gate aceito | CPU/memória/frame pacing/bateria e latência em uso prolongado |
| iOS | Core Swift typecheck/smoke no Mac; sem app target/aparelho | Xcode/iPhone, integração OBD compatível e viabilidade do áudio digital obrigatório |
| IA/dados | Exportação voluntária de contexto é conceitual; IA integrada não aprovada | Formato, minimização/consentimento e ação explícita de compartilhamento |
| Entrega | APKs de teste locais; sem release assinada/reproduzível/piloto | CI, privacidade/segurança, distribuição e rollback |

## Lacunas prioritárias

1. **MVP e contratos:** preservar DEC-033/034 e resolver OPEN restantes; música digital Spotify+iOS não pode ser substituída silenciosamente por microfone/fixtures.
2. **Hardware:** POCO Android 16 está identificado; ainda faltam adaptador/veículo e iPhone para fechar OPEN aplicáveis.
3. **Segurança operacional:** fechar OPEN-012, 017 e 018 para evitar distração, estados ambíguos e consumo excessivo.
4. **Dados:** fechar OPEN-013–015 e 019 antes de persistir ou compartilhar telemetria.
5. **Entrega:** fechar OPEN-020 e repetir E2E em CI com navegador reproduzível.

## O que falta para sair do mockup

- Validar gateway Classic/reconexão em hardware; BLE e caminho iOS compatível ainda não implementados. TCP/USB não fecham Bluetooth.
- Confirmar precisão/cadência/PIDs/DTCs físicos. Qualificação/idade/ausência já são implementadas, mas diagnóstico é parcial.
- Implementar metadados/controles de mídia e fechar espectro digital Spotify obrigatório nos dois sistemas. Acesso opcional a notificações aguarda escolha do usuário.
- Validar confirmação/handoff Maps/Waze; GPS/mapa/ETA embutidos não existem.
- Validar serviço foreground/notificações/lifecycle já implementados, sem confundir build com estabilidade OEM.
- Banco local, retenção de 10 dias, casos excepcionais e exportação.
- Testes em aparelho, acessibilidade, performance e bateria.
- Política de privacidade/consentimento para telemetria e compartilhamento.
