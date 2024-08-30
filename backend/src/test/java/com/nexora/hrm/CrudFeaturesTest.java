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

