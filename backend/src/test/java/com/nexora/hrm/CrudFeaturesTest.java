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

    @Test
    void pagingReturnsOnePageAndTheTotal() {
        long total = departmentService.repository().count();
        var page = departmentService.page(null, 0, 1, "name", "asc");
        assertThat(page.content()).hasSize(1);
        assertThat(page.totalElements()).isEqualTo(total);
        assertThat(page.totalPages()).isEqualTo((int) total);
    }

    @Test
    void sortingWorksBothWays() {
        var asc = departmentService.page(null, 0, 100, "name", "asc").content();
        var desc = departmentService.page(null, 0, 100, "name", "desc").content();
        assertThat(asc.get(0).getId()).isEqualTo(desc.get(desc.size() - 1).getId());
    }

    @Test
    void linksToUnknownRecordsAreRejected() {
        Employee e = new Employee();
        e.setDepartmentId("no-such-id");
        assertThatThrownBy(() -> employeeService.create(e)).isInstanceOf(BadRequestException.class);
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void csvExportHasAHeaderRow() throws Exception {
        String csv = mvc.perform(get("/api/departments/export.csv"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"departments.csv\""))
                .andReturn().getResponse().getContentAsString();
        assertThat(csv.lines().findFirst().orElse("")).contains("id").contains("name");
    }
}
