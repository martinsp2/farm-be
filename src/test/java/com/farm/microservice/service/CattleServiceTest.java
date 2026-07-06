package com.farm.microservice.service;

import com.farm.microservice.domain.Cattle;
import com.farm.microservice.domain.Field;
import com.farm.microservice.dto.CreateCattleRequest;
import com.farm.microservice.dto.LocationPointDto;
import com.farm.microservice.dto.MoveCattleRequest;
import com.farm.microservice.exception.BadRequestException;
import com.farm.microservice.repository.CattleRepository;
import com.farm.microservice.repository.FieldRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CattleServiceTest {

    @Mock
    private CattleRepository cattleRepository;

    @Mock
    private FieldRepository fieldRepository;

    @Mock
    private AuthenticatedUserService authenticatedUserService;

    private CattleService cattleService;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        org.mockito.Mockito.lenient().when(authenticatedUserService.isAdmin()).thenReturn(true);
        org.mockito.Mockito.lenient().when(authenticatedUserService.currentUsernameOrSystem()).thenReturn("system");
        org.mockito.Mockito.lenient().when(authenticatedUserService.canAccess(org.mockito.ArgumentMatchers.any())).thenReturn(true);
        FieldService fieldService = new FieldService(fieldRepository, authenticatedUserService);
        cattleService = new CattleService(cattleRepository, fieldService, authenticatedUserService);
    }

    @Test
    void createShouldThrowWhenFieldDoesNotExist() {
        CreateCattleRequest request = new CreateCattleRequest(
                "PT-001",
                "Mimosa",
                "Holstein",
                LocalDate.parse("2024-02-01"),
                "field-404",
                new LocationPointDto(40.1, -8.1)
        );

        when(fieldRepository.findById("field-404")).thenReturn(java.util.Optional.empty());

        assertThatThrownBy(() -> cattleService.create(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("fieldId does not exist");
    }

    @Test
    void createShouldPersistWhenFieldExists() {
        CreateCattleRequest request = new CreateCattleRequest(
                "PT-002",
                "Luna",
                "Angus",
                LocalDate.parse("2023-12-01"),
                "field-1",
                new LocationPointDto(40.2, -8.2)
        );

        when(fieldRepository.findById("field-1")).thenReturn(java.util.Optional.of(field("field-1", "North Field")));
        when(cattleRepository.save(any(Cattle.class))).thenAnswer(inv -> {
            Cattle cattle = inv.getArgument(0);
            cattle.setId("cattle-1");
            return cattle;
        });

        var response = cattleService.create(request);

        assertThat(response.id()).isEqualTo("cattle-1");
        assertThat(response.tagNumber()).isEqualTo("PT-002");
        assertThat(response.fieldMovements()).hasSize(1);
        assertThat(response.fieldMovements().get(0).toFieldName()).isEqualTo("North Field");
    }

    @Test
    void moveShouldAppendMovementHistory() {
        Cattle cattle = new Cattle();
        cattle.setId("cattle-10");
        cattle.setTagNumber("PT-010");
        cattle.setName("Bella");
        cattle.setFieldId("field-1");
        cattle.setLastKnownLocation(new com.farm.microservice.domain.GeoPoint(40.3, -8.3));

        when(fieldRepository.findById("field-1")).thenReturn(java.util.Optional.of(field("field-1", "Old Field")));
        when(fieldRepository.findById("field-2")).thenReturn(java.util.Optional.of(field("field-2", "New Field")));
        when(cattleRepository.findById("cattle-10")).thenReturn(java.util.Optional.of(cattle));
        when(cattleRepository.save(any(Cattle.class))).thenAnswer(inv -> inv.getArgument(0));

        var response = cattleService.moveToField("cattle-10", new MoveCattleRequest("field-2"));

        assertThat(response.fieldId()).isEqualTo("field-2");
        assertThat(response.fieldMovements()).hasSize(1);
        assertThat(response.fieldMovements().get(0).fromFieldName()).isEqualTo("Old Field");
        assertThat(response.fieldMovements().get(0).toFieldName()).isEqualTo("New Field");
    }

    private Field field(String id, String name) {
        Field field = new Field();
        field.setId(id);
        field.setName(name);
        field.setAreaHectares(java.math.BigDecimal.ONE);
        field.setCenterLocation(new com.farm.microservice.domain.GeoPoint(40.0, -8.0));
        return field;
    }
}

