package org.example;

import java.time.LocalDateTime;

public class Appointment {
    private String appointmentType;
    private LocalDateTime dateAndTime;
    private String notes;

    public Appointment(String appointmentType, LocalDateTime dateAndTime, String notes) {
        this.appointmentType = appointmentType;
        this.dateAndTime = dateAndTime;
        this.notes = notes;
    }

    public String getAppointmentType() {
        return appointmentType;
    }

    public void setAppointmentType(String appointmentType) {
        this.appointmentType = appointmentType;
    }

    public LocalDateTime getDateAndTime() {
        return dateAndTime;
    }

    public void setDateAndTime(LocalDateTime dateAndTime) {
        this.dateAndTime = dateAndTime;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public String toString() {
        return "Appointment{" +
                "appointmentType='" + appointmentType + '\'' +
                ", dateAndTime=" + dateAndTime +
                ", notes='" + notes + '\'' +
                '}';
    }
}
