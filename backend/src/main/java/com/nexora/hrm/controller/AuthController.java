package com.nexora.hrm.controller;

import com.nexora.hrm.dto.LoginRequest;
import com.nexora.hrm.dto.PasswordChangeRequest;
import com.nexora.hrm.exception.UnauthorizedException;
import com.nexora.hrm.security.AuthUser;
import com.nexora.hrm.security.TokenService;
import com.nexora.hrm.security.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

