package com.oncall;

import com.oncall.dto.AdminOverviewDto;
import com.oncall.dto.GarageResponseDto;
import com.oncall.service.AdminService;
import com.oncall.service.MechanicService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class AdminServiceTest {

    @Autowired
    private AdminService adminService;

    @Autowired
    private MechanicService mechanicService;

    @Test
    void overviewGarageToggleAndMechanicDeleteWork() {
        AdminOverviewDto initial = adminService.getOverview();
        assertThat(initial.totalGarages()).isGreaterThan(0);
        assertThat(initial.processHealth()).isEqualTo("HEALTHY");
        assertThat(initial.garages()).isNotEmpty();
        assertThat(initial.mechanics()).isNotEmpty();

        Long firstGarageId = initial.garages().getFirst().id();
        GarageResponseDto toggled = adminService.updateGarageAvailability(firstGarageId, false);
        assertThat(toggled.available()).isFalse();

        AdminOverviewDto afterOffline = adminService.getOverview();
        assertThat(afterOffline.offlineGarages()).isGreaterThanOrEqualTo(1);
        assertThat(afterOffline.processHealth()).isIn("ATTENTION_NEEDED", "CRITICAL");

        long beforeDeleteCount = afterOffline.totalMechanics();
        Long mechanicId = afterOffline.mechanics().getFirst().id();
        mechanicService.deleteMechanic(mechanicId);

        AdminOverviewDto afterDelete = adminService.getOverview();
        assertThat(afterDelete.totalMechanics()).isEqualTo(beforeDeleteCount - 1);
    }
}
