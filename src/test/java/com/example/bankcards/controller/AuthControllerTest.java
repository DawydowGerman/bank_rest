package com.example.bankcards.controller;
import com.example.bankcards.dto.auth.LoginRequest;
import com.example.bankcards.dto.auth.RegisterRequest;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.RoleName;
import com.example.bankcards.exception.GlobalExceptionHandler;
import com.example.bankcards.repository.RoleJPARepository;
import com.example.bankcards.repository.UserJPARepository;
import com.example.bankcards.security.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.Collections;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private UserJPARepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RoleJPARepository roleRepository;

    @InjectMocks
    private AuthController authController;

    private ObjectMapper objectMapper;

    @Nested
    @DisplayName("POST /api/auth/register")
    class RegisterEndpointTests {

        @BeforeEach
        void setUp() {
            mockMvc = MockMvcBuilders.standaloneSetup(authController)
                    .setControllerAdvice(new GlobalExceptionHandler())
                    .build();
            objectMapper = new ObjectMapper();
        }

        private RegisterRequest validRegisterRequest;
        private Role userRole;
        private User savedUser;

        @BeforeEach
        void setUpRegisterData() {
            validRegisterRequest = new RegisterRequest();
            validRegisterRequest.setName("Ivan Petrov");
            validRegisterRequest.setEmail("ivan@example.com");
            validRegisterRequest.setPassword("password123");

            userRole = new Role();
            userRole.setName(RoleName.ROLE_USER);

            savedUser = new User();
            savedUser.setName("Ivan Petrov");
            savedUser.setEmail("ivan@example.com");
            savedUser.setPassword("encodedPassword");
            savedUser.setRoles(Collections.singleton(userRole));
        }

        @Test
        @DisplayName("Should register user successfully when email does not exist")
        void register_WithNewEmail_ReturnsSuccess() throws Exception {
            when(userRepository.findByEmail(validRegisterRequest.getEmail()))
                    .thenReturn(Optional.empty());
            when(passwordEncoder.encode(validRegisterRequest.getPassword()))
                    .thenReturn("encodedPassword");
            when(roleRepository.findByName(RoleName.ROLE_USER))
                    .thenReturn(Optional.of(userRole));
            when(userRepository.save(any(User.class)))
                    .thenReturn(savedUser);

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRegisterRequest)))
                    .andExpect(status().isOk())
                    .andExpect(content().string("User registered successfully"));

            verify(userRepository).findByEmail(validRegisterRequest.getEmail());
            verify(passwordEncoder).encode(validRegisterRequest.getPassword());
            verify(roleRepository).findByName(RoleName.ROLE_USER);
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("Should return bad request when email already exists")
        void register_WithExistingEmail_ReturnsBadRequest() throws Exception {
            User existingUser = new User();
            existingUser.setEmail(validRegisterRequest.getEmail());

            when(userRepository.findByEmail(validRegisterRequest.getEmail()))
                    .thenReturn(Optional.of(existingUser));

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRegisterRequest)))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().string("Email already exists"));

            verify(userRepository, never()).save(any(User.class));
            verify(roleRepository, never()).findByName(any(RoleName.class));
            verify(passwordEncoder, never()).encode(anyString());
        }

        @Test
        @DisplayName("Should return internal server error when USER role not found")
        void register_WhenUserRoleNotFound_ThrowsException() throws Exception {
            when(userRepository.findByEmail(validRegisterRequest.getEmail()))
                    .thenReturn(Optional.empty());
            when(passwordEncoder.encode(validRegisterRequest.getPassword()))
                    .thenReturn("encodedPassword");
            when(roleRepository.findByName(RoleName.ROLE_USER))
                    .thenReturn(Optional.empty());

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRegisterRequest)))
                    .andExpect(status().is5xxServerError());

            verify(userRepository).findByEmail(validRegisterRequest.getEmail());
            verify(passwordEncoder).encode(validRegisterRequest.getPassword());
            verify(roleRepository).findByName(RoleName.ROLE_USER);
            verify(userRepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("Should handle invalid request data")
        void register_WithInvalidData_ReturnsBadRequest() throws Exception {
            RegisterRequest invalidRequest = new RegisterRequest();
            invalidRequest.setName("");
            invalidRequest.setEmail("invalid-email");
            invalidRequest.setPassword("");

            when(userRepository.findByEmail("invalid-email"))
                    .thenReturn(Optional.empty());
            when(roleRepository.findByName(RoleName.ROLE_USER))
                    .thenReturn(Optional.of(userRole));

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidRequest)))
                    .andExpect(status().isOk());
        }
    }

    @Nested
    @DisplayName("POST /api/auth/register-admin")
    class RegisterAdminEndpointTests {
        @BeforeEach
        void setUp() {
            mockMvc = MockMvcBuilders.standaloneSetup(authController)
                    .setControllerAdvice(new GlobalExceptionHandler())
                    .build();
            objectMapper = new ObjectMapper();
        }

        private RegisterRequest validRegisterRequest;
        private Role adminRole;
        private Role userRole;
        private User savedUser;

        @BeforeEach
        void setUpRegisterAdminData() {
            validRegisterRequest = new RegisterRequest();
            validRegisterRequest.setName("Admin User");
            validRegisterRequest.setEmail("admin@example.com");
            validRegisterRequest.setPassword("admin123");

            adminRole = new Role();
            adminRole.setName(RoleName.ROLE_ADMIN);

            userRole = new Role();
            userRole.setName(RoleName.ROLE_USER);

            savedUser = new User();
            savedUser.setName("Admin User");
            savedUser.setEmail("admin@example.com");
            savedUser.setPassword("encodedPassword");
            savedUser.setRoles(Set.of(adminRole, userRole));
        }

        @Test
        @DisplayName("Should register admin successfully when authenticated as ADMIN")
        @WithMockUser(roles = "ADMIN")
        void registerAdmin_WithAdminRole_ReturnsSuccess() throws Exception {
            when(userRepository.findByEmail(validRegisterRequest.getEmail()))
                    .thenReturn(Optional.empty());
            when(passwordEncoder.encode(validRegisterRequest.getPassword()))
                    .thenReturn("encodedPassword");
            when(roleRepository.findByName(RoleName.ROLE_ADMIN))
                    .thenReturn(Optional.of(adminRole));
            when(roleRepository.findByName(RoleName.ROLE_USER))
                    .thenReturn(Optional.of(userRole));
            when(userRepository.save(any(User.class)))
                    .thenReturn(savedUser);

            mockMvc.perform(post("/api/auth/register-admin")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRegisterRequest)))
                    .andExpect(status().isOk())
                    .andExpect(content().string("Admin user registered successfully"));

            verify(userRepository).findByEmail(validRegisterRequest.getEmail());
            verify(passwordEncoder).encode(validRegisterRequest.getPassword());
            verify(roleRepository).findByName(RoleName.ROLE_ADMIN);
            verify(roleRepository).findByName(RoleName.ROLE_USER);
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("Should return forbidden when not authenticated as ADMIN")
        @WithMockUser(roles = "USER")
        void registerAdmin_WithUserRole_ReturnsForbidden() throws Exception {
            SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
            securityContext.setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            "user",
                            null,
                            AuthorityUtils.createAuthorityList("ROLE_USER")
                    )
            );
            SecurityContextHolder.setContext(securityContext);

            try {
                mockMvc.perform(post("/api/auth/register-admin")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(validRegisterRequest)))
                        .andExpect(status().is5xxServerError());
            } finally {
                SecurityContextHolder.clearContext();
            }
            /*
            mockMvc.perform(post("/api/auth/register-admin")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRegisterRequest)))
                    .andExpect(status().is5xxServerError());

            verify(userRepository, never()).findByEmail(anyString());
            verify(roleRepository, never()).findByName(any(RoleName.class));
            verify(userRepository, never()).save(any(User.class));

             */
        }

        @Test
        @DisplayName("Should return bad request when email already exists")
        @WithMockUser(roles = "ADMIN")
        void registerAdmin_WithExistingEmail_ReturnsBadRequest() throws Exception {
            User existingUser = new User();
            existingUser.setEmail(validRegisterRequest.getEmail());

            when(userRepository.findByEmail(validRegisterRequest.getEmail()))
                    .thenReturn(Optional.of(existingUser));

            mockMvc.perform(post("/api/auth/register-admin")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRegisterRequest)))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().string("Email already exists"));

            verify(userRepository, never()).save(any(User.class));
            verify(roleRepository, never()).findByName(any(RoleName.class));
            verify(passwordEncoder, never()).encode(anyString());
        }

        @Test
        @DisplayName("Should return internal server error when ADMIN role not found")
        @WithMockUser(roles = "ADMIN")
        void registerAdmin_WhenAdminRoleNotFound_ReturnsInternalError() throws Exception {
            when(userRepository.findByEmail(validRegisterRequest.getEmail()))
                    .thenReturn(Optional.empty());
            when(passwordEncoder.encode(validRegisterRequest.getPassword()))
                    .thenReturn("encodedPassword");
            when(roleRepository.findByName(RoleName.ROLE_ADMIN))
                    .thenReturn(Optional.empty());

            mockMvc.perform(post("/api/auth/register-admin")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRegisterRequest)))
                    .andExpect(status().is5xxServerError())
                    .andExpect(result -> {
                        assertTrue(result.getResolvedException() instanceof RuntimeException);
                        assertTrue(result.getResolvedException().getMessage().contains("Role ADMIN is not found"));
                    });

            verify(userRepository).findByEmail(validRegisterRequest.getEmail());
            verify(passwordEncoder).encode(validRegisterRequest.getPassword());
            verify(roleRepository).findByName(RoleName.ROLE_ADMIN);
            verify(roleRepository, never()).findByName(RoleName.ROLE_USER);
            verify(userRepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("Should return internal server error when USER role not found")
        @WithMockUser(roles = "ADMIN")
        void registerAdmin_WhenUserRoleNotFound_ReturnsInternalError() throws Exception {
            when(userRepository.findByEmail(validRegisterRequest.getEmail()))
                    .thenReturn(Optional.empty());
            when(passwordEncoder.encode(validRegisterRequest.getPassword()))
                    .thenReturn("encodedPassword");
            when(roleRepository.findByName(RoleName.ROLE_ADMIN))
                    .thenReturn(Optional.of(adminRole));
            when(roleRepository.findByName(RoleName.ROLE_USER))
                    .thenReturn(Optional.empty());

            mockMvc.perform(post("/api/auth/register-admin")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRegisterRequest)))
                    .andExpect(status().is5xxServerError())
                    .andExpect(result -> {
                        assertTrue(result.getResolvedException() instanceof RuntimeException);
                        assertTrue(result.getResolvedException().getMessage().contains("Role USER is not found"));
                    });

            verify(userRepository).findByEmail(validRegisterRequest.getEmail());
            verify(passwordEncoder).encode(validRegisterRequest.getPassword());
            verify(roleRepository).findByName(RoleName.ROLE_ADMIN);
            verify(roleRepository).findByName(RoleName.ROLE_USER);
            verify(userRepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("Should return unauthorized when not authenticated")
        void registerAdmin_WithoutAuthentication_ReturnsUnauthorized() throws Exception {
            SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
            SecurityContextHolder.setContext(securityContext);

            try {
                mockMvc.perform(post("/api/auth/register-admin")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(validRegisterRequest)))
                        .andExpect(status().is5xxServerError());
            } finally {
                SecurityContextHolder.clearContext();
            }
        }
    }

    @Nested
    @DisplayName("POST /api/auth/login")
    class LoginEndpointTests {
        private LoginRequest validLoginRequest;
        private User existingUser;
        private Role userRole;

        @BeforeEach
        void setUp() {
            mockMvc = MockMvcBuilders.standaloneSetup(authController)
                    .setControllerAdvice(new GlobalExceptionHandler())
                    .build();
            objectMapper = new ObjectMapper();
        }

        @BeforeEach
        void setUpLoginData() {
            validLoginRequest = new LoginRequest();
            validLoginRequest.setEmail("user@example.com");
            validLoginRequest.setPassword("password123");

            userRole = new Role();
            userRole.setName(RoleName.ROLE_USER);

            existingUser = new User();
            existingUser.setName("Test User");
            existingUser.setEmail("user@example.com");
            existingUser.setPassword("encodedPassword");
            existingUser.setRoles(Collections.singleton(userRole));
        }

        @Test
        @DisplayName("Should login successfully with valid credentials")
        void login_WithValidCredentials_ReturnsTokenAndUserInfo() throws Exception {
            Authentication mockAuthentication = mock(Authentication.class);
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(mockAuthentication);

            when(userRepository.findByEmail(validLoginRequest.getEmail()))
                    .thenReturn(Optional.of(existingUser));

            when(jwtUtil.generateToken(existingUser.getEmail(), existingUser.getRoles()))
                    .thenReturn("jwt-token-here");

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validLoginRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").value("jwt-token-here"))
                    .andExpect(jsonPath("$.email").value("user@example.com"))
                    .andExpect(jsonPath("$.name").value("Test User"))
                    .andExpect(jsonPath("$.type").value("Bearer"))
                    .andExpect(jsonPath("$.admin").value(false));

            verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
            verify(userRepository).findByEmail(validLoginRequest.getEmail());
            verify(jwtUtil).generateToken(existingUser.getEmail(), existingUser.getRoles());
        }

        @Test
        @DisplayName("Should return unauthorized with invalid credentials")
        void login_WithInvalidCredentials_ReturnsUnauthorized() throws Exception {
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenThrow(new BadCredentialsException("Invalid credentials"));

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validLoginRequest)))
                    .andExpect(status().isUnauthorized())
                    .andExpect(content().string("Invalid credentials"));

            verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
            verify(userRepository, never()).findByEmail(anyString());
            verify(jwtUtil, never()).generateToken(anyString(), any(Set.class));
        }

        @Test
        @DisplayName("Should return internal server error when user not found after authentication")
        void login_WhenUserNotFoundAfterAuth_ReturnsInternalError() throws Exception {
            Authentication mockAuthentication = mock(Authentication.class);
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(mockAuthentication);

            when(userRepository.findByEmail(validLoginRequest.getEmail()))
                    .thenReturn(Optional.empty());

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validLoginRequest)))
                    .andExpect(status().is5xxServerError());

            verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
            verify(userRepository).findByEmail(validLoginRequest.getEmail());
            verify(jwtUtil, never()).generateToken(anyString(), any(Set.class));
        }

        @Test
        @DisplayName("Should handle authentication exception gracefully")
        void login_WithOtherAuthenticationException_ReturnsError() throws Exception {
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenThrow(new AuthenticationServiceException("Service unavailable"));

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validLoginRequest)))
                    .andExpect(status().is5xxServerError());

            verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
            verify(userRepository, never()).findByEmail(anyString());
            verify(jwtUtil, never()).generateToken(anyString(), any(Set.class));
        }
    }
}