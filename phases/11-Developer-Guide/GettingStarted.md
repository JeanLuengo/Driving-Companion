# Primeiros passos

Status: `draft-reviewed`. Fonte: [DECISIONS](../../DECISIONS.md).

Kotlin e Jetpack Compose são decididos (DEC-020). Existe agora um protótipo compilável em `android-app/`, com JDK 17, Gradle Wrapper 9.6.0, AGP 9.4.0, Kotlin 2.3.21, Compose BOM 2026.08.00 e SDK 37. Esses valores são bootstrap provisório, não decisões definitivas de produto.

Para testar localmente: definir `JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home`, entrar em `android-app/` e executar `./gradlew test`. O `local.properties` aponta para o SDK local e permanece ignorado pelo Git. Segredos nunca entram no repositório ou documentação.

## Gate

O build/teste local foi verificado em 2026-09-08. Ainda falta provar o fluxo em outro clone/máquina, instalar em aparelho e decidir package ID, `minSdk`, distribuição e licença.

## Referências
[Prontidão](ImplementationReadiness.md) · [OPEN-003, OPEN-020–021](../../TODO_ARCHITECTURE.md)
