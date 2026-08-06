# 🧠 Gerenciador de Memória — Memory Manager Simulator

> Simulador de gerenciamento de memória de sistemas operacionais implementado em Java. Suporta múltiplas estratégias de alocação: **First Fit**, **Best Fit**, **Worst Fit** e **Paginação**.

---

## 📋 Sobre o Projeto

Este projeto simula o funcionamento de um **Gerenciador de Memória** de um Sistema Operacional, demonstrando como processos são alocados e liberados da memória física utilizando diferentes algoritmos de alocação.

É um projeto acadêmico voltado ao estudo prático dos conceitos de **Sistemas Operacionais**, especificamente o subsistema de gerência de memória.

---

## 🚀 Funcionalidades

- ✅ Criação de processos com tamanho configurável
- ✅ Alocação de memória com **First Fit** (Primeiro Encaixe)
- ✅ Alocação de memória com **Best Fit** (Melhor Encaixe)
- ✅ Alocação de memória com **Worst Fit** (Pior Encaixe)
- ✅ Alocação de memória por **Paginação**
- ✅ Remoção de processos da memória
- ✅ Visualização do estado da memória física após cada operação

---

## ⚙️ Pré-requisitos

- **Java** 8 ou superior (JDK)
- **IDE recomendada:** Eclipse IDE (o projeto já contém `.classpath` e `.project` configurados)

---

## Como Executar

### Via Eclipse

1. Clone o repositório:
   ```bash
   git clone https://github.com/seu-usuario/GerenciadorDeMemoria.git
   ```
2. Abra o Eclipse e importe o projeto:
   `File → Import → Existing Projects into Workspace`
3. Selecione a pasta do projeto e clique em **Finish**
4. Execute a classe `Execute.java` como **Java Application**

### Via terminal (linha de comando)

```bash
# Compile o projeto
javac -d bin src/so/**/*.java src/so/*.java

# Execute
java -cp bin so.Execute
```

---

## 🧪 Cenário de Teste (Execute.java)

O cenário padrão demonstra o funcionamento do algoritmo **Best Fit** com a seguinte sequência:

| Ação | Processo | Tamanho |
|------|----------|---------|
| Criar e alocar | p1 | 20 unidades |
| Criar e alocar | p2 | 38 unidades |
| Criar e alocar | p3 | 38 unidades |
| Criar e alocar | p4 | 20 unidades |
| **Deletar** | p3 | — |
| Criar e alocar | p5 | 8 unidades |
| **Deletar** | p5 | — |
| Criar e alocar | p6 | 12 unidades |

> 💡 Para testar outras estratégias, altere a linha em `SystemOperation.java`:
> ```java
> mm = new MemoryManager(Strategy.FIRST_FIT);  // ou WORST_FIT, PAGING
> ```

---

## 🖥️ Modo Interativo (CLI)

O simulador possui uma interface de linha de comando interativa que permite testar qualquer combinação de estratégia e escalonador sem precisar alterar o código.

Para executar, rode a classe `CLI` no lugar de `Execute`.

### Configuração inicial

Ao iniciar, o simulador pede duas escolhas:

**1. Estratégia de alocação de memória:**
| Opção | Estratégia | Descrição |
|-------|-----------|-----------|
| 1 | First Fit | Aloca no primeiro bloco livre suficiente |
| 2 | Next Fit | Continua do ponto da última alocação (circular) |
| 3 | Best Fit | Menor bloco que caiba o processo |
| 4 | Worst Fit | Maior bloco disponível |
| 5 | Paging | Divide em páginas e aloca em frames não contíguos |

**2. Algoritmo de escalonamento:**
| Opção | Algoritmo | Descrição |
|-------|-----------|-----------|
| 1 | FIFO | Ordem de chegada, sem preempção |
| 2 | Round Robin | Fatias de tempo iguais (quantum = 2) |
| 3 | SJF | Menor job primeiro |

### Comandos

| Comando | Descrição |
|---------|-----------|
| `create <nome> <tamanho>` | Cria um processo com o nome e tamanho informados |
| `alloc <nome>` | Aloca o processo na memória física |
| `delete <nome>` | Remove o processo da memória |
| `list` | Lista todos os processos criados na sessão |
| `status` | Exibe o estado atual da memória com visualização gráfica |
| `submit <nome>` | Envia o processo para a fila do escalonador |
| `dispatch` | Executa todos os processos na fila do escalonador |
| `help` | Exibe os comandos disponíveis |
| `exit` | Encerra o simulador |

### Exemplo de sessão

```
[BEST_FIT | FIFO] > create p1 20
  ✔ Processo 'p1' criado com tamanho 20.

[BEST_FIT | FIFO] > alloc p1
[MEM] p1 alocado nas posições [0 - 19].

[BEST_FIT | FIFO] > create p2 30
[BEST_FIT | FIFO] > alloc p2
[BEST_FIT | FIFO] > status

[BEST_FIT | FIFO] > delete p1
[BEST_FIT | FIFO] > exit
```

---

## 📊 Estratégias de Alocação

| Estratégia | Descrição |
|------------|-----------|
| **First Fit** | Aloca no primeiro espaço livre que seja suficiente |
| **Best Fit** | Aloca no menor espaço livre que caiba o processo (minimiza fragmentação) |
| **Worst Fit** | Aloca no maior espaço livre disponível |
| **Paging** | Divide o processo em páginas e aloca em frames não contíguos |

---

## 📌 Conceitos Implementados

- **Memória Física:** Array de 128 posições simulando a RAM
- **Memória Lógica:** Mapeamento de páginas por processo (paginação)
- **Fragmentação Externa:** Observável nos algoritmos First/Best/Worst Fit
- **System Calls:** Interface unificada para criação, escrita, leitura e deleção de processos

---

## 🛣️ Roadmap — Próximas Melhorias

- [x] Implementar o escalonador de processos (`Schedule.java`)
- [x] Implementar o gerenciador de CPU (`CpuManager.java`)
- [ ] Adicionar interface de linha de comando (CLI) interativa
- [ ] Implementar testes unitários com JUnit 5
- [ ] Adicionar visualização gráfica do estado da memória
- [x] Suporte à estratégia **Next Fit**
- [x] Tratar corretamente a deleção na estratégia de Paginação


