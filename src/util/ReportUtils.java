package util;

import model.Student;
import model.User;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class ReportUtils {

    public static void printStudentsSummary(Collection<User> users) {
        System.out.println("\n--- Lista de Alunos Cadastrados ---");
        
        List<Student> alunos = users.stream()
                .filter(u -> u instanceof Student)
                .map(u -> (Student) u)
                .collect(Collectors.toList());

        if (alunos.isEmpty()) {
            System.out.println("Nenhum aluno cadastrado.");
            return;
        }

        alunos.forEach(s -> 
            System.out.printf(" - Nome: %s | Email: %s | Plano: %s | Matrículas ativas: %d\n",
                    s.getName(), 
                    s.getEmail(), 
                    s.getSubscriptionPlan(), 
                    s.getEnrollments().size())
        );
    }
}