public class Q03 {

  /**
   * Runs in O(n) time because each patient is removed, transferred, and restored once.
   */
  public static void printGroupsOfThree(Queue<Patient> q) {
    Queue<Patient> temp = new Queue<>();
    int groupNum = 1;
    int countInGroup = 0;

    while (!q.isEmpty()) {
      Patient patient = q.remove();
      temp.insert(patient);
      if (countInGroup == 0) {
        System.out.println("קבוצה " + groupNum + ":");
      }
      String line =
          patient.getId()
              + " - "
              + patient.getName()
              + " (priority: "
              + patient.getPriority()
              + ")";
      System.out.println(line);
      countInGroup++;
      if (countInGroup == 3) {
        groupNum++;
        countInGroup = 0;
      }
    }

    while (!temp.isEmpty()) {
      q.insert(temp.remove());
    }
  }
}
