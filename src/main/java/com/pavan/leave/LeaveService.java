package com.pavan.leave;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LeaveService {
    private static final Logger log = LoggerFactory.getLogger(LeaveService.class);
    private final LeaveRepository repository;

    public LeaveService(LeaveRepository repository) {
        this.repository = repository;
    }

    // Note: two simultaneous requests could both pass this check (no row lock yet).
    public LeaveRequest create(LeaveController.CreateLeave body) {
        if (body.endDate().isBefore(body.startDate())) {
            throw new IllegalArgumentException("endDate must not be before startDate");
        }
        if (repository.overlaps(body.employeeId(), body.startDate(), body.endDate())) {
            throw new ConflictException("Dates overlap an existing leave request");
        }
        LeaveRequest saved = repository.save(new LeaveRequest(
                body.employeeId(), body.startDate(), body.endDate(), body.reason()));
        log.info("Created leave request {} for employee {}", saved.getId(), saved.getEmployeeId());
        return saved;
    }

    @Transactional(readOnly = true)
    public LeaveRequest get(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Leave request not found"));
    }

    @Transactional(readOnly = true)
    public List<LeaveRequest> forEmployee(Long employeeId) {
        return repository.findByEmployeeId(employeeId);
    }

    public LeaveRequest decide(Long id, LeaveRequest.Status decision) {
        LeaveRequest request = get(id);
        request.decide(decision);
        log.info("Leave request {} is now {}", id, decision);
        return request;
    }
}
