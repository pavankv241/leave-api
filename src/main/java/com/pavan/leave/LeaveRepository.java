package com.pavan.leave;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface LeaveRepository extends JpaRepository<LeaveRequest, Long> {
    List<LeaveRequest> findByEmployeeId(Long employeeId);

    @Query("""
        select count(l) > 0 from LeaveRequest l
        where l.employeeId = :employeeId and l.status <> com.pavan.leave.LeaveRequest.Status.REJECTED
          and l.startDate <= :end and l.endDate >= :start
        """)
    boolean overlaps(Long employeeId, LocalDate start, LocalDate end);
}
