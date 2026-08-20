package main;

import database.InitialData;
import model.*;
import util.GenericCsvExporter;

import java.util.*;
import java.util.stream.Collectors;

public class AcademiaDevApp {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== AcademiaDev ===");
        System.out.print("Login com email: ");
        String email = scanner.nextLine();

        User user = InitialData.users.get(email);
        if (user == null) {
            System.out.println("Usuário não encontrado!");
            return;
        }

        if (user instanceof Admin) {
            adminMenu((Admin) user);
        } else if (user instanceof Student) {
            studentMenu((Student) user);
        }
    }

    private static void adminMenu(Admin admin) {
        while (true) {
            System.out.println("\n--- Menu Admin ---");
            System.out.println("1) Ativar/Inativar Curso");
            System.out.println("2) Alterar Plano de Aluno");
            System.out.println("3) Atender Ticket de Suporte");
            System.out.println("4) Relatórios");
            System.out.println("5) Exportar Dados CSV");
            System.out.println("6) Listar Alunos");
            System.out.println("0) Sair");

            int opcao = Integer.parseInt(scanner.nextLine());
            switch (opcao) {
                case 1:
                    manageCourseStatus();
                case 2:
                    changeStudentPlan();
                case 3:
                    processTicket();
                case 4:
                    showReports();
                case 5:
                    exportCsv();
                case 6:
                    util.ReportUtils.printStudentsSummary(InitialData.users.values());
                case 0: {
                    return;
                }
                default:
                    System.out.println("Opção inválida.");
            }
        }
    }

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

            try {
                int opcao = Integer.parseInt(scanner.nextLine());
                switch (opcao) {
                    case 1:
                        enrollCourse(student);
                    case 2:
                        listEnrollments(student);
                    case 3:
                        updateProgress(student);
                    case 4:
                        cancelEnrollment(student);
                    case 5:
                        listCourses();
                    case 6:
                        openTicket(student);
                    case 0: {
                        return;
                    }
                    default:
                        System.out.println("Opção inválida.");
                }
            } catch (EnrollmentException e) {
                System.out.println("Aviso: " + e.getMessage());
            }
        }
    }

    private static void manageCourseStatus() {
        System.out.println("\nCursos cadastrados:");
        InitialData.courses.values().forEach(System.out::println);

        System.out.print("Digite o título exato do curso: ");
        String title = scanner.nextLine();
        Course course = InitialData.courses.get(title);

        if (course != null) {
            CourseStatus novoStatus = course.getStatus() == CourseStatus.ACTIVE ? CourseStatus.INACTIVE
                    : CourseStatus.ACTIVE;
            course.setStatus(novoStatus);
            System.out.println("Status alterado com sucesso para: " + novoStatus);
        } else {
            System.out.println("Curso não encontrado.");
        }
    }

    private static void changeStudentPlan() {
        System.out.print("Email do aluno: ");
        String email = scanner.nextLine();

        if (InitialData.users.get(email) instanceof Student) {
            Student student = (Student) InitialData.users.get(email);
            System.out.print("Novo plano (basic/premium): ");
            String tipoPlano = scanner.nextLine();

            SubscriptionPlan plano = tipoPlano.equalsIgnoreCase("basic") ? SubscriptionPlan.BasicPlan
                    : SubscriptionPlan.PremiumPlan;
            student.setSubscriptionPlan(plano);
            System.out.println("Plano atualizado com sucesso!");
        } else {
            System.out.println("Estudante não encontrado.");
        }
    }

    private static void processTicket() {
        SupportTicket ticket = InitialData.tickets.poll();
        if (ticket == null) {
            System.out.println("Nenhum ticket pendente na fila.");
        } else {
            System.out.println("Atendendo ticket de [" + ticket.getUser().getName() + "]: " + ticket.getTitle() + " - "
                    + ticket.getMessage());
        }
    }

    private static void showReports() {
        System.out.println("\n=== Relatórios da Plataforma ===");

        System.out.println("\n[1] Cursos Iniciantes (BEGINNER):");
        InitialData.courses.values().stream()
                .filter(c -> c.getDifficultyLevel() == DifficultyLevel.BEGINNER)
                .sorted(Comparator.comparing(Course::getTitle))
                .forEach(c -> System.out.println(" - " + c));

        System.out.println("\n[2] Instrutores com Cursos Ativos:");
        InitialData.courses.values().stream()
                .filter(c -> c.getStatus() == CourseStatus.ACTIVE)
                .map(Course::getInstructorName)
                .distinct()
                .forEach(inst -> System.out.println(" - " + inst));

        System.out.println("\n[3] Alunos agrupados por Plano:");
        Map<SubscriptionPlan, List<User>> porPlano = InitialData.users.values().stream()
                .filter(u -> u instanceof Student)
                .collect(Collectors.groupingBy(u -> ((Student) u).getSubscriptionPlan()));

        porPlano.forEach((plano, usuarios) -> {
            System.out.println(" Plano: " + plano);
            usuarios.forEach(u -> System.out.println("   -> " + u.getName()));
        });

        double mediaGeral = InitialData.users.values().stream()
                .filter(u -> u instanceof Student)
                .flatMap(u -> ((Student) u).getEnrollments().stream())
                .mapToInt(Enrollment::getProgress)
                .average()
                .orElse(0.0);
        System.out.printf("\n[4] Média Geral de Progresso: %.2f%%\n", mediaGeral);

        Optional<Student> destaque = InitialData.users.values().stream()
                .filter(u -> u instanceof Student)
                .map(u -> (Student) u)
                .max(Comparator.comparingInt(s -> s.getEnrollments().size()));

        String infoDestaque = destaque
                .map(s -> String.format("%s (%d matrículas)", s.getName(), s.getEnrollments().size()))
                .orElse("Nenhum aluno cadastrado");
        System.out.println("\n[5] Aluno com mais matrículas: " + infoDestaque);
    }

    private static void exportCsv() {
        System.out.print("Exportar dados de (1) Cursos ou (2) Alunos? ");
        String escolha = scanner.nextLine();

        if (escolha.equals("1")) {
            String[] colunas = { "title", "instructorName", "durationInHours" };
            System.out.println("\n" + GenericCsvExporter.exportToCsv(InitialData.courses.values(), colunas));
        } else {
            List<Student> alunos = InitialData.users.values().stream()
                    .filter(u -> u instanceof Student)
                    .map(u -> (Student) u)
                    .collect(Collectors.toList());
            String[] colunas = { "name", "email", "subscriptionPlan" };
            System.out.println("\n" + GenericCsvExporter.exportToCsv(alunos, colunas));
        }
    }

    private static void enrollCourse(Student student) throws EnrollmentException {
        listCourses();
        System.out.print("\nDigite o título do curso desejado: ");
        String title = scanner.nextLine();
        Course course = InitialData.courses.get(title);

        if (course == null || course.getStatus() != CourseStatus.ACTIVE) {
            throw new EnrollmentException("Este curso não existe ou está inativo.");
        }

        boolean jaMatriculado = student.getEnrollments().stream()
                .anyMatch(e -> e.getCourse().equals(course));
        if (jaMatriculado) {
            throw new EnrollmentException("Você já está matriculado neste curso.");
        }

        if (student.getSubscriptionPlan() == SubscriptionPlan.BasicPlan && student.getEnrollments().size() >= 3) {
            throw new EnrollmentException("Limite de 3 cursos atingido para o Plano Básico.");
        }

        student.getEnrollments().add(new Enrollment(student, course));
        System.out.println("Matrícula realizada com sucesso!");
    }

    private static void listEnrollments(Student student) {
        System.out.println("\n--- Suas Matrículas ---");
        if (student.getEnrollments().isEmpty()) {
            System.out.println("Você não possui matrículas ativas.");
            return;
        }
        student.getEnrollments().forEach(
                e -> System.out.printf(" - %s [Progresso: %d%%]\n", e.getCourse().getTitle(), e.getProgress()));
    }

    private static void updateProgress(Student student) {
        listEnrollments(student);
        if (student.getEnrollments().isEmpty())
            return;

        System.out.print("\nTítulo do curso para atualizar progresso: ");
        String title = scanner.nextLine();

        Enrollment enrollment = student.getEnrollments().stream()
                .filter(e -> e.getCourse().getTitle().equalsIgnoreCase(title))
                .findFirst()
                .orElse(null);

        if (enrollment == null) {
            System.out.println("Matrícula não encontrada.");
            return;
        }

        System.out.print("Informe a nova porcentagem (0 a 100): ");
        int novoProgresso = Integer.parseInt(scanner.nextLine());
        enrollment.updateProgress(novoProgresso);
        System.out.println("Progresso atualizado com sucesso!");
    }

    private static void cancelEnrollment(Student student) {
        listEnrollments(student);
        if (student.getEnrollments().isEmpty())
            return;

        System.out.print("\nTítulo do curso para cancelar a matrícula: ");
        String title = scanner.nextLine();

        boolean removido = student.getEnrollments().removeIf(e -> e.getCourse().getTitle().equalsIgnoreCase(title));
        if (removido) {
            System.out.println("Matrícula cancelada com sucesso.");
        } else {
            System.out.println("Nenhuma matrícula encontrada com esse título.");
        }
    }

    private static void listCourses() {
        System.out.println("\n--- Catálogo de Cursos Ativos ---");
        InitialData.courses.values().stream()
                .filter(c -> c.getStatus() == CourseStatus.ACTIVE)
                .forEach(c -> System.out.println(" - " + c));
    }

    private static void openTicket(Student student) {
        System.out.print("Assunto do ticket: ");
        String title = scanner.nextLine();
        System.out.print("Mensagem detalhada: ");
        String message = scanner.nextLine();

        InitialData.tickets.add(new SupportTicket(title, message, student));
        System.out.println("Ticket aberto! Nossa equipe responderá em breve.");
    }
}