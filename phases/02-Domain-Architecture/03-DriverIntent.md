> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
document: Driver Intent
phase: 02-domain-architecture
status: approved-pending-calibration
version: 0.1
---

# Driver Intent

Driver Intent responde: “quanto o motorista está pedindo do carro neste instante?” Não responde se o carro está saudável, rápido ou dentro de limite mecânico.

## Entradas permitidas

Throttle, engine load, boost/MAP, RPM e aceleração. Óleo, coolant, bateria, DTC e áudio são explicitamente proibidos como entradas.

## Saída

`DriverIntent(value 0..100, confidence, trend, observedAt)`. O estado deve usar smoothing e histerese para evitar oscilações visuais quando a telemetria variar em torno de um limiar.

## Uso

Theme consome intenção para paleta e glow; shift lights recebem sua própria entrada de RPM/estado. Health nunca usa intenção para reduzir severidade. Pesos, curvas e limiares devem ser calibrados em dados reais e não hardcoded como verdade universal.
