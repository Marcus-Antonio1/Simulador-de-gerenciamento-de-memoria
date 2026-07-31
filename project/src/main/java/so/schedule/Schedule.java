package so.schedule;

import so.Process;
import java.util.LinkedList;
import java.util.Queue;

/**
 * Escalonador de processos do Sistema Operacional.
 *
 * Responsável por decidir a ordem em que os processos são executados pela CPU.
 *
 * TODO: Implementar algoritmos de escalonamento:
 *   - FIFO (First-In, First-Out) — mais simples, sem preempção
 *   - Round Robin — execução em fatias de tempo (quantum)
 *   - SJF (Shortest Job First) — menor tempo de execução primeiro
 *   - Priority Scheduling — baseado em prioridade do processo
 */
public class Schedule {

    private final Queue<Process> readyQueue;

    public Schedule() {
        this.readyQueue = new LinkedList<>();
    }

    /** Adiciona um processo à fila de prontos. */
    public void enqueue(Process p) {
        readyQueue.add(p);
        System.out.println("[SCHED] Processo " + p + " adicionado à fila de prontos.");
    }

    /** Retorna o próximo processo a ser executado (FIFO). */
    public Process next() {
        return readyQueue.poll();
    }

    /** Retorna o número de processos na fila. */
    public int size() {
        return readyQueue.size();
    }
}
