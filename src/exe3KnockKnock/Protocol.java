package exe3KnockKnock;

public interface Protocol {
    String processInput(String input);
    boolean isFinished();
    void close();
}
