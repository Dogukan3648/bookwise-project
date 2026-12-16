package com.bookwise.api.controller;

import com.bookwise.api.dto.AppointmentRequestDto;
import com.bookwise.api.dto.AppointmentResponseDto;
import com.bookwise.api.dto.AppointmentStatusRequestDto;
import com.bookwise.api.entity.Appointment;
import com.bookwise.api.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {
    private AppointmentService appointmentService;

    @Autowired
    public AppointmentController(AppointmentService appointmentService){
        this.appointmentService = appointmentService;
    }

    @PostMapping("/{tenantId}")
    public AppointmentResponseDto save(@PathVariable Long tenantId, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AppointmentRequestDto dto){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(appointmentService.save(tenantId,userId,dto.employeeId(),dto.serviceId(),dto.startAt()));
    }

    @GetMapping("/{tenantId}/{appointmentId}")
    public AppointmentResponseDto findById(@PathVariable Long tenantId,@PathVariable Long appointmentId,@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(appointmentService.findById(tenantId,userId,appointmentId));
    }

    @GetMapping("/my")
    public List<AppointmentResponseDto> findAllByCustomerId(@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        return appointmentService.findAllByCustomerId(userId).stream().map(this::toDto).toList();
    }

    @GetMapping("/{tenantId}")
    public List<AppointmentResponseDto> findAllByTenantId(@PathVariable Long tenantId,@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        return appointmentService.findAllByTenantId(tenantId,userId).stream().map(this::toDto).toList();
    }

    @GetMapping("/{tenantId}/employees/{employeeId}")
    public List<AppointmentResponseDto> findAllByEmployeeId(@PathVariable Long tenantId,
                                                            @PathVariable Long employeeId,
                                                            @AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        return appointmentService.findAllByEmployeeId(tenantId,userId,employeeId)
                .stream().map(this::toDto).toList();
    }

    @PutMapping("/{tenantId}/{appointmentId}/cancel")
    public AppointmentResponseDto cancel(@PathVariable Long tenantId,@PathVariable Long appointmentId,@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(appointmentService.cancel(tenantId,userId,appointmentId));
    }

    @PutMapping("/{tenantId}/{appointmentId}/status")
    public AppointmentResponseDto updateStatus(@PathVariable Long tenantId, @PathVariable Long appointmentId,
                                               @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AppointmentStatusRequestDto dto){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(appointmentService.updateStatus(tenantId,userId,appointmentId,dto.status()));
    }


    private AppointmentResponseDto toDto(Appointment appointment){
        return new AppointmentResponseDto(
          appointment.getId(),
          appointment.getTenant().getId(),
         appointment.getEmployee().getId(),
         appointment.getCustomer().getId(),
         appointment.getService().getId(),
         appointment.getStartAt(),
         appointment.getEndAt(),
         appointment.getStatus(),
         appointment.getServiceNameSnapshot(),
         appointment.getDurationMinutesSnapshot(),
         appointment.getPriceSnapshot(),
         appointment.getCancelledAt(),
         appointment.getCreatedAt()
        );
    }
}
