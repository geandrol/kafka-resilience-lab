# Cookbook - Receitas de mensageria

## 1. Fluxo feliz
**Conceito:** o Producer envia um evento ao Kafka; o Consumer recebe de forma assíncrona. Como uma caixa de correio: quem envia não precisa esperar o destinatário abrir a carta.

**Receita:** `docker compose up -d`; execute Consumer e Producer; envie o POST de `requests.http`.

**Resultado:** resposta HTTP 202 com `PUBLISHED`, e o Consumer imprime os dados e o offset no console.

**Pergunta de entrevista:** `PUBLISHED` significa que o e-mail foi enviado? **Não**. Significa que o broker confirmou o registro; o Consumer ainda precisa processar.

## 2. Consumer desligado
**Conceito:** Kafka retém eventos pelo prazo de retenção e registra o progresso do grupo por offsets.

**Receita:** pare o Consumer, faça três POSTs, abra o Kafka UI, reinicie o Consumer.

**Observe:** as mensagens acumuladas são consumidas após a retomada, respeitando as condições de retenção.

**Desafio:** execute duas instâncias do Consumer no mesmo grupo; explique por que não recebem todas as mensagens individualmente.

## 3. Kafka desligado e Retry
**Conceito:** o Retry tenta novamente quando a publicação falha. Falhas prolongadas não devem resultar em chamadas sem limite.

**Receita:** `docker compose stop kafka`; faça um POST e observe o status `PENDING`. Compare o tempo de resposta e os logs de tentativas.

**Cuidado:** o Spring Kafka também implementa seus próprios mecanismos de retry. O laboratório usa `retries: 0` no Producer para facilitar a observação do Retry de aplicação.

## 4. Fallback e recuperação
**Conceito:** após as tentativas falharem, a solicitação é armazenada em memória por esta aplicação.

**Receita:** consulte `GET /api/emails/pending`, execute `docker compose start kafka` e depois `POST /api/emails/pending/retry`.

**Resultado:** itens confirmados saem da fila após ACK do Kafka.

**Limitação crítica:** reiniciar o Producer APAGA todas as pendências. Mesmo após ACK desconhecido, uma republicação pode gerar duplicatas.

## 5. Circuit Breaker
**Conceito:** CLOSED permite chamadas; OPEN as bloqueia; HALF_OPEN testa se a dependência se recuperou.

**Receita:** desligue o Kafka e faça cinco ou mais POSTs; consulte `GET /actuator/circuitbreakers` e acompanhe as transições.

**Pergunta:** por que ele existe além do Retry? Porque quando a falha persiste, reduz chamadas inúteis à dependência indisponível.

## 6. Consumer Groups, partições e offsets
**Conceito:** partições permitem paralelismo; a ordenação é garantida dentro da partição, não de todo o tópico.

**Receita:** utilize Kafka UI, veja a partição e offset dos eventos, inicie novas instâncias de Consumer. Este laboratório usa auto-criação de tópico para simplificar; em produção defina partições e replicação explicitamente.

## 7. Idempotência
**Conceito:** um evento pode ser entregue mais de uma vez. Um Consumer idempotente evita repetir efeitos colaterais.

**Receita:** modifique temporariamente o Producer para reutilizar o mesmo `eventId` e publique duas vezes.

**Resultado:** o Consumer ignora a segunda ocorrência enquanto estiver no mesmo processo. Após reiniciar, perderá a memória de deduplicação.

## 8. Próximas receitas de produção
- **DLT:** encaminhar eventos que falham permanentemente em processamento, com `DefaultErrorHandler` e `DeadLetterPublishingRecoverer`.
- **Transactional Outbox:** gravar solicitação e evento na mesma transação PostgreSQL antes de publicar.
- **Observabilidade:** Consumer Lag, métricas de tentativas, estados do circuito, capacidade e idade das pendências.
- **Contratos:** migrar de classes JSON espelhadas para schema versionado e compatibilidade entre versões.

## Checklist de entrevista
1. Quando usar evento vs REST? Mensageria desacopla temporalmente produtor e consumidor; não substitui APIs síncronas indiscriminadamente.
2. Kafka garante exactly once para e-mails? Não de ponta a ponta. Efeitos externos exigem idempotência.
3. Qual diferença entre retry do Producer e DLT? O primeiro lida com publicação; a DLT trata processamento que falhou no Consumer.
4. Por que fila em memória não basta? Processo pode morrer, múltiplas réplicas não compartilham estado e há risco de perda.
