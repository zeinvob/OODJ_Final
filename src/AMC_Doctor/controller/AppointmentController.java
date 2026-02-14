package AMC_Doctor.controller;

import AMC_model.Appointment;
import AMC_Doctor.dataIO.AppointmentRepository;
import AMC_Main.*;
import java.util.List;
import java.util.ArrayList;
import java.util.function.Predicate;
import java.time.LocalDate;


public class AppointmentController {
    private final AppointmentRepository repo;

    public AppointmentController(AppointmentRepository repo) {
        this.repo = repo;
    }

    public List<Appointment> getByDoctorId(String doctorId) {
        return repo.getByDoctorId(doctorId);
    }

    public boolean updateStatus(String apptId, String newStatus) {
        return repo.updateStatus(apptId, newStatus);
    }

    /** Basic filter by doctor + allowed statuses */
    public List<Appointment> getByDoctorAndStatuses(String doctorId, List<String> statuses) {
        List<Appointment> all = repo.getByDoctorId(doctorId);
        if (statuses == null || statuses.isEmpty()) return all;

        List<Appointment> out = new ArrayList<>();
        for (Appointment a : all) {
            for (String s : statuses) {
                if (s.equalsIgnoreCase(a.getStatus())) {
                    out.add(a);
                    break;
                }
            }
        }
        return out;
    }

    /** Filter by doctor + statuses + date range (inclusive) */
    public List<Appointment> getByDoctorStatusesAndDateRange(
            String doctorId,
            List<String> statuses,
            LocalDate startDateInclusive,
            LocalDate endDateInclusive
    ) {
        Predicate<Appointment> byStatus = a -> {
            if (statuses == null || statuses.isEmpty()) return true;
            for (String s : statuses) if (s.equalsIgnoreCase(a.getStatus())) return true;
            return false;
        };
        Predicate<Appointment> byDate = a -> {
            if (a.getDate() == null) return false;
            LocalDate d = a.getDate();
            boolean afterStart = (startDateInclusive == null) || !d.isBefore(startDateInclusive);
            boolean beforeEnd  = (endDateInclusive == null)   || !d.isAfter(endDateInclusive);
            return afterStart && beforeEnd;
        };

        List<Appointment> out = new ArrayList<>();
        for (Appointment a : repo.getByDoctorId(doctorId)) {
            if (byStatus.test(a) && byDate.test(a)) out.add(a);
        }
        return out;
    }

    /** Helper: today range */
    public List<Appointment> getToday(String doctorId, List<String> statuses) {
        LocalDate today = LocalDate.now();
        return getByDoctorStatusesAndDateRange(doctorId, statuses, today, today);
    }

    /** Helper: next 7 days (including today) */
    public List<Appointment> getNextSevenDays(String doctorId, List<String> statuses) {
        LocalDate today = LocalDate.now();
        LocalDate end   = today.plusDays(7);
        return getByDoctorStatusesAndDateRange(doctorId, statuses, today, end);
    }
}
