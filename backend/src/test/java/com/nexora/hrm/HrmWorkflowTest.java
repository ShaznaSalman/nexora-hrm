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

    @Test
    @WithMockUser(roles = "MANAGER")
    void theEmployeeIsEmailedWhenLeaveIsDecided() throws Exception {
        Employee e = newEmployee();
        LeaveRequest l = request(e, LocalDate.of(2026, 5, 4), LocalDate.of(2026, 5, 5));
        mvc.perform(post("/api/leave-requests/" + l.getId() + "/reject")).andExpect(status().isOk());
        assertThat(store.findAll("notifications").stream().anyMatch(n -> "LEAVE_REJECTED".equals(n.get("type"))
                && String.valueOf(n.get("to")).contains(e.getEmail()))).isTrue();
    }

    private Employee newEmployee() {
        Employee e = new Employee();
        e.setEmployeeCode("T" + System.nanoTime());
        e.setFirstName("Test");
        e.setLastName("Person");
        e.setEmail("person" + System.nanoTime() + "@example.com");
        e.setDepartmentId("dep-eng");
        e.setSalary(1000.0);
        e.setStatus("ACTIVE");
        return employeeService.create(e);
    }

    private LeaveRequest request(Employee e, LocalDate start, LocalDate end) {
        LeaveRequest l = new LeaveRequest();
        l.setEmployeeId(e.getId());
        l.setType("ANNUAL");
        l.setStartDate(start.toString());
        l.setEndDate(end.toString());
        l.setStatus("PENDING");
        return leaves.create(l);
    }

    @Test
    void leaveDaysAreCountedAndLinkedNameIsFilled() {
        Employee e = newEmployee();
        LeaveRequest l = request(e, LocalDate.of(2025, 1, 6), LocalDate.of(2025, 1, 10));
        assertThat(l.getDays()).isEqualTo(5);
        assertThat(l.getEmployeeName()).isEqualTo("Test Person");
        assertThat(e.getDepartmentName()).isEqualTo("Engineering");
    }

    @Test
    void leaveDaysSkipWeekends() {
        LeaveRequest l = request(newEmployee(), LocalDate.of(2025, 1, 3), LocalDate.of(2025, 1, 6)); // Fri to Mon
        assertThat(l.getDays()).isEqualTo(2);
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void annualLeaveCannotExceedTheEntitlement() throws Exception {
        Employee e = newEmployee();
        e.setAnnualLeaveDays(3);
        employeeService.update(e.getId(), e);
        LeaveRequest five = request(e, LocalDate.of(2025, 6, 2), LocalDate.of(2025, 6, 6));
        mvc.perform(post("/api/leave-requests/" + five.getId() + "/approve"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Only 3")));
        LeaveRequest three = request(e, LocalDate.of(2025, 6, 9), LocalDate.of(2025, 6, 11));
        mvc.perform(post("/api/leave-requests/" + three.getId() + "/approve")).andExpect(status().isOk());
        LeaveRequest one = request(e, LocalDate.of(2025, 7, 7), LocalDate.of(2025, 7, 7));
        mvc.perform(post("/api/leave-requests/" + one.getId() + "/approve"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Only 0")));
    }

    @Test
    void endBeforeStartIsRejected() {
        Employee e = newEmployee();
        assertThatThrownBy(() -> request(e, LocalDate.of(2025, 2, 10), LocalDate.of(2025, 2, 1)))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void approvingLeaveThatCoversTodayPutsTheEmployeeOnLeave() throws Exception {
        Employee e = newEmployee();
        LeaveRequest l = request(e, LocalDate.now().minusDays(1), LocalDate.now().plusDays(2));
        mvc.perform(post("/api/leave-requests/" + l.getId() + "/approve"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("APPROVED"));
        assertThat(employees.findById(e.getId()).orElseThrow().getStatus()).isEqualTo("ON_LEAVE");

        mvc.perform(post("/api/leave-requests/" + l.getId() + "/approve")).andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void overlappingApprovedLeaveIsRefused() throws Exception {
        Employee e = newEmployee();
        LeaveRequest a = request(e, LocalDate.of(2025, 3, 3), LocalDate.of(2025, 3, 7));
        LeaveRequest b = request(e, LocalDate.of(2025, 3, 6), LocalDate.of(2025, 3, 12));
        mvc.perform(post("/api/leave-requests/" + a.getId() + "/approve")).andExpect(status().isOk());
        mvc.perform(post("/api/leave-requests/" + b.getId() + "/approve")).andExpect(status().isConflict());
        assertThat(employees.findById(e.getId()).orElseThrow().getStatus()).isEqualTo("ACTIVE");
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffCannotApproveLeave() throws Exception {
        LeaveRequest l = request(newEmployee(), LocalDate.of(2025, 4, 1), LocalDate.of(2025, 4, 2));
        mvc.perform(post("/api/leave-requests/" + l.getId() + "/approve")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void payrollRunCreatesDraftsOnceWithEpfDeducted() throws Exception {
        Employee e = newEmployee();
        String period = "2031-0" + (1 + (int) (System.nanoTime() % 9));
        mvc.perform(post("/api/payroll/generate").param("period", period)).andExpect(status().isOk());
        Payroll p = payroll.findAll().stream()
                .filter(x -> period.equals(x.getPeriod()) && e.getId().equals(x.getEmployeeId()))
                .findFirst().orElseThrow();
        assertThat(p.getDeductions()).isEqualTo(80.0);
        assertThat(p.getNetPay()).isEqualTo(920.0);
        assertThat(p.getStatus()).isEqualTo("DRAFT");

        mvc.perform(post("/api/payroll/generate").param("period", period))
                .andExpect(status().isOk()).andExpect(jsonPath("$.created").value(0));
        mvc.perform(post("/api/payroll/generate").param("period", "2024-13")).andExpect(status().isBadRequest());

        byte[] pdf = mvc.perform(get("/api/payroll/" + p.getId() + "/payslip.pdf"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
        assertThat(new String(pdf, 0, 4)).isEqualTo("%PDF");
    }
}
