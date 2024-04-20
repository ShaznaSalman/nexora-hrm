package com.nexora.hrm.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexora.hrm.data.Json;
import com.nexora.hrm.model.BaseEntity;
import com.nexora.hrm.security.UserService;
import com.nexora.hrm.service.AbstractCrudService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Creates the first sign-in accounts, then (development only) loads demo rows into empty collections. */
@Component
@Order(1)
public class DataSeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private final List<AbstractCrudService<? extends BaseEntity>> services;
    private final UserService users;
    private final boolean seedDemoData;
    private final boolean demoAccounts;
    private final String initialAdminPassword;

    public DataSeeder(List<AbstractCrudService<? extends BaseEntity>> services, UserService users,
                      @Value("${app.seed-demo-data:false}") boolean seedDemoData,
                      @Value("${app.demo-accounts:false}") boolean demoAccounts,
                      @Value("${app.initial-admin-password:}") String initialAdminPassword) {
        this.services = services;
        this.users = users;
        this.seedDemoData = seedDemoData;
        this.demoAccounts = demoAccounts;
        this.initialAdminPassword = initialAdminPassword;
    }

