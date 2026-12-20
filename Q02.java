public class Q02 {

  public static Patient removeFromStack(Stack<Patient> st, int id) {
    Stack<Patient> temp = new Stack<>();
    Patient removed = null;

    while (!st.isEmpty()) {
      Patient patient = st.pop();
      if (removed == null && patient.getId() == id) {
        removed = patient;
      } else {
        temp.push(patient);
      }
    }

    while (!temp.isEmpty()) {
      st.push(temp.pop());
    }

    return removed;
  }

  public static void updateStackPriority(Stack<Patient> st, int id, int newPriority) {
    Patient target = removeFromStack(st, id);
    if (target == null) {
      return;
    }

    target.setPriority(newPriority);
    Stack<Patient> temp = new Stack<>();
    while (!st.isEmpty() && st.top().getPriority() > newPriority) {
      temp.push(st.pop());
    }
    st.push(target);
    while (!temp.isEmpty()) {
      st.push(temp.pop());
    }
  }
}
