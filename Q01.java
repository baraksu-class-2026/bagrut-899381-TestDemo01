public class Q01 {

  public static Node<Patient> filterByPriorityRange(Node<Patient> lst, int minPriority, int maxPriority) {
    Node<Patient> head = null;
    Node<Patient> tail = null;
    Node<Patient> pos = lst;

    while (pos != null) {
      Patient patient = pos.getValue();
      if (patient.getPriority() >= minPriority && patient.getPriority() <= maxPriority) {
        Node<Patient> newNode = new Node<>(patient);
        if (head == null) {
          head = newNode;
          tail = newNode;
        } else {
          tail.setNext(newNode);
          tail = newNode;
        }
      }
      pos = pos.getNext();
    }

    return head;
  }

  public static Node<Patient> updatePriorityInList(Node<Patient> lst, int id, int newPriority) {
    if (lst == null) {
      return null;
    }

    Node<Patient> target = null;
    if (lst.getValue().getId() == id) {
      target = lst;
      lst = lst.getNext();
    } else {
      Node<Patient> prev = lst;
      while (prev.hasNext() && prev.getNext().getValue().getId() != id) {
        prev = prev.getNext();
      }
      if (prev.hasNext()) {
        target = prev.getNext();
        prev.setNext(target.getNext());
      }
    }

    if (target == null) {
      return lst;
    }

    target.getValue().setPriority(newPriority);
    target.setNext(null);
    if (lst == null || newPriority >= lst.getValue().getPriority()) {
      target.setNext(lst);
      return target;
    }

    Node<Patient> pos = lst;
    while (pos.hasNext() && pos.getNext().getValue().getPriority() > newPriority) {
      pos = pos.getNext();
    }
    target.setNext(pos.getNext());
    pos.setNext(target);
    return lst;
  }
}
