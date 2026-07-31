package so;

/**
 * Tipos de chamadas de sistema suportadas pelo simulador.
 */
public enum SystemCallType {
    /** Cria e retorna um novo processo. */
    CREATE_PROCESS,
    /** Lê os dados de um processo da memória. */
    READ_PROCESS,
    /** Aloca o processo na memória física. */
    WRITE_PROCESS,
    /** Remove o processo da memória física. */
    DELETE_PROCESS
}
