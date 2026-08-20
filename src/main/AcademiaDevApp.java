package main;

import database.InitialData;
import model.*;
import java.util.*;
import java.util.stream.Collectors;

public class AcademiaDevApp {
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== AcademiaDev ===");
        System.out.print("Login com email: ");
        String email = sc.nextLine();

        User user = InitialData.users.get(email);
        if (user == null) {
            System.out.println("Usuário não encontrado!");
            return;
        }

        if (user instanceof Admin) adminMenu((Admin) user);
        else if (user instanceof Student) studentMenu((Student) user);
    }

    // ---------------- ADMIN MENU ----------------
    private static void adminMenu(Admin admin) {
        while (true) {
            System.out.println("\n--- Menu Admin ---");
            System.out.println("1) Ativar/Inativar Curso");
            System.out.println("2) Alterar Plano de Aluno");
            System.out.println("3) Atender Ticket de Suporte");
            System.out.println("4) Relatórios");
            System.out.println("5) Exportar Dados CSV");
            System.out.println("0) Sair");
            int op = Integer.parseInt(sc.nextLine());

            switch (op) {
                case 1 -> manageCourseStatus();
                case 2 -> changeStudentPlan();
                case 3 -> processTicket();
                case 4 -> reports();
                case 5 -> exportCsv();
                case 0 -> { return; }
            }
        }
    }

    // ---------------- STUDENT MENU ----------------
    private static void studentMenu(Student student) {
        while (true) {
            System.out.println("\n--- Menu Student ---");
            System.out.println("1) Matricular-se em Curso");
            System.out.println("2) Consultar Matrículas");
            System.out.println("3) Atualizar Progresso");
            System.out.println("4) Cancelar Matrícula");
            System.out.println("5) Consultar Catálogo");
            System.out.println("6) Abrir Ticket de Suporte");
            System.out.println("0) Sair");
            int op = Integer.parseInt(sc.nextLine());

            try {
                switch (op) {
                    case 1 -> enrollCourse(student);
                    case 2 -> listEnrollments(student);
                    case 3 -> updateProgress(student);
                    case 4 -> cancelEnrollment(student);
                    case 5 -> listCourses();
                    case 6 -> openTicket(student);
                    case 0 -> { return; }
                }
            } catch (EnrollmentException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }

    // ---------------- ADMIN FUNCTIONS ----------------
    private static void manageCourseStatus() {
        System.out.println("Cursos:");
        InitialData.courses.values().forEach(System.out::println);
        System.out.print("Digite título do curso: ");
        String title = sc.nextLine();
        Course c = InitialData.courses.get(title);
        if (c != null) {
            c.setStatus(c.getStatus() == CourseStatus.ACTIVE ? CourseStatus.INACTIVE : CourseStatus.ACTIVE);
            System.out.println("Status alterado!");
        }
    }

    private static void changeStudentPlan() {
        System.out.print("Email do aluno: ");
        String email = sc.nextLine();
        User u = InitialData.users.get(email);
        if (u instanceof Student s) {
            System.out.print("Novo plano (basic/premium): ");
            String plan = sc.nextLine();
            s.setSubscriptionPlan(plan.equalsIgnoreCase("basic") ? SubscriptionPlan.BasicPlan : SubscriptionPlan.PremiumPlan);
            System.out.println("Plano alterado!");
        }
    }

    private static void processTicket() {
        SupportTicket t = InitialData.tickets.poll();
        if (t == null) System.out.println("Nenhum ticket na fila.");
        else System.out.println("Atendido: " + t);
    }

    private static void reports() {

    }

    //falta os planos e admin
}
