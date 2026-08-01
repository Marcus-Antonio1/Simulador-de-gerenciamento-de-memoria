package so.schedule;

import so.Process;

import java.util.*;

/**
 * Escalonador de processos do Sistema Operacional.
 * Suporta três algoritmos: FIFO, Round Robin e SJF.
 */
public class Schedule {

    public enum Algorithm { FIFO, ROUND_ROBIN, SJF }

    private final Algorithm algorithm;
    private final int quantum; // usado apenas no Round Robin
    private final Queue<Process> readyQueue;

    public Schedule() {
        this(Algorithm.FIFO, 2);
    }

    public Schedule(Algorithm algorithm, int quantum) {
        this.algorithm = algorithm;
        this.quantum = quantum;
        this.readyQueue = new LinkedList<>();
    }

    /** Adiciona um processo à fila de prontos. */
    public void enqueue(Process p) {
        readyQueue.add(p);
        System.out.println("[SCHED] Processo " + p + " adicionado à fila.");
    }

    /**
     * Executa todos os processos da fila de acordo com o algoritmo configurado.
     */
    public void run() {
        System.out.println("\n[SCHED] Iniciando escalonamento — Algoritmo: " + algorithm);
        switch (algorithm) {
            case FIFO        -> runFifo();
            case ROUND_ROBIN -> runRoundRobin();
            case SJF         -> runSjf();
        }
    }

    // FIFO — executa na ordem de chegada
    private void runFifo() {
        while (!readyQueue.isEmpty()) {
            Process p = readyQueue.poll();
            System.out.println("[SCHED][FIFO] Executando: " + p
                    + " por " + p.getSizeInMemory() + " unidade(s) de tempo");
        }
        System.out.println("[SCHED][FIFO] Todos os processos concluídos.");
    }

    // Round Robin — cada processo executa por no máximo 'quantum' unidades
    private void runRoundRobin() {
        Map<String, Integer> remaining = new LinkedHashMap<>();
        for (Process p : readyQueue) {
            remaining.put(p.getId(), p.getSizeInMemory());
        }

        Queue<Process> queue = new LinkedList<>(readyQueue);
        readyQueue.clear();

        while (!queue.isEmpty()) {
            Process p = queue.poll();
            int timeLeft = remaining.get(p.getId());

            if (timeLeft <= quantum) {
                System.out.println("[SCHED][RR] Executando: " + p
                        + " por " + timeLeft + " unidade(s) — concluído");
                remaining.remove(p.getId());
            } else {
                System.out.println("[SCHED][RR] Executando: " + p
                        + " por " + quantum + " unidade(s) — restam " + (timeLeft - quantum));
                remaining.put(p.getId(), timeLeft - quantum);
                queue.add(p); // volta para o fim da fila
            }
        }
        System.out.println("[SCHED][RR] Todos os processos concluídos.");
    }

    // SJF — executa o processo de menor tamanho primeiro
    private void runSjf() {
        List<Process> sorted = new ArrayList<>(readyQueue);
        sorted.sort(Comparator.comparingInt(Process::getSizeInMemory));
        readyQueue.clear();

        for (Process p : sorted) {
            System.out.println("[SCHED][SJF] Executando: " + p
                    + " por " + p.getSizeInMemory() + " unidade(s) de tempo");
        }
        System.out.println("[SCHED][SJF] Todos os processos concluídos.");
    }

    public int size() { return readyQueue.size(); }
    public boolean isEmpty() { return readyQueue.isEmpty(); }
}