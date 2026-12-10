package ar.edu.itec.model.entity;

public class TimeSlot {
    private int number;
    private String initHour;
    private String endHour;

    public TimeSlot(int number, String initHour, String endHour) {
        this.number = number;
        this.initHour = initHour;
        this.endHour = endHour;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public String getInitHour() {
        return initHour;
    }

    public void setInitHour(String initHour) {
        this.initHour = initHour;
    }

    public String getEndHour() {
        return endHour;
    }

    public void setEndHour(String endHour) {
        this.endHour = endHour;
    }
}
