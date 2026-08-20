package database;

import model.*;
import java.util.*;
import static model.SubscriptionPlan.*;

public class InitialData {
        public static Map<String, Course> courses = new HashMap<>();
        public static Map<String, User> users = new HashMap<>();
        public static Queue<SupportTicket> tickets = new LinkedList<>();

        static {
                courses.put(
                                "Java Basics",
                                new Course("Java Basics","Intro ao Java","Alice",20,DifficultyLevel.BEGINNER,CourseStatus.ACTIVE));
                courses.put(
                                "Spring Boot",
                                new Course(
                                                "Spring Boot",
                                                "Framework avançado",
                                                "Bob",
                                                40,
                                                DifficultyLevel.ADVANCED,
                                                CourseStatus.ACTIVE));
                courses.put(
                                "SQL Fundamentals",
                                new Course(
                                                "SQL Fundamentals",
                                                "Banco de dados",
                                                "Carol",
                                                15,
                                                DifficultyLevel.INTERMEDIATE,
                                                CourseStatus.INACTIVE));

                users.put(
                                "admin@dev.com",
                                new Admin("Admin Master", "admin@dev.com"));

                users.put(
                                "student1@dev.com",
                                new Student("João", "student1@dev.com", BasicPlan));
                users.put(
                                "student2@dev.com",
                                new Student("Maria", "student2@dev.com", PremiumPlan));
        }
}