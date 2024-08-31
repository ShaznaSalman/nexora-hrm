package com.nexora.hrm;

import com.nexora.hrm.exception.BadRequestException;
import com.nexora.hrm.model.Employee;
import com.nexora.hrm.service.DepartmentService;
import com.nexora.hrm.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"spring.profiles.active=dev", "app.firebase.credentials=", "app.files.local-dir=target/test-uploads"})
@AutoConfigureMockMvc
class CrudFeaturesTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    DepartmentService departmentService;
    @Autowired
    EmployeeService employeeService;

