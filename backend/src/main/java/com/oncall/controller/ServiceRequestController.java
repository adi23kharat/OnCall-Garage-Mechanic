package com.oncall.controller;

import com.oncall.dto.AcceptServiceRequestDto;
import com.oncall.dto.CreateServiceRequestDto;
import com.oncall.dto.ServiceRequestResponseDto;
import com.oncall.dto.UpdateRequestStatusDto;
import com.oncall.model.RequestStatus;
import com.oncall.service.ServiceRequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints for creating, tracking, accepting, and updating roadside service requests.
 */
@RestController
@RequestMapping("/api/requests")
public class ServiceRequestController {

    private final ServiceRequestService requestService;

    public ServiceRequestController(ServiceRequestService requestService) {
        this.requestService = requestService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceRequestResponseDto createRequest(@Valid @RequestBody CreateServiceRequestDto dto) {
        return requestService.createRequest(dto);
    }

    @GetMapping
    public List<ServiceRequestResponseDto> getRequests(
            @RequestParam(required = false) String customerPhone,
            @RequestParam(required = false) RequestStatus status) {
        return requestService.getRequests(customerPhone, status);
    }

    /**
     * Live tracking endpoint: returns customer location, garage location, and mechanic's live GPS location.
     */
    @GetMapping("/{id}")
    public ServiceRequestResponseDto getRequest(@PathVariable Long id) {
        return requestService.getRequest(id);
    }

    @PostMapping("/{id}/accept")
    public ServiceRequestResponseDto acceptRequest(
            @PathVariable Long id,
            @Valid @RequestBody AcceptServiceRequestDto dto) {
        return requestService.acceptRequest(id, dto);
    }

    @PatchMapping("/{id}/status")
    public ServiceRequestResponseDto updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRequestStatusDto dto) {
        return requestService.updateStatus(id, dto.status());
    }
}
