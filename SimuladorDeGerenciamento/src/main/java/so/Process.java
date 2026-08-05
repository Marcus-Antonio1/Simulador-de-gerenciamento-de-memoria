package so;

import java.util.UUID;

import so.memory.AddressMemory;

/**
 * Representa um processo gerenciado pelo Sistema Operacional.
 */
public class Process {

    private String id;
    private int sizeInMemory;
    private AddressMemory address;

    public Process(int sizeInMemory) {
        this.id = UUID.randomUUID().toString();
        this.sizeInMemory = sizeInMemory;
    }

    /**
     * Retorna o conteúdo de dados do processo
     * O dado é representado por uma sequência de caracteres com o tamanho do processo,
     * utilizada pela estratégia de Paginação para preencher os frames de memória.
     */
    public String getData() {
        return "X".repeat(sizeInMemory);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getSizeInMemory() {
        return sizeInMemory;
    }

    public void setSizeInMemory(int sizeInMemory) {
        this.sizeInMemory = sizeInMemory;
    }

    public AddressMemory getAddress() {
        return address;
    }

    public void setAddress(AddressMemory address) {
        this.address = address;
    }

    @Override
    public String toString() {
        String shortId = id.length() > 8 ? id.substring(0, 8) + "..." : id;
        return "Process{id='" + shortId + "', size=" + sizeInMemory + "}";
    }
}
