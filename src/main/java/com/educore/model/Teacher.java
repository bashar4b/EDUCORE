package com.educore.model;

public class Teacher extends Person {
    private String teacherId;// ليش الرقم نص لانه رقم  ما نسوي له عمليات حسابيه وايضا ممكن يبدا بصفر او زائد
    private String subject;

    public Teacher(String firstName, String lastName, String email, String number, String teacherId, String subject) {
        super(firstName, lastName, email, number);
        setTeacherId(teacherId);
        setSubject(subject);
    }

    public String getTeacherId() {
        return teacherId;
    }

    public String getSubject() {
        return subject;
    }

    public void setTeacherId(String teacherId) {
        if (teacherId == null || teacherId.trim().isEmpty()) {
            throw new IllegalArgumentException("Teacher ID cannot be empty");
        }
        this.teacherId = teacherId;
    }

    public void setSubject(String subject) {
        if (subject == null || subject.trim().isEmpty()) {
            throw new IllegalArgumentException("Subject cannot be empty");
        }
        this.subject = subject;
    }
    @Override
    public String getRole() {
        return "TEACHER" ;

    }
}



