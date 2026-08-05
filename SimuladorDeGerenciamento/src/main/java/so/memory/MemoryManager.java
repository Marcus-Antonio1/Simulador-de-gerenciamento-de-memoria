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
 * - NEXT_FIT: Continua a busca a partir da última posição alocada
 */
public class MemoryManager {

    private static final int MEMORY_SIZE = 128;

    private final String[] physicMemory;
    private final Map<String, List<FrameMemory>> logicalMemory;
    private final int pageSize;
    private final Strategy strategy;
    private int lastAllocatedIndex = 0; // ponteiro circular para Next Fit

    public void printPublicStatus() {
        printMemoryStatus();
    }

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
        if (p.getSizeInMemory() <= 0) {
            System.out.println("[MEM] ERRO: Processo com tamanho inválido — " + p);
            return;
        }
        switch (strategy) {
            case FIRST_FIT -> writeUsingFirstFit(p);
            case NEXT_FIT  -> writeUsingNextFit(p);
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
        if (logicalMemory.containsKey(p.getId())) {
            // Paginação: limpa cada frame individualmente pela tabela lógica
            List<FrameMemory> frames = logicalMemory.remove(p.getId());
            for (FrameMemory frame : frames) {
                int frameStart = frame.getFrameNumber() * pageSize;
                int frameEnd = Math.min(frameStart + pageSize, MEMORY_SIZE);
                for (int i = frameStart; i < frameEnd; i++) {
                    physicMemory[i] = null;
                }
            }
            System.out.println("[MEM] Processo " + p + " removido (paginação — "
                    + frames.size() + " frame(s) liberado(s)).");
        } else {
            // Contíguo (First/Next/Best/Worst Fit): varre e limpa pelo ID
            boolean found = false;
            for (int i = 0; i < physicMemory.length; i++) {
                if (p.getId().equals(physicMemory[i])) {
                    physicMemory[i] = null;
                    found = true;
                }
            }
            if (found) {
                System.out.println("[MEM] Processo " + p + " removido da memória contígua.");
            } else {
                System.out.println("[MEM] AVISO: Processo " + p + " não encontrado na memória.");
            }
        }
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

    private void writeUsingNextFit(Process p) {
        System.out.println("[MEM] Estratégia: Next Fit — alocando " + p);
        int size = p.getSizeInMemory();
        int count = 0;

        // Percorre a partir de onde parou da última alocação, de forma circular
        for (int tries = 0; tries < physicMemory.length; tries++) {
            int i = (lastAllocatedIndex + tries) % physicMemory.length;

            if (physicMemory[i] == null) {
                count++;
                if (count == size) {
                    int start = (i - size + 1 + physicMemory.length) % physicMemory.length;
                    // Garante que o bloco é contíguo (não atravessa o fim do array)
                    if (start + size - 1 == i) {
                        allocate(p, start, i);
                        lastAllocatedIndex = (i + 1) % physicMemory.length;
                        printMemoryStatus();
                        return;
                    } else {
                        count = 0; // bloco atravessa o limite circular, reinicia
                    }
                }
            } else {
                count = 0;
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

        // Linha gráfica compacta: cada posição vira um caractere
        // '.' = livre  |  letra inicial do ID = ocupado
        System.out.print("  [");
        for (int i = 0; i < physicMemory.length; i++) {
            if (physicMemory[i] == null) {
                System.out.print(".");
            } else {
                // Usa o primeiro char do ID (hex) para identificar visualmente o processo
                System.out.print(physicMemory[i].charAt(0));
            }
            // Separador a cada 32 posições para facilitar leitura
            if ((i + 1) % 32 == 0 && i < physicMemory.length - 1) {
                System.out.print("]\n  [");
            }
        }
        System.out.println("]");

        // Tabela de blocos agrupados
        int i = 0;
        int livre = 0;
        int ocupado = 0;
        while (i < physicMemory.length) {
            String current = physicMemory[i];
            int start = i;
            while (i < physicMemory.length
                    && java.util.Objects.equals(physicMemory[i], current)) i++;
            int size = i - start;
            if (current == null) {
                livre += size;
                System.out.printf("  [%3d-%3d] %3d slots  LIVRE%n", start, i - 1, size);
            } else {
                ocupado += size;
                System.out.printf("  [%3d-%3d] %3d slots  Processo: %s%n",
                        start, i - 1, size,
                        current.length() > 8 ? current.substring(0, 8) + "..." : current);
            }
        }
        System.out.printf("  Livre: %d/%d  |  Ocupado: %d/%d%n",
                livre, MEMORY_SIZE, ocupado, MEMORY_SIZE);
        System.out.println("----------------------------------------------\n");
    }
}
