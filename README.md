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

- [ ] Implementar o escalonador de processos (`Schedule.java`)
- [ ] Implementar o gerenciador de CPU (`CpuManager.java`)
- [ ] Adicionar interface de linha de comando (CLI) interativa
- [ ] Implementar testes unitários com JUnit 5
- [ ] Adicionar visualização gráfica do estado da memória
- [ ] Suporte à estratégia **Next Fit**
- [ ] Tratar corretamente a deleção na estratégia de Paginação


