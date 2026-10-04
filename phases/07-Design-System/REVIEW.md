# Revisão da Fase 7 — Design System

Data: 2026-09-08. Resultado: seis documentos redigidos e revisão de consistência concluída. A fase transforma decisões visuais em limites de composição e tokens semânticos, sem escolher valores de design finais.

## Invariantes verificados

- Home mantém ordem, música protagonista e ausência de velocidade/RPM (DEC-007–010).
- Espectro: áudio determina altura; Theme/Intent determinam aparência (DEC-015–016).
- Energy Bar é canal separado de Driver Intent (DEC-018).
- Health e dados limitados têm comunicação própria, sem se disfarçar de intensidade de condução.
- Manômetros preservam boost/óleo/bateria como desejo de produto, não como telemetria provada.
- Estados visuais não inventam valores OBD, metadados ou suporte de mídia.

## Pendências preservadas

OPEN-003, OPEN-005–009 e OPEN-017 continuam abertos. Não foram aprovados cores hexadecimais, tipografias, dimensões, contraste, escalas dos gauges, corte de Intent, segmentos da Energy Bar, número de bandas, animações, haptics ou acessibilidade mensurada.

## Verificação

Os seis documentos estão indexados no README e preservam as separações Audio/Intent/Health da Fase 5 e qualidade de dados da Fase 4. A Fase 8 deve descrever cada tela, ações e estados de ausência usando estes contratos.
