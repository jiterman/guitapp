package org.fiuba.guitapp.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.util.UUID;

import org.fiuba.guitapp.dto.ConfirmPasswordChangeRequest;
import org.fiuba.guitapp.dto.InitiateEmailChangeRequest;
import org.fiuba.guitapp.dto.InitiatePasswordChangeRequest;
import org.fiuba.guitapp.dto.OnboardingRequest;
import org.fiuba.guitapp.dto.UpdateEstimatedMonthlyIncomeRequest;
import org.fiuba.guitapp.dto.UpdateExpensesStructureRequest;
import org.fiuba.guitapp.dto.UpdateFcmTokenRequest;
import org.fiuba.guitapp.dto.UpdateNotificationChannelRequest;
import org.fiuba.guitapp.dto.UpdateNotificationFrequencyRequest;
import org.fiuba.guitapp.dto.UpdateUserProfileRequest;
import org.fiuba.guitapp.dto.UserProfileResponse;
import org.fiuba.guitapp.dto.VerifyEmailChangeRequest;
import org.fiuba.guitapp.model.NotificationChannel;
import org.fiuba.guitapp.model.NotificationFrequency;
import org.fiuba.guitapp.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @Test
    @WithMockUser(username = "test@example.com")
    void getMe_ShouldReturnUserProfile() throws Exception {
        UUID userId = UUID.randomUUID();
        UserProfileResponse response = new UserProfileResponse(
                userId,
                "test@example.com",
                "John",
                "Doe",
                "https://avatar.png",
                true,
                BigDecimal.valueOf(5000),
                30,
                50,
                20,
                null,
                NotificationFrequency.INSTANT,
                java.time.LocalDateTime.now());

        when(userService.getUserProfile("test@example.com")).thenReturn(response);

        mockMvc.perform(get("/api/users/me")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.avatarUrl").value("https://avatar.png"))
                .andExpect(jsonPath("$.onboardingCompleted").value(true))
                .andExpect(jsonPath("$.estimatedMonthlyIncome").value(5000))
                .andExpect(jsonPath("$.targetFixedExpenses").value(30))
                .andExpect(jsonPath("$.targetVariableExpenses").value(50))
                .andExpect(jsonPath("$.targetSavings").value(20));

        verify(userService, times(1)).getUserProfile("test@example.com");
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void completeOnboarding_ShouldReturnSuccessMessage() throws Exception {
        OnboardingRequest request = new OnboardingRequest("Maria", 30, 50, BigDecimal.valueOf(5000));

        doNothing().when(userService).completeOnboarding(eq("test@example.com"), any(OnboardingRequest.class));

        mockMvc.perform(put("/api/users/me/onboarding")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Onboarding completed successfully"));

        verify(userService, times(1)).completeOnboarding(eq("test@example.com"), any(OnboardingRequest.class));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void completeOnboarding_ShouldReturnBadRequest_WithInvalidData() throws Exception {
        OnboardingRequest request = new OnboardingRequest("", 30, 50, BigDecimal.valueOf(5000));

        mockMvc.perform(put("/api/users/me/onboarding")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(userService, never()).completeOnboarding(anyString(), any(OnboardingRequest.class));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void completeOnboarding_ShouldReturnBadRequest_WhenExpensesTooHigh() throws Exception {
        OnboardingRequest request = new OnboardingRequest("John", 99, 50, BigDecimal.valueOf(5000));

        mockMvc.perform(put("/api/users/me/onboarding")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(userService, never()).completeOnboarding(anyString(), any(OnboardingRequest.class));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void updateProfile_ShouldReturnUpdatedProfile() throws Exception {
        UpdateUserProfileRequest request = new UpdateUserProfileRequest(
                "John",
                "Doe");

        UUID userId = UUID.randomUUID();

        UserProfileResponse response = new UserProfileResponse(
                userId,
                "test@example.com",
                "John",
                "Doe",
                "https://avatar.png",
                true,
                BigDecimal.valueOf(5000),
                30,
                50,
                20,
                null,
                NotificationFrequency.INSTANT,
                java.time.LocalDateTime.now());

        when(userService.updateUserProfile(
                eq("test@example.com"),
                any(UpdateUserProfileRequest.class)))
                .thenReturn(response);

        mockMvc.perform(patch("/api/users/me/profile")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.onboardingCompleted").value(true));

        verify(userService, times(1))
                .updateUserProfile(eq("test@example.com"), any(UpdateUserProfileRequest.class));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void uploadAvatar_ShouldReturnUpdatedProfile() throws Exception {
        UUID userId = UUID.randomUUID();

        UserProfileResponse response = new UserProfileResponse(
                userId,
                "test@example.com",
                "John",
                "Doe",
                "https://avatar.png",
                true,
                BigDecimal.valueOf(5000),
                30,
                50,
                20,
                null,
                NotificationFrequency.INSTANT,
                java.time.LocalDateTime.now());

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "avatar.png",
                MediaType.IMAGE_PNG_VALUE,
                "fake-image-content".getBytes());

        when(userService.updateAvatar(eq("test@example.com"), any()))
                .thenReturn(response);

        mockMvc.perform(multipart("/api/users/me/avatar")
                .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.firstName").value("John"));

        verify(userService, times(1))
                .updateAvatar(eq("test@example.com"), any());
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void initiateEmailChange_ShouldReturnSuccessMessage() throws Exception {
        InitiateEmailChangeRequest request = new InitiateEmailChangeRequest("new@example.com");

        doNothing().when(userService).initiateEmailChange(eq("test@example.com"), any(InitiateEmailChangeRequest.class));

        mockMvc.perform(post("/api/users/me/email/initiate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("OTP sent to new email"));

        verify(userService, times(1)).initiateEmailChange(eq("test@example.com"), any(InitiateEmailChangeRequest.class));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void verifyEmailChange_ShouldReturnSuccessMessage() throws Exception {
        VerifyEmailChangeRequest request = new VerifyEmailChangeRequest("123456");

        doNothing().when(userService).verifyEmailChange(eq("test@example.com"), any(VerifyEmailChangeRequest.class));

        mockMvc.perform(post("/api/users/me/email/verify")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Email updated successfully"));

        verify(userService, times(1)).verifyEmailChange(eq("test@example.com"), any(VerifyEmailChangeRequest.class));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void initiatePasswordChange_ShouldReturnSuccessMessage() throws Exception {
        InitiatePasswordChangeRequest request = new InitiatePasswordChangeRequest("currentPassword123", "newPassword123");

        doNothing().when(userService).initiatePasswordChange(eq("test@example.com"), any(InitiatePasswordChangeRequest.class));

        mockMvc.perform(post("/api/users/me/password/initiate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password change initiated successfully"));

        verify(userService, times(1)).initiatePasswordChange(eq("test@example.com"), any(InitiatePasswordChangeRequest.class));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void confirmPasswordChange_ShouldReturnSuccessMessage() throws Exception {
        ConfirmPasswordChangeRequest request = new ConfirmPasswordChangeRequest(true);

        doNothing().when(userService).confirmPasswordChange(eq("test@example.com"), any(ConfirmPasswordChangeRequest.class));

        mockMvc.perform(post("/api/users/me/password/confirm")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password change processed successfully"));

        verify(userService, times(1)).confirmPasswordChange(eq("test@example.com"), any(ConfirmPasswordChangeRequest.class));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void updateFcmToken_ShouldReturnSuccessMessage() throws Exception {
        UpdateFcmTokenRequest request = new UpdateFcmTokenRequest("some-fcm-token");

        doNothing().when(userService).updateFcmToken(eq("test@example.com"), anyString());

        mockMvc.perform(patch("/api/users/me/fcm-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("FCM token updated successfully"));

        verify(userService, times(1)).updateFcmToken(eq("test@example.com"), eq("some-fcm-token"));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void updateNotificationChannel_ShouldReturnUpdatedProfile() throws Exception {
        UpdateNotificationChannelRequest request = new UpdateNotificationChannelRequest(NotificationChannel.EMAIL);
        UUID userId = UUID.randomUUID();
        UserProfileResponse mockResponse = new UserProfileResponse(
                userId,
                "test@example.com",
                "Test",
                "User",
                null,
                true,
                BigDecimal.valueOf(10000),
                30,
                50,
                20,
                NotificationChannel.EMAIL,
                NotificationFrequency.INSTANT,
                java.time.LocalDateTime.now());

        when(userService.updateNotificationChannel(eq("test@example.com"), eq(NotificationChannel.EMAIL)))
                .thenReturn(mockResponse);

        mockMvc.perform(patch("/api/users/me/notification-channel")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notificationChannel").value("EMAIL"));

        verify(userService, times(1)).updateNotificationChannel(eq("test@example.com"), eq(NotificationChannel.EMAIL));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void updateNotificationChannel_ShouldReturnBadRequest_WhenChannelIsNull() throws Exception {
        mockMvc.perform(patch("/api/users/me/notification-channel")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"notificationChannel\": null}"))
                .andExpect(status().isBadRequest());

        verify(userService, never()).updateNotificationChannel(anyString(), any());
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void updateNotificationFrequency_ShouldReturnUpdatedProfile() throws Exception {
        UpdateNotificationFrequencyRequest request = new UpdateNotificationFrequencyRequest(NotificationFrequency.DAILY);
        UUID userId = UUID.randomUUID();
        UserProfileResponse mockResponse = new UserProfileResponse(
                userId,
                "test@example.com",
                "Test",
                "User",
                null,
                true,
                BigDecimal.valueOf(10000),
                30,
                50,
                20,
                null,
                NotificationFrequency.DAILY,
                java.time.LocalDateTime.now());

        when(userService.updateNotificationFrequency(eq("test@example.com"), eq(NotificationFrequency.DAILY)))
                .thenReturn(mockResponse);

        mockMvc.perform(patch("/api/users/me/notification-frequency")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notificationFrequency").value("DAILY"));

        verify(userService, times(1)).updateNotificationFrequency(eq("test@example.com"), eq(NotificationFrequency.DAILY));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void updateEstimatedMonthlyIncome_ShouldReturnSuccessMessage() throws Exception {
        UpdateEstimatedMonthlyIncomeRequest request = new UpdateEstimatedMonthlyIncomeRequest(BigDecimal.valueOf(75000));
        UUID userId = UUID.randomUUID();
        UserProfileResponse mockResponse = new UserProfileResponse(
                userId,
                "test@example.com",
                "Test",
                "User",
                null,
                true,
                BigDecimal.valueOf(75000),
                30,
                50,
                20,
                null,
                NotificationFrequency.INSTANT,
                java.time.LocalDateTime.now());

        when(userService.updateEstimatedMonthlyIncome(
                eq("test@example.com"),
                eq(BigDecimal.valueOf(75000)))).thenReturn(mockResponse);

        mockMvc.perform(patch("/api/users/me/estimated-monthly-income")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Estimated monthly income updated successfully"))
                .andExpect(jsonPath("$.data.estimatedMonthlyIncome").value(75000));

        verify(userService, times(1)).updateEstimatedMonthlyIncome(
                eq("test@example.com"),
                eq(BigDecimal.valueOf(75000)));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void updateEstimatedMonthlyIncome_ShouldReturnBadRequest_WhenValueIsNull() throws Exception {
        UpdateEstimatedMonthlyIncomeRequest request = new UpdateEstimatedMonthlyIncomeRequest(null);

        mockMvc.perform(patch("/api/users/me/estimated-monthly-income")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(userService, never()).updateEstimatedMonthlyIncome(anyString(), any());
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void updateExpensesStructure_ShouldReturnSuccessMessage() throws Exception {

        UpdateExpensesStructureRequest request = new UpdateExpensesStructureRequest(50, 30);
        UUID userId = UUID.randomUUID();
        UserProfileResponse mockResponse = new UserProfileResponse(
                userId,
                "test@example.com",
                "Test",
                "User",
                null,
                true,
                BigDecimal.valueOf(10000),
                50,
                30,
                20,
                null,
                NotificationFrequency.INSTANT,
                java.time.LocalDateTime.now());

        when(userService.updateExpensesStructure(
                eq("test@example.com"),
                eq(50),
                eq(30))).thenReturn(mockResponse);

        mockMvc.perform(patch("/api/users/me/expenses-structure")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Expenses structure updated successfully"))
                .andExpect(jsonPath("$.data.email")
                        .value("test@example.com"))
                .andExpect(jsonPath("$.data.targetFixedExpenses")
                        .value(50))
                .andExpect(jsonPath("$.data.targetVariableExpenses")
                        .value(30))
                .andExpect(jsonPath("$.data.targetSavings")
                        .value(20));

        verify(userService, times(1)).updateExpensesStructure(
                eq("test@example.com"),
                eq(50),
                eq(30));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void updateExpensesStructure_ShouldReturnBadRequest_WhenValuesAreNull() throws Exception {

        UpdateExpensesStructureRequest request = new UpdateExpensesStructureRequest(null, null);

        mockMvc.perform(patch("/api/users/me/expenses-structure")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void clearMovements_ShouldReturnNoContent() throws Exception {
        doNothing().when(userService).clearMovements("test@example.com");

        mockMvc.perform(delete("/api/users/me/movements").param("email", "test@example.com"))
                .andExpect(status().isNoContent());

        verify(userService, times(1)).clearMovements("test@example.com");
    }

    @Test
    void clearMovements_ShouldReturnBadRequest_WhenUserNotFound() throws Exception {
        doThrow(new org.fiuba.guitapp.exception.AuthException(
                org.fiuba.guitapp.exception.ErrorCode.USER_NOT_FOUND, "User not found"))
                .when(userService)
                .clearMovements("test@example.com");

        mockMvc.perform(delete("/api/users/me/movements").param("email", "test@example.com"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void clearAllRecords_ShouldReturnNoContent() throws Exception {
        doNothing().when(userService).clearAllRecords("test@example.com");

        mockMvc.perform(delete("/api/users/me/records").param("email", "test@example.com"))
                .andExpect(status().isNoContent());

        verify(userService, times(1)).clearAllRecords("test@example.com");
    }

    @Test
    void clearAllRecords_ShouldReturnBadRequest_WhenUserNotFound() throws Exception {
        doThrow(new org.fiuba.guitapp.exception.AuthException(
                org.fiuba.guitapp.exception.ErrorCode.USER_NOT_FOUND, "User not found"))
                .when(userService)
                .clearAllRecords("test@example.com");

        mockMvc.perform(delete("/api/users/me/records").param("email", "test@example.com"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void resetOnboarding_ShouldReturnNoContent_WhenUserExists() throws Exception {
        doNothing().when(userService).resetOnboarding("test@example.com");

        mockMvc.perform(delete("/api/users/onboarding")
                .param("email", "test@example.com"))
                .andExpect(status().isNoContent());

        verify(userService, times(1)).resetOnboarding("test@example.com");
    }

    @Test
    void resetOnboarding_ShouldReturnBadRequest_WhenUserDoesNotExist() throws Exception {
        doThrow(new org.fiuba.guitapp.exception.AuthException(
                org.fiuba.guitapp.exception.ErrorCode.USER_NOT_FOUND, "User not found"))
                .when(userService)
                .resetOnboarding("unknown@example.com");

        mockMvc.perform(delete("/api/users/onboarding")
                .param("email", "unknown@example.com"))
                .andExpect(status().isBadRequest());
    }
}
