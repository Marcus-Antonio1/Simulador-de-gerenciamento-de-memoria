package so.memory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import so.Process;

/**
 * Gerenciador de Memória do Sistema Operacional.
 *
 * Suporta quatro estratégias de alocação:
 * - FIRST_FIT: aloca no primeiro bloco livre suficiente
 * - BEST_FIT:  aloca no menor bloco livre suficiente (menor fragmentação)
 * - WORST_FIT: aloca no maior bloco livre disponível
 * - PAGING:    divide o processo em páginas e aloca em frames não contíguos
 */
public class MemoryManager {

    private static final int MEMORY_SIZE = 128;

    private final String[] physicMemory;
    private final Map<String, List<FrameMemory>> logicalMemory;
    private final int pageSize;
    private final Strategy strategy;

    public MemoryManager(Strategy strategy, int pageSize) {
        this.physicMemory = new String[MEMORY_SIZE];
        this.strategy = strategy;
        this.logicalMemory = new HashMap<>();
        this.pageSize = pageSize;
    }

    public MemoryManager(Strategy strategy) {
        this(strategy, 2);
    }

    // -------------------------------------------------------------------------
    // API pública
    // -------------------------------------------------------------------------

    public void write(Process p) {
        switch (strategy) {
            case FIRST_FIT -> writeUsingFirstFit(p);
            case BEST_FIT  -> writeUsingBestFit(p);
            case WORST_FIT -> writeUsingWorstFit(p);
            case PAGING    -> writeUsingPaging(p);
        }
    }

    /**
     * Remove o processo da memória física e da tabela de páginas (se paginação)
     * Funciona corretamente para todas as estratégias
     */
    public void delete(Process p) {
        // Remove da tabela de páginas lógica (paginação)
        if (logicalMemory.containsKey(p.getId())) {
            List<FrameMemory> frames = logicalMemory.remove(p.getId());
            for (FrameMemory frame : frames) {
                int frameStart = frame.getFrameNumber() * pageSize;
                int frameEnd = Math.min(frameStart + pageSize, MEMORY_SIZE);
                for (int i = frameStart; i < frameEnd; i++) {
                    physicMemory[i] = null;
                }
            }
        } else {
            // Remove da memória contígua (First/Best/Worst Fit)
            for (int i = 0; i < physicMemory.length; i++) {
                if (p.getId().equals(physicMemory[i])) {
                    physicMemory[i] = null;
                }
            }
        }

        System.out.println("[MEM] Processo " + p + " removido da memória");
        printMemoryStatus();
    }

    public Map<String, List<FrameMemory>> getLogicalMemory() {
        return logicalMemory;
    }

    // -------------------------------------------------------------------------
    // Estratégias de alocação
    // -------------------------------------------------------------------------

    private void writeUsingFirstFit(Process p) {
        System.out.println("[MEM] Estratégia: First Fit — alocando " + p);
        int currentSize = 0;

        for (int i = 0; i < physicMemory.length; i++) {
            if (physicMemory[i] == null) {
                currentSize++;
                if (currentSize == p.getSizeInMemory()) {
                    int start = i - currentSize + 1;
                    allocate(p, start, i);
                    printMemoryStatus();
                    return;
                }
            } else {
                currentSize = 0;
            }
        }

        System.out.println("[MEM] ERRO: Espaço insuficiente para alocar " + p);
        printMemoryStatus();
    }

    private void writeUsingBestFit(Process p) {
        System.out.println("[MEM] Estratégia: Best Fit — alocando " + p);
        int bestFitIndex = -1;
        int smallestSize = Integer.MAX_VALUE;

        for (int i = 0; i < physicMemory.length; ) {
            if (physicMemory[i] == null) {
                int start = i;
                while (i < physicMemory.length && physicMemory[i] == null) i++;
                int blockSize = i - start;
                if (p.getSizeInMemory() <= blockSize && blockSize < smallestSize) {
                    smallestSize = blockSize;
                    bestFitIndex = start;
                }
            } else {
                i++;
            }
        }

        if (bestFitIndex != -1) {
            allocate(p, bestFitIndex, bestFitIndex + p.getSizeInMemory() - 1);
        } else {
            System.out.println("[MEM] ERRO: Espaço insuficiente para alocar " + p);
        }
        printMemoryStatus();
    }

