package com.farm.microservice.service;

import com.farm.microservice.domain.Crop;
import com.farm.microservice.domain.CropFieldRegistration;
import com.farm.microservice.domain.CropType;
import com.farm.microservice.domain.Field;
import com.farm.microservice.dto.CreateCropRequest;
import com.farm.microservice.dto.UpdateCropRequest;
import com.farm.microservice.repository.CropRepository;
import com.farm.microservice.repository.FieldRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CropServiceTest {

    @Mock
    private CropRepository cropRepository;

    @Mock
    private FieldRepository fieldRepository;

    @Mock
    private AuthenticatedUserService authenticatedUserService;

    private CropService cropService;

    @BeforeEach
    void setUp() {
        org.mockito.Mockito.lenient().when(authenticatedUserService.isAdmin()).thenReturn(true);
        org.mockito.Mockito.lenient().when(authenticatedUserService.currentUsernameOrSystem()).thenReturn("system");
        org.mockito.Mockito.lenient().when(authenticatedUserService.canAccess(org.mockito.ArgumentMatchers.any())).thenReturn(true);
        FieldService fieldService = new FieldService(fieldRepository, authenticatedUserService);
        cropService = new CropService(cropRepository, fieldService, authenticatedUserService);
    }

    @Test
    void createShouldPersistCropAndRegisterItOnTheField() {
        when(fieldRepository.findById("field-1")).thenReturn(Optional.of(field("field-1", "North Field")));
        when(fieldRepository.save(any(Field.class))).thenAnswer(inv -> inv.getArgument(0));
        when(cropRepository.save(any(Crop.class))).thenAnswer(inv -> {
            Crop crop = inv.getArgument(0);
            if (crop.getId() == null) {
                crop.setId("crop-1");
            }
            return crop;
        });

        var response = cropService.create(new CreateCropRequest(
                CropType.CORN,
                LocalDate.of(2025, 3, 18),
                LocalDate.of(2025, 8, 12),
                "field-1",
                BigDecimal.valueOf(12500)
        ));

        ArgumentCaptor<Field> fieldCaptor = ArgumentCaptor.forClass(Field.class);
        verify(fieldRepository, times(1)).save(fieldCaptor.capture());
        assertThat(fieldCaptor.getValue().getCropRegistrations()).hasSize(1);
        assertThat(fieldCaptor.getValue().getCropRegistrations().getFirst().getCropType()).isEqualTo(CropType.CORN);
        assertThat(fieldCaptor.getValue().getCropRegistrations().getFirst().getPlantYear()).isEqualTo(2025);
        assertThat(fieldCaptor.getValue().getCropRegistrations().getFirst().getCollectDate()).isEqualTo(LocalDate.of(2025, 8, 12));

        assertThat(response.id()).isEqualTo("crop-1");
        assertThat(response.fieldName()).isEqualTo("North Field");
        assertThat(response.fieldRegistrations()).hasSize(1);
        assertThat(response.fieldRegistrations().getFirst().cropId()).isEqualTo("crop-1");
        assertThat(response.fieldRegistrations().getFirst().fieldName()).isEqualTo("North Field");
    }

    @Test
    void updateShouldKeepHistoricalEntryAndAddNewYearRegistrationWhenFieldChanges() {
        Crop crop = crop("crop-1", CropType.WHEAT, LocalDate.of(2024, 2, 10), LocalDate.of(2024, 8, 20), BigDecimal.valueOf(4000));
        crop.setFieldId("field-1");
        crop.setFieldRegistrations(new java.util.ArrayList<>(List.of(existingRegistration("crop-1", CropType.WHEAT, LocalDate.of(2024, 2, 10), LocalDate.of(2024, 8, 20), 2024, "field-1", "Old Field", BigDecimal.valueOf(4000)))));

        when(cropRepository.findById("crop-1")).thenReturn(Optional.of(crop));
        when(fieldRepository.findById("field-2")).thenReturn(Optional.of(field("field-2", "New Field")));
        when(fieldRepository.save(any(Field.class))).thenAnswer(inv -> inv.getArgument(0));
        when(cropRepository.save(any(Crop.class))).thenAnswer(inv -> inv.getArgument(0));

        var response = cropService.update("crop-1", new UpdateCropRequest(
                CropType.WHEAT,
                LocalDate.of(2025, 2, 11),
                LocalDate.of(2025, 8, 18),
                "field-2",
                BigDecimal.valueOf(5200)
        ));

        assertThat(response.fieldRegistrations()).hasSize(2);
        assertThat(response.fieldRegistrations())
                .extracting("fieldId")
                .containsExactlyInAnyOrder("field-1", "field-2");
        assertThat(response.fieldRegistrations())
                .extracting("plantYear")
                .containsExactlyInAnyOrder(2024, 2025);
        assertThat(response.fieldName()).isEqualTo("New Field");

        ArgumentCaptor<Field> fieldCaptor = ArgumentCaptor.forClass(Field.class);
        verify(fieldRepository, times(1)).save(fieldCaptor.capture());
        assertThat(fieldCaptor.getValue().getCropRegistrations()).hasSize(1);
        assertThat(fieldCaptor.getValue().getCropRegistrations().getFirst().getFieldId()).isEqualTo("field-2");
        assertThat(fieldCaptor.getValue().getCropRegistrations().getFirst().getPlantYear()).isEqualTo(2025);
    }

    @Test
    void updateShouldUpsertRegistrationWhenFieldAndYearStayTheSame() {
        Crop crop = crop("crop-9", CropType.CORN, LocalDate.of(2025, 4, 20), LocalDate.of(2025, 9, 20), BigDecimal.valueOf(3000));
        crop.setFieldId("field-1");
        crop.setFieldRegistrations(new java.util.ArrayList<>(List.of(existingRegistration("crop-9", CropType.CORN, LocalDate.of(2025, 4, 20), LocalDate.of(2025, 9, 20), 2025, "field-1", "North Field", BigDecimal.valueOf(3000)))));

        when(cropRepository.findById("crop-9")).thenReturn(Optional.of(crop));
        when(fieldRepository.findById("field-1")).thenReturn(Optional.of(field("field-1", "North Field")));
        when(fieldRepository.save(any(Field.class))).thenAnswer(inv -> inv.getArgument(0));
        when(cropRepository.save(any(Crop.class))).thenAnswer(inv -> inv.getArgument(0));

        var response = cropService.update("crop-9", new UpdateCropRequest(
                CropType.CORN,
                LocalDate.of(2025, 4, 20),
                LocalDate.of(2025, 9, 30),
                "field-1",
                null
        ));

        assertThat(response.fieldRegistrations()).hasSize(1);
        assertThat(response.fieldRegistrations().getFirst().revenue()).isNull();
        assertThat(response.fieldRegistrations().getFirst().cropType()).isEqualTo(CropType.CORN);
        assertThat(response.fieldRegistrations().getFirst().collectDate()).isEqualTo(LocalDate.of(2025, 9, 30));
        assertThat(response.fieldRegistrations().getFirst().fieldId()).isEqualTo("field-1");
    }

    private Field field(String id, String name) {
        Field field = new Field();
        field.setId(id);
        field.setName(name);
        field.setAreaHectares(BigDecimal.ONE);
        field.setCenterLocation(new com.farm.microservice.domain.GeoPoint(40.0, -8.0));
        field.setBoundaryCoordinates(List.of(
                new com.farm.microservice.domain.GeoPoint(40.0, -8.0),
                new com.farm.microservice.domain.GeoPoint(40.1, -8.0),
                new com.farm.microservice.domain.GeoPoint(40.1, -7.9)
        ));
        return field;
    }

    private Crop crop(String id,
                      CropType type,
                      LocalDate plantDate,
                      LocalDate collectDate,
                      BigDecimal revenue) {
        Crop crop = new Crop();
        crop.setId(id);
        crop.setCropType(type);
        crop.setPlantDate(plantDate);
        crop.setCollectDate(collectDate);
        crop.setRevenue(revenue);
        return crop;
    }

    private CropFieldRegistration existingRegistration(String cropId,
                                                       CropType cropType,
                                                       LocalDate plantDate,
                                                       LocalDate collectDate,
                                                       Integer plantYear,
                                                       String fieldId,
                                                       String fieldName,
                                                       BigDecimal revenue) {
        CropFieldRegistration registration = new CropFieldRegistration();
        registration.setRegisteredAt(Instant.now());
        registration.setCropId(cropId);
        registration.setCropType(cropType);
        registration.setPlantDate(plantDate);
        registration.setCollectDate(collectDate);
        registration.setPlantYear(plantYear);
        registration.setFieldId(fieldId);
        registration.setFieldName(fieldName);
        registration.setRevenue(revenue);
        return registration;
    }
}

