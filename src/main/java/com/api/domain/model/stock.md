# specs.md - Regras de Negócio do Estoque

## 1. Identificação do Estoque

A chave única do estoque é composta por: **`accountId + sku`**

- Mesmo SKU em diferentes contas são independentes
- Marketplace não faz parte da chave (estoque é global por conta/SKU)

---

## 2. Operações e seus Efeitos

| Tipo de Evento | Efeito no Estoque | Condição |
|----------------|-------------------|-----------|
| `STOCK_ADJUSTED` | Estoque = `quantity` (substituição) | Sempre aplicado |
| `ORDER_CREATED` | Estoque -= `quantity` | Estoque >= quantity |
| `ORDER_CANCELLED` | Estoque += `quantity` | Pedido já havia baixado |
| `MARKETPLACE_STOCK_RESTORED` | Estoque += `quantity` | Apenas se pedido não foi cancelado após restauração |

---

## 3. Idempotência

- **Chave primária**: `eventId`
- Evento com mesmo `eventId` processado duas vezes → segunda é ignorada silenciosamente
- `ORDER_CANCELLED` duplicado para mesmo `externalOrderId` + `accountId` + `sku` → ignora após primeira aplicação

---

## 4. Eventos Fora de Ordem

| Caso | Comportamento |
|------|----------------|
| `ORDER_CANCELLED` antes do `ORDER_CREATED` | Marcar evento como **PENDING**, tentar novamente após 30s (até 3 tentativas). Se persistir, marcar **INCONSISTENT** |
| `MARKETPLACE_STOCK_RESTORED` antes do pedido | Armazenar e aplicar quando pedido chegar |

---

## 5. Concorrência

- **Controle otimista** (versão/database lock) na atualização do estoque
- Operações concorrentes no mesmo `accountId+sku` são processadas sequencialmente
- **Estoque negativo não permitido** - operação rejeitada se saldo < quantity em `ORDER_CREATED`

---

## 6. Fonte da Verdade

**A Gubee é a fonte da verdade.**

- Todos os eventos passam pelo serviço
- Marketplace pode recompor, mas isso é tratado como evento externo
- Ajustes manuais são eventos `STOCK_ADJUSTED`

---

## 7. Rastreabilidade

Todo evento processado gera registro no histórico contendo:
- `eventId`
- `type`
- `quantity`
- `stockBefore`
- `stockAfter`
- `occurredAt`
- `processedAt`
- `status` (APPLIED/IGNORED/REJECTED/PENDING)

---

## 8. Resumo dos Comportamentos por Cenário

| Cenário | Comportamento Esperado |
|---------|------------------------|
| Ajuste inicial | `STOCK_ADJUSTED` → estoque = 10 |
| Pedido baixa | 10 → 8 após `ORDER_CREATED quantity=2` |
| Cancelamento devolve | 8 → 10 após `ORDER_CANCELLED` |
| Evento duplicado | Mesmo `eventId` rejeitado na segunda vez |
| Cancelamento duplicado | Segundo cancelamento ignorado |
| Cancelamento antes do pedido | Pendente até pedido chegar |
| Concorrência | Operações serializadas, sem negativo |
| Recomposição do marketplace | Restauração aplicada, cancelamento não devolve duas vezes |