    private void writeUsingWorstFit(Process p) {
        System.out.println("[MEM] Estratégia: Worst Fit — alocando " + p);
        int worstFitIndex = -1;
        int largestSize = Integer.MIN_VALUE;

        for (int i = 0; i < physicMemory.length; ) {
            if (physicMemory[i] == null) {
                int start = i;
                while (i < physicMemory.length && physicMemory[i] == null) i++;
                int blockSize = i - start;
                if (p.getSizeInMemory() <= blockSize && blockSize > largestSize) {
                    largestSize = blockSize;
                    worstFitIndex = start;
                }
            } else {
                i++;
            }
        }

        if (worstFitIndex != -1) {
            allocate(p, worstFitIndex, worstFitIndex + p.getSizeInMemory() - 1);
        } else {
            System.out.println("[MEM] ERRO: Espaço insuficiente para alocar " + p);
        }
        printMemoryStatus();
    }

    private void writeUsingPaging(Process p) {
        System.out.println("[MEM] Estratégia: Paging — alocando " + p);
        int numPages = (int) Math.ceil((double) p.getSizeInMemory() / pageSize);
        String data = p.getData();
        List<FrameMemory> frames = new ArrayList<>();

        for (int i = 0; i < numPages; i++) {
            int frameIndex = findFreeFrame();
            if (frameIndex == -1) {
                System.out.println("[MEM] ERRO: Memória cheia ao alocar página " + i + " do processo " + p);
                // Desfaz alocação parcial
                for (FrameMemory allocated : frames) {
                    int start = allocated.getFrameNumber() * pageSize;
                    for (int j = start; j < start + pageSize && j < physicMemory.length; j++) {
                        physicMemory[j] = null;
                    }
                }
                return;
            }

            FrameMemory frame = new FrameMemory(frameIndex, p.getId());
            frames.add(frame);

            int dataStart = i * pageSize;
            int dataEnd = Math.min(dataStart + pageSize, data.length());
            String pageData = data.substring(dataStart, dataEnd);

            int memStart = frameIndex * pageSize;
            for (int j = 0; j < pageData.length() && (memStart + j) < physicMemory.length; j++) {
                physicMemory[memStart + j] = String.valueOf(pageData.charAt(j));
            }
        }

        logicalMemory.put(p.getId(), frames);
        System.out.println("[MEM] " + p + " alocado em " + frames.size() + " frame(s).");
        printMemoryStatus();
    }

    // -------------------------------------------------------------------------
    // Métodos auxiliares
    // -------------------------------------------------------------------------

    /** Preenche o intervalo [start, end] da memória física com o ID do processo */
    private void allocate(Process p, int start, int end) {
        for (int i = start; i <= end; i++) {
            physicMemory[i] = p.getId();
        }
        System.out.println("[MEM] " + p + " alocado nas posições [" + start + " - " + end + "].");
    }

    /** Encontra o índice do primeiro frame completamente livre (para paginação) */
    private int findFreeFrame() {
        for (int i = 0; i + pageSize <= physicMemory.length; i += pageSize) {
            boolean frameFree = true;
            for (int j = i; j < i + pageSize; j++) {
                if (physicMemory[j] != null) {
                    frameFree = false;
                    break;
                }
            }
            if (frameFree) return i / pageSize;
        }
        return -1;
    }

    /**
     * Exibe o estado atual da memória de forma compacta
     * Mostra blocos contíguos do mesmo processo agrupados
     */
    private void printMemoryStatus() {
        System.out.println("\n--- Estado da Memória Física (" + MEMORY_SIZE + " posições) ---");
        int i = 0;
        while (i < physicMemory.length) {
            String current = physicMemory[i];
            int start = i;
            while (i < physicMemory.length && java.util.Objects.equals(physicMemory[i], current)) i++;
            int size = i - start;
            String label = (current == null) ? "[LIVRE]" : "[" + current.substring(0, 8) + "...]";
            System.out.printf("  Posições %3d-%3d (%3d slots): %s%n", start, i - 1, size, label);
        }
        System.out.println("----------------------------------------------\n");
    }
}
