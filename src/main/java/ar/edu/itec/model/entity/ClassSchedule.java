package ar.edu.itec.model.entity;

import ar.edu.itec.model.enums.DayOfWeek;

public class ClassSchedule {
    private String code;
    private String subjectSectionCode;
    private DayOfWeek dayOfWeek;
    private TimeSlot timeSlot;

    public ClassSchedule(String code, String subjectSectionCode, DayOfWeek dayOfWeek, TimeSlot timeSlot) {
        this.code = code;
        this.subjectSectionCode = subjectSectionCode;
        this.dayOfWeek = dayOfWeek;
        this.timeSlot = timeSlot;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getSubjectSectionCode() {
        return subjectSectionCode;
    }

    public void setSubjectSectionCode(String subjectSectionCode) {
        this.subjectSectionCode = subjectSectionCode;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(DayOfWeek dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(TimeSlot timeSlot) {
        this.timeSlot = timeSlot;
    }
}
