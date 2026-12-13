// Module definitions shared by the sidebar, tables and forms. Generated: edit spec.js and re-run the generator.
const config = {
  "name": "Nexora HRM",
  "title": "Human Resource Management",
  "accent": "#0d9488",
  "reports": [],
  "entities": [
    {
      "key": "departments",
      "path": "departments",
      "label": "Departments",
      "group": "People",
      "title": "name",
      "singular": "Department",
      "statusField": null,
      "sumField": "budget",
      "actions": [],
      "pageActions": [],
      "pdf": null,
      "board": null,
      "fields": [
        {
          "name": "name",
          "type": "string",
          "label": "Name",
          "required": true,
          "readOnly": false
        },
        {
          "name": "head",
          "type": "string",
          "label": "Head",
          "required": false,
          "readOnly": false
        },
        {
          "name": "location",
          "type": "string",
          "label": "Location",
          "required": false,
          "readOnly": false
        },
        {
          "name": "budget",
          "type": "number",
          "label": "Budget",
          "required": false,
          "readOnly": false
        }
      ]
    },
    {
      "key": "employees",
      "path": "employees",
      "label": "Employees",
      "group": "People",
      "title": "firstName",
      "singular": "Employee",
      "statusField": "status",
      "sumField": "salary",
      "actions": [],
      "pageActions": [],
      "pdf": null,
      "board": null,
      "fields": [
        {
          "name": "employeeCode",
          "type": "string",
          "label": "Emp Code",
          "required": true,
          "readOnly": false
        },
        {
          "name": "firstName",
          "type": "string",
          "label": "First Name",
          "required": true,
          "readOnly": false
        },
        {
          "name": "lastName",
          "type": "string",
          "label": "Last Name",
          "required": false,
          "readOnly": false
        },
        {
          "name": "email",
          "type": "email",
          "label": "Email",
          "required": false,
          "readOnly": false
        },
        {
          "name": "departmentId",
          "type": "ref",
          "label": "Department",
          "required": false,
          "readOnly": false,
          "refPath": "departments",
          "refDisplay": [
            "name"
          ],
          "displayField": "departmentName"
        },
        {
          "name": "position",
          "type": "string",
          "label": "Position",
          "required": false,
          "readOnly": false
        },
        {
          "name": "hireDate",
          "type": "date",
          "label": "Hire Date",
          "required": false,
          "readOnly": false
        },
        {
          "name": "salary",
          "type": "number",
          "label": "Salary",
          "required": false,
          "readOnly": false
        },
        {
          "name": "annualLeaveDays",
          "type": "int",
          "label": "Annual Leave Days (blank = 14)",
          "required": false,
          "readOnly": false
        },
        {
          "name": "status",
          "type": "enum",
          "label": "Status",
          "required": false,
          "readOnly": false,
          "values": [
            "ACTIVE",
            "ON_LEAVE",
            "PROBATION",
            "TERMINATED"
          ]
        }
      ]
    },
    {
      "key": "attendance",
      "path": "attendance",
      "label": "Attendance",
      "group": "Time",
      "title": "date",
      "singular": "Attendance",
      "statusField": "status",
      "sumField": null,
      "actions": [],
      "pageActions": [],
      "pdf": null,
      "board": null,
      "fields": [
        {
          "name": "employeeId",
          "type": "ref",
          "label": "Employee",
          "required": true,
          "readOnly": false,
          "refPath": "employees",
          "refDisplay": [
            "firstName",
            "lastName"
          ],
          "displayField": "employeeName"
        },
        {
          "name": "date",
          "type": "date",
          "label": "Date",
          "required": true,
          "readOnly": false
        },
        {
          "name": "checkIn",
          "type": "string",
          "label": "Check In (HH:mm)",
          "required": false,
          "readOnly": false
        },
        {
          "name": "checkOut",
          "type": "string",
          "label": "Check Out (HH:mm)",
          "required": false,
          "readOnly": false
        },
        {
          "name": "status",
          "type": "enum",
          "label": "Status",
          "required": false,
          "readOnly": false,
          "values": [
            "PRESENT",
            "LATE",
            "ABSENT",
            "REMOTE"
          ]
        }
      ]
    },
    {
      "key": "leaveRequests",
      "path": "leave-requests",
      "label": "Leave Requests",
      "group": "Time",
      "title": "startDate",
      "singular": "Leave Request",
      "statusField": "status",
      "sumField": null,
      "actions": [
        {
          "label": "Approve",
          "path": "approve",
          "roles": [
            "ADMIN",
            "MANAGER"
          ],
          "showWhen": {
            "field": "status",
            "values": [
              "PENDING"
            ]
          }
        },
        {
          "label": "Reject",
          "path": "reject",
          "roles": [
            "ADMIN",
            "MANAGER"
          ],
          "confirm": "Reject this leave request?",
          "showWhen": {
            "field": "status",
            "values": [
              "PENDING"
            ]
          }
        }
      ],
      "pageActions": [],
      "pdf": null,
      "board": null,
      "fields": [
        {
          "name": "employeeId",
          "type": "ref",
          "label": "Employee",
          "required": true,
          "readOnly": false,
          "refPath": "employees",
          "refDisplay": [
            "firstName",
            "lastName"
          ],
          "displayField": "employeeName"
        },
        {
          "name": "type",
          "type": "enum",
          "label": "Type",
          "required": false,
          "readOnly": false,
          "values": [
            "ANNUAL",
            "SICK",
            "CASUAL",
            "MATERNITY",
            "UNPAID"
          ]
        },
        {
          "name": "startDate",
          "type": "date",
          "label": "Start",
          "required": true,
          "readOnly": false
        },
        {
          "name": "endDate",
          "type": "date",
          "label": "End",
          "required": true,
          "readOnly": false
        },
        {
          "name": "days",
          "type": "int",
          "label": "Working Days",
          "required": false,
          "readOnly": true
        },
        {
          "name": "status",
          "type": "enum",
          "label": "Status",
          "required": false,
          "readOnly": false,
          "values": [
            "PENDING",
            "APPROVED",
            "REJECTED"
          ]
        },
        {
          "name": "reason",
          "type": "text",
          "label": "Reason",
          "required": false,
          "readOnly": false
        }
      ]
    },
    {
      "key": "payroll",
      "path": "payroll",
      "label": "Payroll",
      "group": "Compensation",
      "title": "period",
      "singular": "Payroll",
      "statusField": "status",
      "sumField": "netPay",
      "actions": [],
      "pageActions": [
        {
          "label": "Run payroll",
          "path": "generate",
          "roles": [
            "ADMIN",
            "MANAGER"
          ],
          "param": "period",
          "prompt": "Generate draft payroll for which month? (YYYY-MM)"
        }
      ],
      "pdf": {
        "label": "Payslip",
        "path": "payslip.pdf"
      },
      "board": null,
      "fields": [
        {
          "name": "employeeId",
          "type": "ref",
          "label": "Employee",
          "required": true,
          "readOnly": false,
          "refPath": "employees",
          "refDisplay": [
            "firstName",
            "lastName"
          ],
          "displayField": "employeeName"
        },
        {
          "name": "period",
          "type": "string",
          "label": "Period (YYYY-MM)",
          "required": true,
          "readOnly": false
        },
        {
          "name": "basic",
          "type": "number",
          "label": "Basic",
          "required": false,
          "readOnly": false
        },
        {
          "name": "allowances",
          "type": "number",
          "label": "Allowances",
          "required": false,
          "readOnly": false
        },
        {
          "name": "deductions",
          "type": "number",
          "label": "Deductions",
          "required": false,
          "readOnly": false
        },
        {
          "name": "netPay",
          "type": "number",
          "label": "Net Pay",
          "required": false,
          "readOnly": true
        },
        {
          "name": "status",
          "type": "enum",
          "label": "Status",
          "required": false,
          "readOnly": false,
          "values": [
            "DRAFT",
            "PROCESSED",
            "PAID"
          ]
        }
      ]
    },
    {
      "key": "jobPostings",
      "path": "job-postings",
      "label": "Recruitment",
      "group": "Talent",
      "title": "title",
      "singular": "Job Posting",
      "statusField": "status",
      "sumField": null,
      "actions": [],
      "pageActions": [],
      "pdf": null,
      "board": null,
      "fields": [
        {
          "name": "title",
          "type": "string",
          "label": "Job Title",
          "required": true,
          "readOnly": false
        },
        {
          "name": "departmentId",
          "type": "ref",
          "label": "Department",
          "required": false,
          "readOnly": false,
          "refPath": "departments",
          "refDisplay": [
            "name"
          ],
          "displayField": "departmentName"
        },
        {
          "name": "location",
          "type": "string",
          "label": "Location",
          "required": false,
          "readOnly": false
        },
        {
          "name": "openings",
          "type": "int",
          "label": "Openings",
          "required": false,
          "readOnly": false
        },
        {
          "name": "applicants",
          "type": "int",
          "label": "Applicants",
          "required": false,
          "readOnly": false
        },
        {
          "name": "status",
          "type": "enum",
          "label": "Status",
          "required": false,
          "readOnly": false,
          "values": [
            "OPEN",
            "INTERVIEWING",
            "FILLED",
            "CLOSED"
          ]
        }
      ]
    },
    {
      "key": "performanceReviews",
      "path": "performance-reviews",
      "label": "Performance",
      "group": "Talent",
      "title": "period",
      "singular": "Performance Review",
      "statusField": null,
      "sumField": null,
      "actions": [],
      "pageActions": [],
      "pdf": null,
      "board": null,
      "fields": [
        {
          "name": "employeeId",
          "type": "ref",
          "label": "Employee",
          "required": true,
          "readOnly": false,
          "refPath": "employees",
          "refDisplay": [
            "firstName",
            "lastName"
          ],
          "displayField": "employeeName"
        },
        {
          "name": "reviewer",
          "type": "string",
          "label": "Reviewer",
          "required": false,
          "readOnly": false
        },
        {
          "name": "period",
          "type": "string",
          "label": "Period",
          "required": false,
          "readOnly": false
        },
        {
          "name": "rating",
          "type": "int",
          "label": "Rating (1-5)",
          "required": false,
          "readOnly": false,
          "min": 1,
          "max": 5
        },
        {
          "name": "comments",
          "type": "text",
          "label": "Comments",
          "required": false,
          "readOnly": false
        }
      ]
    }
  ]
};

