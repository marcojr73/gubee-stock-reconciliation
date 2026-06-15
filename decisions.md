# DECISIONS.md

Decisões arquiteturais estão disponíveis no arquivo [conventions.md](conventions.md).

## 1. Interpretação do Problema

O objetivo é implementar um microsserviço responsável pelo gerenciamento de estoque de produtos vendidos em marketplaces.

O sistema deve:

* Manter o estoque atualizado de cada produto.
* Processar eventos de compra, cancelamento e restauração de estoque.
* Garantir consistência mesmo diante de eventos duplicados, concorrência e falhas de processamento.
* Permitir rastreabilidade de todas as alterações realizadas no estoque.

---

## 2. Fonte da Verdade do Estoque

O próprio microsserviço é a fonte da verdade do estoque.

As seguintes premissas foram adotadas:

* Um produto é identificado de forma única pela combinação `sku + accountId`.
* Um pedido é identificado de forma única por `externalOrderId`.
* O estoque nunca pode assumir valores negativos.
* Eventos de compra reduzem o estoque disponível.
* Eventos de cancelamento ou restauração aumentam o estoque disponível.
* O saldo atual do estoque é representado pelo atributo `quantity` da entidade `StockEntity`.

A entidade `StockHistory` mantém o histórico das movimentações realizadas, permitindo auditoria e rastreabilidade.

---

## 3. Idempotência

Como o Kafka trabalha com o modelo *at least once delivery*, uma mesma mensagem pode ser entregue mais de uma vez.

Para evitar processamento duplicado, cada evento recebido é armazenado na entidade `StockHistory`, onde o campo `eventId` possui uma restrição de unicidade.

Antes de processar um evento, o sistema verifica se o `eventId` já foi registrado. Caso exista, o evento é considerado duplicado e seu processamento é ignorado.

Essa abordagem garante que o mesmo evento produza efeito apenas uma vez no estoque, mesmo que seja recebido múltiplas vezes.

### Trade-off

* A solução exige consultas e armazenamento permanente dos eventos processados.
* O volume da tabela de histórico cresce continuamente, exigindo estratégias futuras de arquivamento ou particionamento.

---

## 4. Eventos Fora de Ordem

O sistema utiliza `accountId` como chave de partição do Kafka.

Dessa forma, todos os eventos de uma mesma conta são enviados para a mesma partição, permitindo que sejam consumidos na ordem em que foram produzidos.

Caso seja identificado um evento cuja sequência lógica não possa ser aplicada ao estado atual do estoque, ele é considerado inconsistente e registrado na entidade `EventEntity` com o status `INCONSISTENCY` para posterior análise.

---

## 5. Concorrência

Foi adotado controle de concorrência otimista através da anotação `@Version` do Hibernate.

Durante a atualização de um registro, o Hibernate valida se nenhuma outra transação alterou a mesma linha desde sua leitura. Caso uma alteração concorrente seja detectada, uma exceção de versão é lançada e a transação é revertida.

Para aumentar a resiliência, o processamento utiliza retentativas automáticas de até três execuções em caso de falha de concorrência.

### Trade-off

* A abordagem funciona bem quando conflitos são pouco frequentes.
* Em cenários de alta concorrência, podem ocorrer muitas falhas de versão, aumentando o número de retentativas e o consumo de recursos.
* Não garante ausência de conflitos; apenas detecta e trata conflitos quando eles acontecem.

---

## 6. Simplificações Realizadas

Para manter o escopo do desafio focado nas regras de negócio do estoque, algumas simplificações foram adotadas:

* Os endpoints não possuem autenticação ou autorização.
* Assume-se que a autenticação seja realizada por um serviço externo responsável pela emissão e validação de tokens.
* O campo `accountId` é recebido diretamente no payload do endpoint de eventos.
* Em um ambiente produtivo, o `accountId` deveria ser extraído de um token JWT validado, evitando manipulação indevida por clientes externos.
* Para simplificação do uso com Docker, as credenciais foram armazenadas no arquivo `application.properties`.