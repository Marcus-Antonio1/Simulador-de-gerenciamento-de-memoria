package so;

/**
 *
 * Demonstra o funcionamento do Gerenciador de Memória com a estratégia BEST_FIT.
 *
 * Para testar outra estratégia, altere a linha em SystemOperation.java:
 *   mm = new MemoryManager(Strategy.FIRST_FIT);  // ou WORST_FIT, PAGING
 */
public class Execute {

    public static void main(String[] args) {
        System.out.println("============================================");
        System.out.println("  Simulador de Gerenciamento de Memória");
        System.out.println("============================================\n");

        // Aloca quatro processos sequencialmente
        Process p1 = (Process) SystemOperation.systemCall(SystemCallType.CREATE_PROCESS, null, 20);
        SystemOperation.systemCall(SystemCallType.WRITE_PROCESS, p1, 0);

        Process p2 = (Process) SystemOperation.systemCall(SystemCallType.CREATE_PROCESS, null, 38);
        SystemOperation.systemCall(SystemCallType.WRITE_PROCESS, p2, 0);

        Process p3 = (Process) SystemOperation.systemCall(SystemCallType.CREATE_PROCESS, null, 38);
        SystemOperation.systemCall(SystemCallType.WRITE_PROCESS, p3, 0);

        Process p4 = (Process) SystemOperation.systemCall(SystemCallType.CREATE_PROCESS, null, 20);
        SystemOperation.systemCall(SystemCallType.WRITE_PROCESS, p4, 0);

        // Libera p3 — cria um buraco de 38 posições no meio da memória
        SystemOperation.systemCall(SystemCallType.DELETE_PROCESS, p3, 0);

        // p5 (8 unidades): Best Fit escolhe o menor bloco disponível que caiba
        Process p5 = (Process) SystemOperation.systemCall(SystemCallType.CREATE_PROCESS, null, 8);
        SystemOperation.systemCall(SystemCallType.WRITE_PROCESS, p5, 0);

        SystemOperation.systemCall(SystemCallType.DELETE_PROCESS, p5, 0);

        // p6 (12 unidades): ocupa parte do buraco deixado por p3 e p5
        Process p6 = (Process) SystemOperation.systemCall(SystemCallType.CREATE_PROCESS, null, 12);
        SystemOperation.systemCall(SystemCallType.WRITE_PROCESS, p6, 0);

        System.out.println("============================================");
        System.out.println("  Simulação concluída.");
        System.out.println("============================================");
    }
}
