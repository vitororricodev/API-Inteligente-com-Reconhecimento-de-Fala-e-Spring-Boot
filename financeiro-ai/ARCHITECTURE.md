# Architecture Decisions

- LLM = interpretador de intenção, nunca fonte de verdade.
- Tool Calling = fronteira entre linguagem natural e serviços Java.
- Services = regras de negócio e validações financeiras.
- Repositories = única camada de persistência.
- `BigDecimal` para dinheiro.
- `Clock` para datas relativas testáveis.
- IDs de categoria não são aceitos do LLM; a Tool resolve o nome no banco.
- `ToolResult` estruturado impede confirmação de sucesso quando a operação falha.
- STT e TTS ficam fora do `ChatClient`.
- Orçamento consumido/restante é derivado das transações, não persistido.
