# Guia de testes

Status: `draft-reviewed`. Fonte: [DECISIONS](../../DECISIONS.md).

| Camada | Cobertura |
| --- | --- |
| domínio | Intent, Health, regras, qualidade e estados sem Android |
| integração | repositories/adaptadores com falhas e versões |
| UI | hierarquia, ações, estados limitados e acessibilidade |
| Android | permissões, lifecycle, Activity/FGS, mídia e notificações |
| hardware | telefone+rádio+OBD, coexistência, sinais e reconexão |
| performance | workloads W0–W6 e budgets aprovados |

Mocks provam contratos, não compatibilidade de veículo/player. Teste de hardware deve registrar perfil e nunca exigir manipulação do celular enquanto se dirige. Cada correção recebe teste que falhava antes e evidencia o requisito protegido.

Ferramentas, cobertura percentual, emuladores e matriz de CI continuam OPEN-020.

## Referências
[Validação OBD](../04-OBD/ValidationProtocol.md) · [Gates de performance](../09-Performance/PerformanceGates.md)
