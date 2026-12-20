import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import org.junit.Test;

public class Q02bTester {

  /** Moves a patient to the top when the updated priority becomes highest. */
  @Test
  public void updateStackPriority_raisesPatient_reordersStack() {
    Patient first = patient(1, 90);
    Patient second = patient(2, 70);
    Patient third = patient(3, 40);
    Stack<Patient> stack = stack(first, second, third);

    Q02.updateStackPriority(stack, 2, 95);

    assertSame(second, stack.pop());
    assertSame(first, stack.pop());
    assertSame(third, stack.pop());
    assertEquals(95, second.getPriority());
  }

  /** Moves a patient down while keeping the stack sorted by priority. */
  @Test
  public void updateStackPriority_lowersPatient_reordersStack() {
    Patient first = patient(1, 90);
    Patient second = patient(2, 70);
    Patient third = patient(3, 40);
    Stack<Patient> stack = stack(first, second, third);

    Q02.updateStackPriority(stack, 2, 30);

    assertSame(first, stack.pop());
    assertSame(third, stack.pop());
    assertSame(second, stack.pop());
    assertEquals(30, second.getPriority());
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
