package so;

import so.memory.MemoryManager;
import so.memory.Strategy;
import so.schedule.Schedule;
import so.cpu.CpuManager;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Interface de linha de comando interativa.
 * Permite testar qualquer estratégia e sequência de operações sem recompilar.
 *
 * Para executar: rode a classe CLI no lugar de Execute.
 */
public class CLI {

    private static MemoryManager mm;
    private static CpuManager cpu;
    private static Strategy currentStrategy;
    private static Schedule.Algorithm currentAlgorithm;
    private static final Map<String, Process> processes = new HashMap<>();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        printBanner();
        selectStrategy();
        help();

        String input;
        while (true) {
            System.out.print("\n[" + currentStrategy + " | " + currentAlgorithm + "] > ");
            input = scanner.nextLine().trim();
            if (input.isBlank()) continue;
            handleCommand(input.split("\\s+"));
        }
    }

    private static void printBanner() {
    }

    private static void handleCommand(String[] parts) {
        switch (parts[0].toLowerCase()) {
            case "create" -> {
                if (parts.length < 3) {
                    System.out.println("  Uso correto: create <nome> <tamanho>");
                    System.out.println("  Exemplo:     create p1 20");
                    return;
                }
                String name = parts[1];
                int size;
                try { size = Integer.parseInt(parts[2]); }
                catch (NumberFormatException e) {
                    System.out.println("  Erro: tamanho deve ser um número inteiro. Ex: create p1 20");
                    return;
                }
                if (size <= 0) {
                    System.out.println("  Erro: tamanho deve ser maior que zero.");
                    return;
                }
                Process p = new Process(size);
                p.setId(name);
                processes.put(name, p);
                System.out.println("  ✔ Processo '" + name + "' criado com tamanho " + size + ".");
                System.out.println("    Próximo passo: use 'alloc " + name + "' para alocá-lo na memória.");
            }
            case "alloc" -> {
                if (parts.length < 2) {
                    System.out.println("  Uso correto: alloc <nome>");
                    System.out.println("  Exemplo:     alloc p1");
                    return;
                }
                Process p = processes.get(parts[1]);
                if (p == null) {
                    System.out.println("  Erro: processo '" + parts[1] + "' não encontrado.");
                    System.out.println("  Dica: use 'list' para ver os processos criados.");
                    return;
                }
                mm.write(p);
            }
            case "delete" -> {
                if (parts.length < 2) {
                    System.out.println("  Uso correto: delete <nome>");
                    System.out.println("  Exemplo:     delete p1");
                    return;
                }
                Process p = processes.get(parts[1]);
                if (p == null) {
                    System.out.println("  Erro: processo '" + parts[1] + "' não encontrado.");
                    System.out.println("  Dica: use 'list' para ver os processos na memória.");
                    return;
                }
                mm.delete(p);
                processes.remove(parts[1]);
                System.out.println("  ✔ Processo '" + parts[1] + "' removido.");
            }
            case "list" -> {
                if (processes.isEmpty()) {
                    System.out.println("  Nenhum processo criado ainda. Use 'create <nome> <tamanho>'.");
                } else {
                    System.out.println("  Processos criados nesta sessão:");
                    processes.forEach((name, p) ->
                            System.out.println("    • " + name + " — tamanho: " + p.getSizeInMemory()));
                }
            }
            case "status" -> mm.printPublicStatus();
            case "submit" -> {
                if (parts.length < 2) {
                    System.out.println("  Uso correto: submit <nome>");
                    System.out.println("  Exemplo:     submit p1");
                    return;
                }
                Process p = processes.get(parts[1]);
                if (p == null) {
                    System.out.println("  Erro: processo '" + parts[1] + "' não encontrado.");
                    return;
                }
                cpu.submit(p);
                System.out.println("  ✔ Processo '" + parts[1] + "' enviado ao escalonador.");
                System.out.println("    Use 'dispatch' para executar a fila.");
            }
            case "dispatch" -> {
                cpu.dispatch();
            }
            case "help"  -> help();
            case "exit"  -> {
                System.out.println("\n  Encerrando o simulador. Até mais!");
                System.exit(0);
            }
            default -> {
                System.out.println("  Comando desconhecido: '" + parts[0] + "'");
                System.out.println("  Digite 'help' para ver os comandos disponíveis.");
            }
        }
    }

    private static void selectStrategy() {
        System.out.println("┌─ PASSO 1: Estratégia de Alocação de Memória ────────────────┐");
        System.out.println("│  1 - First Fit   (primeiro bloco livre suficiente)           │");
        System.out.println("│  2 - Next Fit    (continua do ponto da última alocação)      │");
        System.out.println("│  3 - Best Fit    (menor bloco que caiba — menos desperdício) │");
        System.out.println("│  4 - Worst Fit   (maior bloco disponível)                    │");
        System.out.println("│  5 - Paging      (divide em páginas, frames não contíguos)   │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
        System.out.print("  Escolha [1-5]: ");

        currentStrategy = switch (scanner.nextLine().trim()) {
            case "1" -> Strategy.FIRST_FIT;
            case "2" -> Strategy.NEXT_FIT;
            case "3" -> Strategy.BEST_FIT;
            case "4" -> Strategy.WORST_FIT;
            case "5" -> Strategy.PAGING;
            default  -> { System.out.println("  Opção inválida, usando Best Fit."); yield Strategy.BEST_FIT; }
        };
        System.out.println("  ✔ Estratégia: " + currentStrategy);

        System.out.println();
        System.out.println("┌─ PASSO 2: Algoritmo de Escalonamento de Processos ──────────┐");
        System.out.println("│  1 - FIFO         (ordem de chegada, sem preempção)          │");
        System.out.println("│  2 - Round Robin  (fatias de tempo iguais, quantum = 2)      │");
        System.out.println("│  3 - SJF          (menor job primeiro, sem preempção)        │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
        System.out.print("  Escolha [1-3]: ");

        currentAlgorithm = switch (scanner.nextLine().trim()) {
            case "2" -> Schedule.Algorithm.ROUND_ROBIN;
            case "3" -> Schedule.Algorithm.SJF;
            default  -> Schedule.Algorithm.FIFO;
        };
        System.out.println("  ✔ Escalonador: " + currentAlgorithm);
        System.out.println();

        mm  = new MemoryManager(currentStrategy);
        cpu = new CpuManager(new Schedule(currentAlgorithm, 2));
    }

    private static void help() {
        System.out.println();
        System.out.println("┌─ COMANDOS DISPONÍVEIS ──────────────────────────────────────┐");
        System.out.println("│  MEMÓRIA                                                     │");
        System.out.println("│    create <nome> <tamanho>  cria um processo                 │");
        System.out.println("│    alloc  <nome>            aloca na memória                 │");
        System.out.println("│    delete <nome>            remove da memória                │");
        System.out.println("│    list                     lista processos criados           │");
        System.out.println("│    status                   exibe o estado da memória        │");
        System.out.println("│                                                              │");
        System.out.println("│  ESCALONADOR / CPU                                           │");
        System.out.println("│    submit   <nome>          envia ao escalonador             │");
        System.out.println("│    dispatch                 executa a fila do escalonador    │");
        System.out.println("│                                                              │");
        System.out.println("│  GERAL                                                       │");
        System.out.println("│    help                     exibe esta ajuda                 │");
        System.out.println("│    exit                     encerra o simulador              │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
        System.out.println("  Exemplo de uso:");
        System.out.println("    create p1 20  →  alloc p1  →  create p2 30  →  alloc p2");
        System.out.println("    status        →  delete p1  →  status");
    }
}