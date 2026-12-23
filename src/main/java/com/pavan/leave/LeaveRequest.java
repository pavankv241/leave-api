package com.pavan.leave;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class LeaveRequest {
    public enum Status { PENDING, APPROVED, REJECTED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long employeeId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;

    protected LeaveRequest() {}

    public LeaveRequest(Long employeeId, LocalDate startDate, LocalDate endDate, String reason) {
        this.employeeId = employeeId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
    }

    public void decide(Status decision) {
        if (status != Status.PENDING) {
            throw new ConflictException("Only pending requests can be approved or rejected");
        }
        status = decision;
    }

    public Long getId() { return id; }
    public Long getEmployeeId() { return employeeId; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getReason() { return reason; }
    public Status getStatus() { return status; }
}
