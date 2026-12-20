import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import org.junit.Test;

public class Q01bTester {

  /** Moves an updated patient to the correct position in descending priority order. */
  @Test
  public void updatePriorityInList_raisesMiddlePatient_reordersList() {
    Patient first = patient(1, 90);
    Patient second = patient(2, 70);
    Patient third = patient(3, 40);
    Node<Patient> head = list(first, second, third);

    Node<Patient> updated = Q01.updatePriorityInList(head, 2, 95);

    assertSame(second, updated.getValue());
    assertSame(first, updated.getNext().getValue());
    assertSame(third, updated.getNext().getNext().getValue());
    assertEquals(95, second.getPriority());
  }

  /** Moves an updated patient toward the end of the list. */
  @Test
  public void updatePriorityInList_lowersMiddlePatient_reordersList() {
    Patient first = patient(1, 90);
    Patient second = patient(2, 70);
    Patient third = patient(3, 40);
    Node<Patient> head = list(first, second, third);

    Node<Patient> updated = Q01.updatePriorityInList(head, 2, 10);

    assertSame(first, updated.getValue());
    assertSame(third, updated.getNext().getValue());
    assertSame(second, updated.getNext().getNext().getValue());
    assertEquals(10, second.getPriority());
  }

  /** Leaves the list and priorities unchanged when the ID is absent. */
  @Test
  public void updatePriorityInList_missingId_preservesList() {
    Patient first = patient(1, 90);
    Patient second = patient(2, 70);
    Node<Patient> head = list(first, second);

    Node<Patient> updated = Q01.updatePriorityInList(head, 3, 10);

    assertSame(head, updated);
    assertSame(second, updated.getNext().getValue());
    assertEquals(90, first.getPriority());
    assertEquals(70, second.getPriority());
  }

  private static Patient patient(int id, int priority) {
    Patient patient = new Patient();
    patient.setId(id);
    patient.setName("Patient " + id);
    patient.setPriority(priority);
    return patient;
  }

  private static Node<Patient> list(Patient... patients) {
    Node<Patient> head = null;
    Node<Patient> tail = null;
    for (Patient patient : patients) {
      Node<Patient> node = new Node<>(patient);
      if (head == null) {
        head = node;
        tail = node;
      } else {
        tail.setNext(node);
        tail = node;
      }
    }
    return head;
  }
}
