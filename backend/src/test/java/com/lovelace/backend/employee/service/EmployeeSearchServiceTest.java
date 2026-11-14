package com.lovelace.backend.employee.service;

import com.lovelace.backend.employee.dto.request.EmployeeFilterRequest;
import com.lovelace.backend.employee.entity.Employee;
import com.lovelace.backend.employee.mapper.EmployeeMapper;
import com.lovelace.backend.employee.repository.EmployeeRepository;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.data.jpa.domain.Specification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class EmployeeSearchServiceTest {
    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void nullAndEmptyListsDoNotAddPredicates(boolean useNull) {
        EmployeeRepository repository = mock(EmployeeRepository.class);
        EmployeeService service = new EmployeeService(repository, mock(EmployeeMapper.class), null, null, null, null, null);
        EmployeeFilterRequest request = useNull
                ? new EmployeeFilterRequest(null, null, null)
                : new EmployeeFilterRequest(List.of(), List.of(), List.of());

        service.searchEmployeesByFilter(request);

        ArgumentCaptor<Specification<Employee>> specification = ArgumentCaptor.captor();
        verify(repository).findAll(specification.capture());
        assertThat(specification.getValue().toPredicate(null, null, null)).isNull();
    }
}
