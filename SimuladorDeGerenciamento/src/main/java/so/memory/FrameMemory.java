package so.memory;

/**
 * Representa um frame de memória física utilizado pela estratégia de Paginação
 * Cada frame mapeia um número de frame para o ID do processo que o ocupa
 */
public class FrameMemory {

    private int frameNumber;
    private String processId;

    public FrameMemory(int frameNumber, String processId) {
        this.frameNumber = frameNumber;
        this.processId = processId;
    }

    public int getFrameNumber() {
        return frameNumber;
    }

    public void setFrameNumber(int frameNumber) {
        this.frameNumber = frameNumber;
    }

    public String getProcessId() {
        return processId;
    }

    public void setProcessId(String processId) {
        this.processId = processId;
    }

    @Override
    public String toString() {
        String shortId = processId.length() > 8 ? processId.substring(0, 8) + "..." : processId;
        return "Frame{number=" + frameNumber + ", processId='" + shortId + "'}";
    }
}
