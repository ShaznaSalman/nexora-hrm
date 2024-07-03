package com.nexora.hrm.controller;

import com.nexora.hrm.dto.PageResponse;
import com.nexora.hrm.dto.UserRequest;
import com.nexora.hrm.dto.UserView;
import com.nexora.hrm.security.AuthUser;
import com.nexora.hrm.security.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

