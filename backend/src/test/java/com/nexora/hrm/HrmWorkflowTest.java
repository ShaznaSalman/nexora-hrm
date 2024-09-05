package com.nexora.hrm;

import com.nexora.hrm.data.DataStore;
import com.nexora.hrm.exception.BadRequestException;
import com.nexora.hrm.model.Employee;
import com.nexora.hrm.model.LeaveRequest;
import com.nexora.hrm.model.Payroll;
import com.nexora.hrm.repository.EmployeeRepository;
import com.nexora.hrm.repository.PayrollRepository;
import com.nexora.hrm.service.EmployeeService;
import com.nexora.hrm.service.LeaveRequestService;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"spring.profiles.active=dev", "app.firebase.credentials=", "app.files.local-dir=target/test-uploads"})
@AutoConfigureMockMvc
class HrmWorkflowTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    LeaveRequestService leaves;
    @Autowired
    EmployeeService employeeService;
    @Autowired
    EmployeeRepository employees;
    @Autowired
    PayrollRepository payroll;
    @Autowired
    DataStore store;

