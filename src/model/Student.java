package model;

import java.util.*;

public class Student extends User {
    private SubscriptionPlan subscriptionPlan;
    private List<Enrollment> enrollments = new ArrayList<>();

    public Student(String name, String email, SubscriptionPlan plan) {
        super(name, email);
        this.subscriptionPlan = plan;
    }

    public SubscriptionPlan getSubscriptionPlan() {
        return subscriptionPlan;
    }

    public void setSubscriptionPlan(SubscriptionPlan newPlan) {
        this.subscriptionPlan = newPlan;
    }

    public List<Enrollment> getEnrollments() {
        return enrollments;
    }

    public void setEnrollments( List<Enrollment> newEnrollments ){
        this.enrollments = newEnrollments;
    }
}