package so.memory;

/**
 * Estratégias de alocação de memória suportadas pelo MemoryManager.
 */
public enum Strategy {
    /** Primeiro bloco livre suficientemente grande */
    FIRST_FIT,
    /** Menor bloco livre que caiba o processo (minimiza fragmentação interna) */
    BEST_FIT,
    /** Continua a busca a partir da última posição alocada (ponteiro circular) */
    NEXT_FIT,
    /** Maior bloco livre disponível */
    WORST_FIT,
    /** Divide o processo em páginas e aloca em frames não contíguos */
    PAGING
}
