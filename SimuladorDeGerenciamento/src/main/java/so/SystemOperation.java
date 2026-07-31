package so;

import so.cpu.CpuManager;
import so.memory.MemoryManager;
import so.memory.Strategy;
import so.schedule.Schedule;

/**
 * Camada de chamadas de sistema (System Calls).
 *
 * Centraliza o acesso ao MemoryManager, CpuManager e Schedule,
 * assim como um SO real expõe syscalls como ponto de entrada único
 * para operações privilegiadas.
 */
public class SystemOperation {

    public static MemoryManager mm;
    public static CpuManager cm;
    public static Schedule schedule;

    /**
     * Executa uma chamada de sistema.
     *
     * @param type         tipo da syscall (CREATE, READ, WRITE, DELETE)
     * @param p            processo alvo (null em CREATE_PROCESS)
     * @param sizeInMemory tamanho em unidades de memória (usado apenas em CREATE_PROCESS)
     * @return o processo criado (CREATE_PROCESS), seus dados (READ_PROCESS), ou null
     */
    public static Object systemCall(SystemCallType type, Process p, int sizeInMemory) {
        return switch (type) {
            case CREATE_PROCESS -> {
                System.out.println("\n[SYS] CREATE_PROCESS — tamanho: " + sizeInMemory);
                if (mm == null) mm = new MemoryManager(Strategy.BEST_FIT);
                if (cm == null) cm = new CpuManager();
                if (schedule == null) schedule = new Schedule();
                yield new Process(sizeInMemory);
            }
            case WRITE_PROCESS -> {
                System.out.println("[SYS] WRITE_PROCESS — " + p);
                mm.write(p);
                yield null;
            }
            case DELETE_PROCESS -> {
                System.out.println("[SYS] DELETE_PROCESS — " + p);
                mm.delete(p);
                yield null;
            }
            case READ_PROCESS -> {
                System.out.println("[SYS] READ_PROCESS — " + p);
                String data = p.getData();
                System.out.println("[SYS] Dados lidos: " + data.substring(0, Math.min(20, data.length())) + "...");
                yield data;
            }
        };
    }
}
