package so.memory;

/**
 * Representa um intervalo de endereços na memória física
 */
public class AddressMemory {

    private int start;
    private int end;

    public AddressMemory(int start, int end) {
        this.start = start;
        this.end = end;
    }

    public int getStart() {
        return start;
    }

    public void setStart(int start) {
        this.start = start;
    }

    public int getEnd() {
        return end;
    }

    public void setEnd(int end) {
        this.end = end;
    }

    public int size() {
        return end - start + 1;
    }

    @Override
    public String toString() {
        return "AddressMemory{start=" + start + ", end=" + end + ", size=" + size() + "}";
    }
}
