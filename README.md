# Codificando Teste Unitário

Projeto Java com JUnit 5 para validar regras de negócio da classe `ValidadorUsuario`.

## O que é testado

- Nome de usuário: aceita apenas tamanhos entre 3 e 20 caracteres.
- Email: valida presença de parte local, `@`, domínio e TLD alfabético com pelo menos 2 letras.
- Senha: exige pelo menos 8 caracteres, uma letra e um número.

## Destaques da suíte de testes

- Testes organizados por regra com `@Nested`.
- Saída legível com `@DisplayName`.
- Vários cenários por regra com `@ParameterizedTest`.
- Casos nulos e vazios com `@NullAndEmptySource`.
- Testes de fronteira para evitar regressões em limites como 2/3 e 20/21 caracteres.
- Teste dinâmico com `@TestFactory` para provar a propriedade completa do tamanho do nome.

## Como executar

```bash
mvn test
```

Resultado esperado:

```text
Tests run: 70, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```
