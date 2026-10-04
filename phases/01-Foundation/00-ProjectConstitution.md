> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
document: Project Constitution
phase: 01-foundation
status: canonical
version: 0.1
---

# Constituição do projeto

Driving Companion complementa o carro e o motorista; não substitui o painel OEM, sistemas de segurança, apps de navegação ou julgamento humano. Toda proposta deve reforçar esse limite.

## Leis do produto

1. Se o painel original comunica bem uma informação, o aplicativo não a duplica.
2. Música é protagonista na Home; telemetria é complementar e legível.
3. Uma informação possui um canal visual primário. Não se usa uma variável para controlar simultaneamente altura, cor e brilho de elementos sem uma razão formal.
4. Driver Intent e Health são domínios independentes. Intenção não mascara condição mecânica; Health não decide estética de performance.
5. Dados devem ser traduzidos em informação contextual, mantendo valor bruto disponível para consulta.
6. Performance e bateria são requisitos de arquitetura. Todo trabalho em CPU, I/O, rede ou tela precisa justificar benefício.
7. Ausência de dado é melhor que dado inventado.

## Precedência

Constituição → `DECISIONS.md` → documentos de arquitetura/specs → código. Uma mudança nesta ordem exige ADR.

## Aceitação

Uma funcionalidade não entra se gerar distração, replicar o cluster OEM, criar processamento contínuo injustificado ou esconder incerteza de diagnóstico.
