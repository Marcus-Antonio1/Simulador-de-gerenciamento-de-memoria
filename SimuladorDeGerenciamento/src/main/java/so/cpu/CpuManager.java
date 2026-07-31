package so.cpu;

import so.Process;

/**
 * Gerenciador de CPU do Sistema Operacional
 *
 * Responsável por simular a execução dos processos na CPU
 *
 */
public class CpuManager {

    private Process running;

    public CpuManager() {
        this.running = null;
    }

    /** Inicia a execução de um processo na CPU. */
    public void execute(Process p) {
        this.running = p;
        System.out.println("[CPU] Executando: " + p);
    }

    /** Retorna o processo atualmente em execução. */
    public Process getRunning() {
        return running;
    }

    /** Verifica se a CPU está ociosa. */
    public boolean isIdle() {
        return running == null;
    }
}
