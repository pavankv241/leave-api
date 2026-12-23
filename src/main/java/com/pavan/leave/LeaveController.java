package com.pavan.leave;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {
    public record CreateLeave(@NotNull Long employeeId, @NotNull LocalDate startDate,
                              @NotNull LocalDate endDate, @NotBlank @Size(max = 255) String reason) {}

    private final LeaveService service;

    public LeaveController(LeaveService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveRequest create(@Valid @RequestBody CreateLeave body) {
        return service.create(body);
    }

    @GetMapping("/{id}")
    public LeaveRequest get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping
    public List<LeaveRequest> list(@RequestParam Long employeeId) {
        return service.forEmployee(employeeId);
    }

    @PatchMapping("/{id}/approve")
    public LeaveRequest approve(@PathVariable Long id) {
        return service.decide(id, LeaveRequest.Status.APPROVED);
    }

    @PatchMapping("/{id}/reject")
    public LeaveRequest reject(@PathVariable Long id) {
        return service.decide(id, LeaveRequest.Status.REJECTED);
    }
}
