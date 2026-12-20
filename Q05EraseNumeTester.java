import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class Q05EraseNumeTester {
  private Q05 withNumbers(int... values) {
    Q05 q = new Q05();
    int sum = 0;
    for (int value : values) {
      sum += value;
      q.numbers.push(value);
      q.sums.push(sum);
    }
    return q;
  }

  /** Removing the top number leaves earlier cumulative sums unchanged. */
  @Test
  public void eraseNume_topNumber_removesTop() {
    Q05 q = withNumbers(2, 3, 4);
    q.eraseNume(4);
    assertEquals("[3,2]", q.numbers.toString());
    assertEquals("[5,2]", q.sums.toString());
  }

  /** Removing a middle number adjusts the sums above it. */
  @Test
  public void eraseNume_middleNumber_updatesLaterSums() {
    Q05 q = withNumbers(2, 3, 4, 5);
    q.eraseNume(3);
    assertEquals("[5,4,2]", q.numbers.toString());
    assertEquals("[11,6,2]", q.sums.toString());
  }

  /** Removing the bottom number adjusts every remaining sum. */
  @Test
  public void eraseNume_bottomNumber_updatesAllRemainingSums() {
    Q05 q = withNumbers(2, 3, 4);
    q.eraseNume(2);
    assertEquals("[4,3]", q.numbers.toString());
    assertEquals("[7,3]", q.sums.toString());
  }

  /** Removing a duplicate targets the most recently added occurrence. */
  @Test
  public void eraseNume_duplicateNumber_removesTopmostOccurrence() {
    Q05 q = withNumbers(2, 3, 2, 4);
    q.eraseNume(2);
    assertEquals("[4,3,2]", q.numbers.toString());
    assertEquals("[9,5,2]", q.sums.toString());
  }

  /** Removing the only number leaves both stacks empty. */
  @Test
  public void eraseNume_onlyNumber_emptiesBothStacks() {
    Q05 q = withNumbers(300);
    q.eraseNume(300);
    assertEquals("[]", q.numbers.toString());
    assertEquals("[]", q.sums.toString());
  }
}
