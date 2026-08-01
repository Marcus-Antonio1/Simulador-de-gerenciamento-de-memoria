package so.cpu;

import so.Process;
import so.schedule.Schedule;

/**
 * Gerenciador de CPU do Sistema Operacional
 * Controla qual processo está em execução e despacha via escalonador
 */
public class CpuManager {

    private Process running;
    private int cyclesExecuted;
    private final Schedule schedule;

    public CpuManager(Schedule schedule) {
        this.schedule = schedule;
        this.running = null;
        this.cyclesExecuted = 0;
    }

    public CpuManager() {
        this(new Schedule());
    }

    /** Submete um processo ao escalonador para futura execução */
    public void submit(Process p) {
        schedule.enqueue(p);
        System.out.println("[CPU] Processo " + p + " submetido ao escalonador.");
    }

    /** Inicia a execução de todos os processos na fila do escalonador */
    public void dispatch() {
        System.out.println("[CPU] Despachando processos...");
        schedule.run();
        cyclesExecuted++;
    }

    /** Coloca um processo diretamente em execução (sem escalonador) */
    public void execute(Process p) {
        this.running = p;
        System.out.println("[CPU] Executando diretamente: " + p);
    }

    /** Libera a CPU do processo atual */
    public void release() {
        if (running != null) {
            System.out.println("[CPU] Liberando CPU de: " + running);
            running = null;
        }
    }

    public Process getRunning()    { return running; }
    public boolean isIdle()        { return running == null; }
    public int getCyclesExecuted() { return cyclesExecuted; }
}