package mn.edu.must.sqat;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;

import static mn.edu.must.sqat.GumballMachine.State.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerTest {
    private record Event(String name, Consumer<GumballMachine> apply) {}

    private static final List<Event> EVENTS = List.of(
        new Event("insertCoin", GumballMachine::insertCoin),
        new Event("ejectCoin", GumballMachine::ejectCoin),
        new Event("turnCrank", GumballMachine::turnCrank),
        new Event("refill(2)", machine -> machine.refill(2))
    );

    @Test
    void invariantsHoldForEverySequenceThroughDepthFive() {
        int checked = 0;
        int violations = 0;
        String shortest = null;
        for (int depth = 0; depth <= 5; depth++) {
            int combinations = (int) Math.pow(EVENTS.size(), depth);
            for (int initial : new int[]{0, 1, 3}) {
                for (int index = 0; index < combinations; index++) {
                    var machine = new GumballMachine(initial);
                    var sequence = new ArrayList<String>();
                    int encoded = index;
                    for (int step = 0; step < depth; step++) {
                        Event event = EVENTS.get(encoded % EVENTS.size());
                        event.apply().accept(machine);
                        sequence.add(event.name());
                        encoded /= EVENTS.size();
                    }
                    checked++;
                    List<String> broken = brokenInvariants(machine);
                    if (!broken.isEmpty()) {
                        violations++;
                        if (shortest == null) {
                            shortest = "initial=" + initial + ", sequence=" + sequence
                                + ", invariants=" + broken;
                        }
                    }
                }
            }
        }
        System.out.printf("Depth: 0–5 | Checked: %d | Violating sequences: %d%n", checked, violations);
        System.out.println("Shortest counterexample: " + (shortest == null ? "none" : shortest));
        assertEquals(4095, checked);
        assertEquals(0, violations, shortest);
    }

    private static List<String> brokenInvariants(GumballMachine machine) {
        var broken = new ArrayList<String>();
        if (machine.getGumballs() < 0) broken.add("I1");
        if ((machine.getState() == SOLD_OUT) != (machine.getGumballs() == 0)) broken.add("I2");
        if (machine.hasCoin() != (machine.getState() == READY)) broken.add("I3");
        return broken;
    }
}
