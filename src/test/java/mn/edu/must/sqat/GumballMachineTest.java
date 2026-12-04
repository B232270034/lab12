package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static mn.edu.must.sqat.GumballMachine.State.*;
import static org.junit.jupiter.api.Assertions.*;

class GumballMachineTest {
    @Test
    void startsIdleWithStock() {
        var machine = new GumballMachine(3);
        assertEquals(IDLE, machine.getState());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void startsSoldOutWithoutStock() {
        var machine = new GumballMachine(0);
        assertEquals(SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void idleAcceptsCoin() {
        var machine = new GumballMachine(3);
        assertTrue(machine.insertCoin());
        assertEquals(READY, machine.getState());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void idleIgnoresEject() {
        var machine = new GumballMachine(3);
        assertFalse(machine.ejectCoin());
        assertEquals(IDLE, machine.getState());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void idleIgnoresCrank() {
        var machine = new GumballMachine(3);
        assertFalse(machine.turnCrank());
        assertEquals(IDLE, machine.getState());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void idleRefills() {
        var machine = new GumballMachine(3);
        assertTrue(machine.refill(2));
        assertEquals(IDLE, machine.getState());
        assertEquals(5, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void readyRejectsExtraCoin() {
        var machine = new GumballMachine(3);
        assertTrue(machine.insertCoin());
        assertFalse(machine.insertCoin());
        assertEquals(READY, machine.getState());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void readyEjectsCoin() {
        var machine = new GumballMachine(3);
        assertTrue(machine.insertCoin());
        assertTrue(machine.ejectCoin());
        assertEquals(IDLE, machine.getState());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void readyDispensesWithStockRemaining() {
        var machine = new GumballMachine(3);
        assertTrue(machine.insertCoin());
        assertTrue(machine.turnCrank());
        assertEquals(IDLE, machine.getState());
        assertEquals(2, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
    }

    @Test
    void readyDispensesLastGumball() {
        var machine = new GumballMachine(1);
        assertTrue(machine.insertCoin());
        assertTrue(machine.turnCrank());
        assertEquals(SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
    }

    @Test
    void readyRefills() {
        var machine = new GumballMachine(3);
        assertTrue(machine.insertCoin());
        assertTrue(machine.refill(2));
        assertEquals(READY, machine.getState());
        assertEquals(5, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void soldOutRejectsCoin() {
        var machine = new GumballMachine(0);
        assertFalse(machine.insertCoin());
        assertEquals(SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void soldOutIgnoresEject() {
        var machine = new GumballMachine(0);
        assertFalse(machine.ejectCoin());
        assertEquals(SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void soldOutIgnoresCrank() {
        var machine = new GumballMachine(0);
        assertFalse(machine.turnCrank());
        assertEquals(SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void soldOutRefillsAndReturnsToIdle() {
        var machine = new GumballMachine(0);
        assertTrue(machine.refill(2));
        assertEquals(IDLE, machine.getState());
        assertEquals(2, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void dispensingLastGumballConsumesCoin() {
        var machine = new GumballMachine(1);
        assertTrue(machine.insertCoin());
        assertTrue(machine.turnCrank());

        assertEquals(SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin(), "SOLD_OUT must not retain the consumed coin");
    }
}
