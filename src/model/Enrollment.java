package model;

public class Enrollment {
    private Student student;
    private Course course;
    private int progress;

    public Enrollment(Student student, Course course) {
        this.student = student;
        this.course = course;
        this.progress = 0;
    }

    public void updateProgress(int progress) {
        if (progress < 0 || progress > 100)
            throw new IllegalArgumentException("Progresso inválido!");
        this.progress = progress;
    }

    public int getProgress() {
        return progress;
    }

    public Course getCourse() {
        return course;
    }

    public Student getStudent() {
        return student;
    }
}
