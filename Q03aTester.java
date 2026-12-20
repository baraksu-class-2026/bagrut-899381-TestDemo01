import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.Test;

public class Q03aTester {

  /** Prints complete and partial groups and restores the original queue order. */
  @Test
  public void printGroupsOfThree_fourPatients_printsTwoGroupsAndPreservesQueue() {
    Patient first = patient(1, "A", 9);
    Patient second = patient(2, "B", 8);
    Patient third = patient(3, "C", 7);
    Patient fourth = patient(4, "D", 6);
    Queue<Patient> queue = queue(first, second, third, fourth);
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    PrintStream originalOutput = System.out;

    try {
      System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
      Q03.printGroupsOfThree(queue);
    } finally {
      System.setOut(originalOutput);
    }

    String newline = System.lineSeparator();
    String expected =
        "קבוצה 1:" + newline
            + "1 - A (priority: 9)" + newline
            + "2 - B (priority: 8)" + newline
            + "3 - C (priority: 7)" + newline
            + "קבוצה 2:" + newline
            + "4 - D (priority: 6)" + newline;
    assertEquals(expected, output.toString(StandardCharsets.UTF_8));
    assertSame(first, queue.remove());
    assertSame(second, queue.remove());
    assertSame(third, queue.remove());
    assertSame(fourth, queue.remove());
  }

  /** Prints nothing for an empty queue. */
  @Test
  public void printGroupsOfThree_emptyQueue_printsNothing() {
    Queue<Patient> queue = new Queue<>();
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    PrintStream originalOutput = System.out;

    try {
      System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
      Q03.printGroupsOfThree(queue);
    } finally {
      System.setOut(originalOutput);
    }

    assertEquals("", output.toString(StandardCharsets.UTF_8));
    assertTrue(queue.isEmpty());
  }

  private static Patient patient(int id, String name, int priority) {
    Patient patient = new Patient();
    patient.setId(id);
    patient.setName(name);
    patient.setPriority(priority);
    return patient;
  }

  private static Queue<Patient> queue(Patient... patients) {
    Queue<Patient> queue = new Queue<>();
    for (Patient patient : patients) {
      queue.insert(patient);
    }
    return queue;
  }
}
