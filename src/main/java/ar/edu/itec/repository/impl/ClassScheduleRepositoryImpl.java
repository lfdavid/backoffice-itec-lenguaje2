package ar.edu.itec.repository.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ar.edu.itec.model.entity.ClassSchedule;
import ar.edu.itec.model.entity.TimeSlot;
import ar.edu.itec.model.enums.DayOfWeek;
import ar.edu.itec.repository.ClassScheduleRepository;

public class ClassScheduleRepositoryImpl implements ClassScheduleRepository {

    private final Map<String, ClassSchedule> schedules = new HashMap<String, ClassSchedule>();

    public ClassScheduleRepositoryImpl() {
        seedSchedules();
    }

    /**
     * Clases/horarios definidos por comisión (seed para US-ASIS-01).
     */
    private void seedSchedules() {
        if (!schedules.isEmpty()) {
            return;
        }
        save(new ClassSchedule("IP-1A-LUN1", "IP-1A", DayOfWeek.MONDAY, new TimeSlot(1, "18:00", "20:00")));
        save(new ClassSchedule("LENG1-1A-MAR1", "LENG1-1A", DayOfWeek.TUESDAY, new TimeSlot(1, "18:00", "20:00")));
        save(new ClassSchedule("SO-1A-MIE1", "SO-1A", DayOfWeek.WEDNESDAY, new TimeSlot(1, "18:00", "20:00")));
        save(new ClassSchedule("LENG2-1A-JUE1", "LENG2-1A", DayOfWeek.THURSDAY, new TimeSlot(1, "18:00", "20:00")));
        save(new ClassSchedule("POO-1A-VIE1", "POO-1A", DayOfWeek.FRIDAY, new TimeSlot(1, "18:00", "20:00")));
        save(new ClassSchedule("ANSI-1A-LUN2", "ANSI-1A", DayOfWeek.MONDAY, new TimeSlot(2, "20:00", "22:00")));
    }

    @Override
    public ClassSchedule findByCode(String code) {
        String key = normalize(code);
        if (key == null) {
            return null;
        }
        return schedules.get(key);
    }

    @Override
    public List<ClassSchedule> findAll() {
        List<ClassSchedule> result = new ArrayList<ClassSchedule>(schedules.values());
        result.sort((a, b) -> {
            String ca = a.getCode() == null ? "" : a.getCode().trim().toLowerCase();
            String cb = b.getCode() == null ? "" : b.getCode().trim().toLowerCase();
            return ca.compareTo(cb);
        });
        return result;
    }

    @Override
    public List<ClassSchedule> findBySubjectSectionCode(String subjectSectionCode) {
        String sectionKey = normalize(subjectSectionCode);
        List<ClassSchedule> result = new ArrayList<ClassSchedule>();
        if (sectionKey == null) {
            return result;
        }
        for (ClassSchedule schedule : findAll()) {
            if (sectionKey.equals(normalize(schedule.getSubjectSectionCode()))) {
                result.add(schedule);
            }
        }
        return result;
    }

    private void save(ClassSchedule schedule) {
        if (schedule == null || normalize(schedule.getCode()) == null) {
            return;
        }
        schedules.put(normalize(schedule.getCode()), schedule);
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim().toLowerCase();
        if (normalized.isEmpty()) {
            return null;
        }
        return normalized;
    }
}
