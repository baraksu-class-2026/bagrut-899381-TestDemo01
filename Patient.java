public class Patient {
  private String name;
  private int id;
  private int priority;
  private int treatmentTime;

  public String getName() {
    return this.name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public int getId() {
    return this.id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public int getPriority() {
    return this.priority;
  }

  public void setPriority(int priority) {
    this.priority = priority;
  }

  public int getTreatmentTime() {
    return this.treatmentTime;
  }

  public void setTreatmentTime(int treatmentTime) {
    this.treatmentTime = treatmentTime;
  }
}
