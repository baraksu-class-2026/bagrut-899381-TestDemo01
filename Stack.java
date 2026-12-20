public class Stack<T> {
   private Node<T> data = null;

   public Stack() {
   }

   public boolean isEmpty() {
      return this.data == null;
   }

   public void push(T x) {
      this.data = new Node<>(x, this.data);
   }

   public T pop() {
      Node<T> tmp = this.data;
      this.data = tmp.getNext();
      tmp.setNext(null);
      return tmp.getValue();
   }

   public T top() {
      return this.data.getValue();
   }

   public String toString() {
      Node<T> pos = this.data;

      String str;
      for (str = "["; pos != null; pos = pos.getNext()) {
         str = str + pos.getValue().toString();
         if (pos.getNext() != null) {
            str = str + ",";
         }
      }

      str = str + "]";
      return str;
   }
}
