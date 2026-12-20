import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;

public class Q01aTester {

  /** Includes both priority boundaries and preserves the original list. */
  @Test
  public void filterByPriorityRange_inclusiveBounds_returnsMatchingCopyInOrder() {
    Patient first = patient(1, 2);
    Patient second = patient(2, 5);
    Patient third = patient(3, 8);
    Patient fourth = patient(4, 9);
    Node<Patient> original = list(first, second, third, fourth);
    Node<Patient> originalSecond = original.getNext();

    Node<Patient> filtered = Q01.filterByPriorityRange(original, 5, 8);

    assertSame(second, filtered.getValue());
    assertSame(third, filtered.getNext().getValue());
    assertNull(filtered.getNext().getNext());
    assertNotSame(originalSecond, filtered);
    assertSame(first, original.getValue());
    assertSame(originalSecond, original.getNext());
    assertSame(third, original.getNext().getNext().getValue());
    assertSame(fourth, original.getNext().getNext().getNext().getValue());
  }

  /** Returns null when no patient is in range. */
  @Test
  public void filterByPriorityRange_noMatches_returnsNull() {
    Node<Patient> original = list(patient(1, 1), patient(2, 10));

    assertNull(Q01.filterByPriorityRange(original, 3, 7));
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