export const usersEntity = {
  "key": "users",
  "path": "users",
  "label": "Users",
  "group": "Administration",
  "title": "username",
  "singular": "User",
  "adminOnly": true,
  "actions": [],
  "pageActions": [],
  "pdf": null,
  "fields": [
    {
      "name": "username",
      "type": "string",
      "label": "Username",
      "required": true
    },
    {
      "name": "fullName",
      "type": "string",
      "label": "Full Name",
      "required": true
    },
    {
      "name": "role",
      "type": "enum",
      "label": "Role",
      "values": [
        "STAFF",
        "MANAGER",
        "ADMIN"
      ]
    },
    {
      "name": "mustChangePassword",
      "type": "boolean",
      "label": "Must change password",
      "readOnly": true
    },
    {
      "name": "password",
      "type": "password",
      "label": "Password (user must change it at next sign-in)"
    }
  ]
};

export const auditEntity = {
  "key": "auditLog",
  "path": "audit-log",
  "label": "Audit log",
  "group": "Administration",
  "title": "summary",
  "singular": "Entry",
  "readOnly": true,
  "noSort": true,
  "actions": [],
  "pageActions": [],
  "pdf": null,
  "fields": [
    {
      "name": "createdAt",
      "type": "datetime",
      "label": "When"
    },
    {
      "name": "user",
      "type": "string",
      "label": "User"
    },
    {
      "name": "action",
      "type": "string",
      "label": "Action"
    },
    {
      "name": "collection",
      "type": "string",
      "label": "Module"
    },
    {
      "name": "summary",
      "type": "text",
      "label": "Change"
    }
  ]
};

export const notificationsEntity = {
  "key": "notifications",
  "path": "notifications",
  "label": "Email alerts",
  "group": "Administration",
  "title": "subject",
  "singular": "Alert",
  "readOnly": true,
  "noSort": true,
  "actions": [],
  "pageActions": [],
  "pdf": null,
  "fields": [
    {
      "name": "createdAt",
      "type": "datetime",
      "label": "When"
    },
    {
      "name": "type",
      "type": "string",
      "label": "Type"
    },
    {
      "name": "to",
      "type": "string",
      "label": "To"
    },
    {
      "name": "subject",
      "type": "string",
      "label": "Subject"
    },
    {
      "name": "status",
      "type": "string",
      "label": "Status"
    }
  ]
};

export default config;
