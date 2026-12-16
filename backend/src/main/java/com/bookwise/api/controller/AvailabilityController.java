package com.bookwise.api.controller;

import com.bookwise.api.service.AvailabilityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/availability")
public class AvailabilityController {
    private AvailabilityService availabilityService;

    @Autowired
    public AvailabilityController(AvailabilityService availabilityService){
        this.availabilityService = availabilityService;
    }

    @GetMapping("/{slug}/{serviceId}/{employeeId}")
    public List<OffsetDateTime> findAvailableSlots(@PathVariable String slug, @PathVariable Long serviceId,
                                                   @PathVariable Long employeeId, @RequestParam LocalDate date){
        return availabilityService.findAvailableSlots(slug,serviceId,employeeId,date);
    }
}
