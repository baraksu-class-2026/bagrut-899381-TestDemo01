import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class Q05GetNumsTester {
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

  /** An empty collection has no matching numbers. */
  @Test
  public void getNums_emptyCollection_returnsEmptyStack() {
    assertTrue(withNumbers().getNums(5).isEmpty());
  }

  /** A matching total returns every number in insertion order. */
  @Test
  public void getNums_totalMatches_returnsAllNumbers() {
    assertEquals("[2,3,4]", withNumbers(2, 3, 4).getNums(9).toString());
  }

  /** A matching prefix excludes numbers added after that prefix. */
  @Test
  public void getNums_prefixMatches_returnsPrefix() {
    assertEquals("[2,3]", withNumbers(2, 3, 4).getNums(5).toString());
  }

  /** A missing cumulative sum returns an empty stack. */
  @Test
  public void getNums_noMatchingSum_returnsEmptyStack() {
    assertTrue(withNumbers(2, 3, 4).getNums(6).isEmpty());
  }

  /** The most recent matching prefix is chosen when sums repeat. */
  @Test
  public void getNums_repeatedSum_returnsLongestMatchingPrefix() {
    assertEquals("[2,0]", withNumbers(2, 0, 3).getNums(2).toString());
  }
}
