# Plano de estudos - 6 semanas, 10 horas por semana

| Semana | Objetivo | Evidência de aprendizagem |
| --- | --- | --- |
| 1 | EDA, JSON e Kafka | Publicar e consumir um evento |
| 2 | Partições, grupos e offsets | Explicar o comportamento de 2 Consumers |
| 3 | Retry e Circuit Breaker | Reproduzir falha do broker e observar estados |
| 4 | Fallback e recuperação | Recuperar eventos pendentes sem trocar eventId |
| 5 | Idempotência, DLT e Outbox (evolução) | Explicar perda, duplicação e alternativas persistentes |
| 6 | Testes, troubleshooting e entrevista | Demonstrar o projeto e justificar trade-offs |

## Rotina diária (2h)
- 20 minutos: conceitos em suas próprias palavras.
- 70 minutos: programação / execução do laboratório.
- 20 minutos: experimento com falha controlada.
- 10 minutos: resumo do que aprendeu e dúvidas.

## Desafio final
Explique para um entrevistador como o sistema reage quando: (a) Kafka cai antes do ACK; (b) Consumer para; (c) Producer reinicia com 100 itens pendentes; (d) mensagem chega duas vezes; (e) o Consumer processa mas falha antes do commit do offset.
