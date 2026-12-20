import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.Ignore;
import org.junit.runner.JUnitCore;
import org.junit.runner.Result;
import org.junit.runner.notification.Failure;

@Ignore("This class is a test runner, not a test")
public class QTester {

  public static void main(String[] args) throws Exception {
    Path classDirectory =
        Paths.get(QTester.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    List<Class<?>> testers = new ArrayList<>();
    try (Stream<Path> files = Files.list(classDirectory)) {
      for (Path file : files.sorted().collect(Collectors.toList())) {
        String name = file.getFileName().toString();
        if (name.endsWith("Tester.class") && !name.equals("QTester.class") && !name.contains("$")) {
          testers.add(Class.forName(name.substring(0, name.length() - ".class".length())));
        }
      }
    }
    if (testers.isEmpty()) {
      throw new IllegalStateException("No tester classes found in " + classDirectory);
    }

    Result result = JUnitCore.runClasses(testers.toArray(new Class<?>[0]));
    for (Failure f : result.getFailures()) {
      System.out.println(f);
    }
    int passedTests = (result.getRunCount() - result.getFailureCount());
    int totalTests = result.getRunCount();
    System.out.println("Comment :=>> Passed: " + passedTests + "/" + totalTests);
    int calculatedGrade = (int) Math.round(((double) passedTests / totalTests) * 100);

    System.out.println("Comment :=>> Total Score:" + calculatedGrade + "%");
    System.out.println("Grade :=>> " + calculatedGrade);
  }
}
