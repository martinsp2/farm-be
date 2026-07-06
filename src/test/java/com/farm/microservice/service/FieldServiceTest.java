package com.farm.microservice.service;

import com.farm.microservice.domain.Field;
import com.farm.microservice.dto.CreateFieldRequest;
import com.farm.microservice.dto.LocationPointDto;
import com.farm.microservice.repository.FieldRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FieldServiceTest {

    @Mock
    private FieldRepository fieldRepository;

    @Mock
    private AuthenticatedUserService authenticatedUserService;

    @InjectMocks
    private FieldService fieldService;

    @Test
    void createShouldPersistField() {
        CreateFieldRequest request = new CreateFieldRequest(
                "North Field",
                "Main grazing area",
                BigDecimal.valueOf(8.5),
                new LocationPointDto(40.1, -8.1),
                List.of(
                        new LocationPointDto(40.1, -8.1),
                        new LocationPointDto(40.2, -8.1),
                        new LocationPointDto(40.2, -8.0)
                )
        );

        when(authenticatedUserService.currentUsernameOrSystem()).thenReturn("user-a");

        when(fieldRepository.save(any(Field.class))).thenAnswer(inv -> {
            Field field = inv.getArgument(0);
            field.setId("field-1");
            return field;
        });

        var response = fieldService.create(request);

        ArgumentCaptor<Field> captor = ArgumentCaptor.forClass(Field.class);
        verify(fieldRepository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("North Field");
        assertThat(captor.getValue().getCreatedBy()).isEqualTo("user-a");
        assertThat(response.id()).isEqualTo("field-1");
    }
}

