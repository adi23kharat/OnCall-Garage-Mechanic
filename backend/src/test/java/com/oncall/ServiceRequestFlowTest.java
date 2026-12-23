package com.oncall;

import com.oncall.dto.*;
import com.oncall.model.RequestStatus;
import com.oncall.model.Role;
import com.oncall.model.VehicleType;
import com.oncall.service.AuthService;
import com.oncall.service.GarageService;
import com.oncall.service.MechanicService;
import com.oncall.service.ServiceRequestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class ServiceRequestFlowTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private GarageService garageService;

    @Autowired
    private MechanicService mechanicService;

    @Autowired
    private ServiceRequestService requestService;

    @Test
    void userRegistrationAndLoginFlow() {
        AuthResponseDto registered = authService.register(new RegisterRequestDto(
                "Neha Kulkarni",
                "neha@example.com",
                "9123456780",
                "secret123",
                Role.CUSTOMER,
                null, null, null, null, null, null
        ));

        assertThat(registered.token()).isNotBlank();
        assertThat(registered.role()).isEqualTo(Role.CUSTOMER);

        AuthResponseDto loggedIn = authService.login(new LoginRequestDto("neha@example.com", "secret123"));
        assertThat(loggedIn.token()).isNotBlank();
        assertThat(loggedIn.fullName()).isEqualTo("Neha Kulkarni");
    }

    @Test
    void fullCustomerToMechanicTrackingFlow() {
        List<GarageResponseDto> nearby = garageService.findNearbyGarages(
                18.5210, 73.8450, VehicleType.BIKE, 10.0);
        assertThat(nearby).isNotEmpty();

        GarageResponseDto closest = nearby.getFirst();
        ServiceRequestResponseDto created = requestService.createRequest(new CreateServiceRequestDto(
                "Aniket",
                "9988776655",
                VehicleType.BIKE,
                "MH12AB1234",
                "Chain snapped near bridge",
                18.5210,
                73.8450,
                "Opposite metro pillar 14",
                closest.id()
        ));

        assertThat(created.status()).isEqualTo(RequestStatus.PENDING);
        assertThat(created.customerLatitude()).isEqualTo(18.5210);
        assertThat(created.garage().id()).isEqualTo(closest.id());

        List<MechanicResponseDto> mechanics = garageService.getGarageMechanics(closest.id());
        assertThat(mechanics).isNotEmpty();
        Long mechanicId = mechanics.getFirst().id();

        ServiceRequestResponseDto accepted = requestService.acceptRequest(
                created.id(), new AcceptServiceRequestDto(mechanicId, 12));
        assertThat(accepted.status()).isEqualTo(RequestStatus.ACCEPTED);
        assertThat(accepted.mechanic()).isNotNull();

        requestService.updateStatus(created.id(), RequestStatus.ON_THE_WAY);
        mechanicService.updateLocation(mechanicId, new UpdateLocationDto(18.5220, 73.8440));

        ServiceRequestResponseDto tracked = requestService.getRequest(created.id());
        assertThat(tracked.status()).isEqualTo(RequestStatus.ON_THE_WAY);
        assertThat(tracked.mechanic().currentLatitude()).isEqualTo(18.5220);
        assertThat(tracked.mechanic().currentLongitude()).isEqualTo(73.8440);
        assertThat(tracked.mechanicDistanceKm()).isNotNull();
    }
}
