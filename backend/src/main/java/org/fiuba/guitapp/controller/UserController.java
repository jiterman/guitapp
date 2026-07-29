package org.fiuba.guitapp.controller;

import java.security.Principal;
import java.util.Map;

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
import org.fiuba.guitapp.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getMe(Principal principal) {
        UserProfileResponse response = userService.getUserProfile(principal.getName());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/onboarding")
    public ResponseEntity<Void> resetOnboarding(@RequestParam String email) {
        userService.resetOnboarding(email);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/me/onboarding")
    public ResponseEntity<?> completeOnboarding(Principal principal, @Valid @RequestBody OnboardingRequest request) {
        userService.completeOnboarding(principal.getName(), request);
        return ResponseEntity.ok(Map.of("message", "Onboarding completed successfully"));
    }

    @PatchMapping("/me/profile")
    public ResponseEntity<UserProfileResponse> updateProfile(
            Principal principal,
            @Valid @RequestBody UpdateUserProfileRequest request) {

        UserProfileResponse response = userService.updateUserProfile(principal.getName(), request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/me/avatar")
    public ResponseEntity<UserProfileResponse> uploadAvatar(
            Principal principal,
            @RequestParam("file") MultipartFile file) {

        UserProfileResponse response = userService.updateAvatar(principal.getName(), file);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/me/email/initiate")
    public ResponseEntity<?> initiateEmailChange(
            Principal principal,
            @Valid @RequestBody InitiateEmailChangeRequest request) {

        userService.initiateEmailChange(principal.getName(), request);
        return ResponseEntity.ok(Map.of("message", "OTP sent to new email"));
    }

    @PostMapping("/me/email/verify")
    public ResponseEntity<?> verifyEmailChange(
            Principal principal,
            @Valid @RequestBody VerifyEmailChangeRequest request) {

        userService.verifyEmailChange(principal.getName(), request);
        return ResponseEntity.ok(Map.of("message", "Email updated successfully"));
    }

    @PostMapping("/me/password/initiate")
    public ResponseEntity<?> initiatePasswordChange(
            Principal principal,
            @Valid @RequestBody InitiatePasswordChangeRequest request) {

        userService.initiatePasswordChange(
                principal.getName(),
                request);

        return ResponseEntity.ok(
                Map.of("message", "Password change initiated successfully"));
    }

    @PostMapping("/me/password/confirm")
    public ResponseEntity<?> confirmPasswordChange(
            Principal principal,
            @Valid @RequestBody ConfirmPasswordChangeRequest request) {

        userService.confirmPasswordChange(
                principal.getName(),
                request);

        return ResponseEntity.ok(
                Map.of("message", "Password change processed successfully"));
    }

    @PatchMapping("/me/fcm-token")
    public ResponseEntity<?> updateFcmToken(
            Principal principal,
            @Valid @RequestBody UpdateFcmTokenRequest request) {

        userService.updateFcmToken(principal.getName(), request.fcmToken());
        return ResponseEntity.ok(Map.of("message", "FCM token updated successfully"));
    }

    @PatchMapping("/me/notification-channel")
    public ResponseEntity<UserProfileResponse> updateNotificationChannel(
            Principal principal,
            @Valid @RequestBody UpdateNotificationChannelRequest request) {

        UserProfileResponse response = userService.updateNotificationChannel(
                principal.getName(),
                request.notificationChannel());
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/me/notification-frequency")
    public ResponseEntity<UserProfileResponse> updateNotificationFrequency(
            Principal principal,
            @Valid @RequestBody UpdateNotificationFrequencyRequest request) {

        UserProfileResponse response = userService.updateNotificationFrequency(
                principal.getName(),
                request.notificationFrequency());
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/me/estimated-monthly-income")
    public ResponseEntity<?> updateEstimatedMonthlyIncome(
            Principal principal,
            @Valid @RequestBody UpdateEstimatedMonthlyIncomeRequest request) {

        UserProfileResponse updated = userService.updateEstimatedMonthlyIncome(
                principal.getName(),
                request.estimatedMonthlyIncome());

        return ResponseEntity.ok(
                Map.of(
                        "message", "Estimated monthly income updated successfully",
                        "data", updated));
    }

    @DeleteMapping("/me/movements")
    public ResponseEntity<Void> clearMovements(@RequestParam String email) {
        userService.clearMovements(email);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/me/records")
    public ResponseEntity<Void> clearAllRecords(@RequestParam String email) {
        userService.clearAllRecords(email);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/me/expenses-structure")
    public ResponseEntity<?> updateExpensesStructure(
            Principal principal,
            @Valid @RequestBody UpdateExpensesStructureRequest request) {

        UserProfileResponse updated = userService.updateExpensesStructure(
                principal.getName(),
                request.targetFixedExpenses(),
                request.targetVariableExpenses());

        return ResponseEntity.ok(
                Map.of(
                        "message", "Expenses structure updated successfully",
                        "data", updated));
    }
}
