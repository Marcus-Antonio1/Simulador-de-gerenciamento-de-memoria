package so;

import so.memory.MemoryManager;
import so.memory.Strategy;
import so.schedule.Schedule;
import so.cpu.CpuManager;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Interface de linha de comando interativa
 * Permite testar qualquer estratégia e sequência de operações sem recompilar
 *
 * Para executar: rode a classe CLI no lugar de Execute
 */
public class CLI {

    private static MemoryManager mm;
    private static CpuManager cpu;
    private static final Map<String, Process> processes = new HashMap<>();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        printBanner();
        selectStrategy();

        String input;
        while (true) {
            System.out.print("\n> ");
            input = scanner.nextLine().trim();
            if (input.isBlank()) continue;
            handleCommand(input.split("\\s+"));
        }
    }

    private static void handleCommand(String[] parts) {
        switch (parts[0].toLowerCase()) {
            case "create" -> {
                if (parts.length < 3) { help(); return; }
                String name = parts[1];
                int size;
                try { size = Integer.parseInt(parts[2]); }
                catch (NumberFormatException e) { System.out.println("Tamanho inválido."); return; }
                Process p = new Process(size);
                p.setId(name); // usa o nome como ID para facilitar referência
                processes.put(name, p);
                System.out.println("Processo '" + name + "' criado (tamanho: " + size + ").");
            }
            case "alloc" -> {
                if (parts.length < 2) { help(); return; }
                Process p = processes.get(parts[1]);
                if (p == null) { System.out.println("Processo não encontrado: " + parts[1]); return; }
                mm.write(p);
            }
            case "delete" -> {
                if (parts.length < 2) { help(); return; }
                Process p = processes.get(parts[1]);
                if (p == null) { System.out.println("Processo não encontrado: " + parts[1]); return; }
                mm.delete(p);
                processes.remove(parts[1]);
            }
            case "status" -> mm.printPublicStatus();
            case "submit" -> {
                if (parts.length < 2) { help(); return; }
                Process p = processes.get(parts[1]);
                if (p == null) { System.out.println("Processo não encontrado."); return; }
                cpu.submit(p);
            }
            case "dispatch" -> cpu.dispatch();
            case "help"     -> help();
            case "exit"     -> { System.out.println("Encerrando."); System.exit(0); }
            default         -> System.out.println("Comando desconhecido. Digite 'help'.");
        }
    }

    private static void selectStrategy() {
        System.out.println("Escolha a estratégia de alocação:");
        System.out.println("  1 - First Fit");
        System.out.println("  2 - Next Fit");
        System.out.println("  3 - Best Fit");
        System.out.println("  4 - Worst Fit");
        System.out.println("  5 - Paging");
        System.out.print("> ");

        Strategy strategy = switch (scanner.nextLine().trim()) {
            case "1" -> Strategy.FIRST_FIT;
            case "2" -> Strategy.NEXT_FIT;
            case "3" -> Strategy.BEST_FIT;
            case "4" -> Strategy.WORST_FIT;
            case "5" -> Strategy.PAGING;
            default  -> { System.out.println("Opção inválida, usando Best Fit."); yield Strategy.BEST_FIT; }
        };

        System.out.println("Estratégia selecionada: " + strategy);

        System.out.println("\nEscolha o algoritmo de escalonamento:");
        System.out.println("  1 - FIFO");
        System.out.println("  2 - Round Robin (quantum=2)");
        System.out.println("  3 - SJF");
        System.out.print("> ");

        Schedule.Algorithm sched = switch (scanner.nextLine().trim()) {
            case "2" -> Schedule.Algorithm.ROUND_ROBIN;
            case "3" -> Schedule.Algorithm.SJF;
            default  -> Schedule.Algorithm.FIFO;
        };

        Schedule schedule = new Schedule(sched, 2);
        mm  = new MemoryManager(strategy);
        cpu = new CpuManager(schedule);
    }

    private static void help() {
        System.out.println("""
            Comandos disponíveis:
              create <nome> <tamanho>  — cria um processo
              alloc  <nome>            — aloca o processo na memória
              delete <nome>            — remove o processo da memória
              status                   — exibe o estado atual da memória
              submit <nome>            — envia processo ao escalonador
              dispatch                 — executa todos os processos na fila do escalonador
              help                     — exibe esta ajuda
              exit                     — encerra o simulador
            """);
    }

    private static void printBanner() {
        System.out.println("""
            ╔══════════════════════════════════════╗
            ║   Simulador de Gerenciamento de SO   ║
            ║   Digite 'help' para ver os comandos ║
            ╚══════════════════════════════════════╝
            """);
    }
}