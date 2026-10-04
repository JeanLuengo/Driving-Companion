# Trabalho paralelo — seis frentes Luna

Configuração operacional desta tarefa: seis subagentes `gpt-6-luna`, com esforço baixo e escopos pequenos. A alocação é **desta tarefa**, não uma configuração global do Codex nem autorização para alterar arquivos fora do projeto. O agente principal mantém decisões de produto, integração e aceite dos checkpoints.

| Frente | Trabalho repetitivo/simples | Escrita permitida na rodada inicial | Aceite pelo agente principal |
| --- | --- | --- | --- |
| 1. Swift core | Compilar/testar contratos iOS e relatar erros objetivos | `ios-app/**` | Typecheck/testes reproduzidos; bloqueio de toolchain registrado |
| 2. Preview E2E | Manter execução portátil dos testes do mockup | `web-preview/e2e-check.mjs` | E2E executado no preview existente |
| 3. Checkpoints | Conferir artefatos, testes e pendências contra o plano | `IMPLEMENTATION_PROGRESS.md` | Nenhum checkpoint aprovado sem evidência de hardware/usuário |
| 4. Revisão OBD | Revisar transporte, cancelamento, permissões e vazamentos | Somente leitura do Android OBD | Achados confirmados e corrigidos pelo agente principal |
| 5. Pesquisa de plataforma | Consultar documentação oficial de áudio e OBD em Android/iOS | Somente leitura | URLs primárias e incertezas explícitas no CP-0A |
| 6. Runbook | Atualizar comandos de build e estado do projeto | `README.md`, `MANUTENCAO.md` | Comandos reexecutados e caminhos de APK conferidos |

## Regras de operação

- Cada pedido ao subagente traz um objetivo verificável, arquivos de escopo e resposta curta com evidência, incerteza e próximo passo.
- Apenas um responsável escreve cada arquivo em uma rodada; revisões críticas são somente leitura.
- O agente principal valida patches e testes antes de atualizar o checkpoint. Código compilado, mockup E2E ou pesquisa documental **não** equivalem a validação no telefone/carro.
- Reutilizar um subagente para nova tarefa curta quando o contexto dele ajudar; não manter seis frentes ocupadas artificialmente.
- Diante de falha ou ambiguidade relevante, a decisão/integração volta ao agente principal. Não contornar o gate de espectro digital/Spotify no iOS com microfone ou animação simulada.

Estado da primeira rodada e evidências: [IMPLEMENTATION_PROGRESS.md](IMPLEMENTATION_PROGRESS.md).
