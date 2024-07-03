package com.nexora.hrm.controller;

import com.nexora.hrm.audit.AuditService;
import com.nexora.hrm.data.DataStore;
import com.nexora.hrm.exception.BadRequestException;
import com.nexora.hrm.model.Employee;
import com.nexora.hrm.model.Payroll;
import com.nexora.hrm.report.PdfBuilder;
import com.nexora.hrm.repository.EmployeeRepository;
import com.nexora.hrm.service.PayrollService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/payroll")
public class PayrollActionsController {
    /** Employee EPF contribution in Sri Lanka. */
    static final double EPF_RATE = 0.08;
    private final PayrollService payroll;
    private final EmployeeRepository employees;
    private final DataStore store;
    private final AuditService audit;

    public PayrollActionsController(PayrollService payroll, EmployeeRepository employees, DataStore store, AuditService audit) {
        this.payroll = payroll;
        this.employees = employees;
        this.store = store;
        this.audit = audit;
    }

    /** Creates DRAFT payroll lines for every employee who isn't terminated and has none for the period yet. */
    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Map<String, Object> generate(@RequestParam String period) {
        if (!period.matches("\\d{4}-(0[1-9]|1[0-2])")) throw new BadRequestException("Period must look like 2024-12");
        return store.inTransaction(() -> run(period));
    }

    /** One transaction: either every payroll line for the period is created, or none. */
    private Map<String, Object> run(String period) {
        Set<String> done = new HashSet<>();
        payroll.repository().findAll().stream().filter(p -> period.equals(p.getPeriod())).forEach(p -> done.add(p.getEmployeeId()));
        int created = 0, skipped = 0;
        for (Employee e : employees.findAll()) {
            if ("TERMINATED".equals(e.getStatus()) || done.contains(e.getId())) {
                skipped++;
                continue;
            }
            Payroll p = new Payroll();
            p.setEmployeeId(e.getId());
            p.setPeriod(period);
            p.setBasic(e.getSalary() == null ? 0 : e.getSalary());
            p.setAllowances(0.0);
            p.setDeductions(Math.round(p.getBasic() * EPF_RATE * 100) / 100.0);
            p.setStatus("DRAFT");
            payroll.create(p);
            created++;
        }
        audit.record("ACTION", "payroll", period, "Payroll run: " + created + " created, " + skipped + " skipped");
        return Map.of("created", created, "skipped", skipped,
                "message", created + " payroll line(s) created for " + period + ", " + skipped + " skipped");
    }

    @GetMapping("/{id}/payslip.pdf")
    public ResponseEntity<byte[]> payslip(@PathVariable String id) {
        Payroll p = payroll.findById(id);
        Employee e = employees.findById(p.getEmployeeId()).orElse(new Employee());
        Map<String, String> head = new LinkedHashMap<>();
        head.put("Employee", p.getEmployeeName());
        head.put("Employee code", e.getEmployeeCode());
        head.put("Department", e.getDepartmentName());
        head.put("Position", e.getPosition());
        head.put("Pay period", p.getPeriod());
        head.put("Status", p.getStatus());
        List<String[]> lines = List.of(
                new String[]{"Basic salary", PdfBuilder.money(p.getBasic()), ""},
                new String[]{"Allowances", PdfBuilder.money(p.getAllowances()), ""},
                new String[]{"Deductions (EPF and other)", "", PdfBuilder.money(p.getDeductions())});
        byte[] pdf = new PdfBuilder("Payslip", "Pay period " + p.getPeriod())
                .keyValues(head)
                .heading("Earnings and deductions")
                .table(new String[]{"Item", "Earnings", "Deductions"}, lines, new float[]{4, 2, 2}, 1, 2)
                .total("Net pay", PdfBuilder.money(p.getNetPay()))
                .note("This is a computer-generated payslip and needs no signature.")
                .build();
        return PdfBuilder.response(pdf, "payslip-" + e.getEmployeeCode() + "-" + p.getPeriod() + ".pdf");
    }
}
