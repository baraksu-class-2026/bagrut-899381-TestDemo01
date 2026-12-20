public class Q05 {
  Stack<Integer> numbers = new Stack<Integer>();
  Stack<Integer> sums = new Stack<Integer>();

  public Stack<Integer> getNums(int x) {

    while (!sums.isEmpty() && !sums.top().equals(x)) {
      sums.pop();
      numbers.pop();
    }
    Stack<Integer> result = new Stack<>();
    while (!numbers.isEmpty()) {
      result.push(numbers.pop());
    }
    return result;
  }

  public void eraseNume(int x) {
    Stack<Integer> tempNum = new Stack<>();
    Stack<Integer> tempSum = new Stack<>();

    while (!numbers.isEmpty() && numbers.top() != x) {
      tempNum.push(numbers.pop());
      tempSum.push(sums.pop());
    }
    numbers.pop();
    sums.pop();

    while (!tempNum.isEmpty()) {
      numbers.push(tempNum.pop());
      sums.push(tempSum.pop() - x);
    }
  }
}