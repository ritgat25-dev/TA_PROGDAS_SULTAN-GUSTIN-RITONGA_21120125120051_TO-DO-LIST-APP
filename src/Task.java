public class Task {
    private String judul;
    private String description;
    private String deadline;
    private boolean completed;


    public Task(String judul, String description, String deadline) {
        this.judul = judul;
        this.description = description;
        this.deadline = deadline;
        this.completed = false;
    }

    public String getJudul(){
        return judul;
    }

    public String getDescription() {
        return description;
    }

    public String getDeadline(){
        return deadline;
    }

    public boolean isCompleted() {
        return completed;
    }

    @Override
    public String toString() {
        return "Judul: " + judul + ", Deskripsi: " + description + ", Deadline: " + deadline;
    }
}