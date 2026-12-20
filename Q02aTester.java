import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class Q02aTester {

  /** Removes the matching patient while preserving the other stack entries. */
  @Test
  public void removeFromStack_middlePatient_returnsPatientAndRestoresOrder() {
    Patient first = patient(1, 90);
    Patient second = patient(2, 70);
    Patient third = patient(3, 40);
    Stack<Patient> stack = stack(first, second, third);

    Patient removed = Q02.removeFromStack(stack, 2);

    assertSame(second, removed);
    assertSame(first, stack.pop());
    assertSame(third, stack.pop());
    assertTrue(stack.isEmpty());
  }

  /** Returns null and preserves the stack when the ID is absent. */
  @Test
  public void removeFromStack_missingId_returnsNullAndPreservesStack() {
    Patient first = patient(1, 90);
    Patient second = patient(2, 70);
    Stack<Patient> stack = stack(first, second);

    assertNull(Q02.removeFromStack(stack, 3));
    assertSame(first, stack.pop());
    assertSame(second, stack.pop());
    assertTrue(stack.isEmpty());
  }

  private static Patient patient(int id, int priority) {
    Patient patient = new Patient();
    patient.setId(id);
    patient.setName("Patient " + id);
    patient.setPriority(priority);
    return patient;
  }

  private static Stack<Patient> stack(Patient... topToBottom) {
    Stack<Patient> stack = new Stack<>();
    for (int i = topToBottom.length - 1; i >= 0; i--) {
      stack.push(topToBottom[i]);
    }
    return stack;
  }
}
