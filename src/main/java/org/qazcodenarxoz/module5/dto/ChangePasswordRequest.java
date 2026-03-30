package org.qazcodenarxoz.module5.dto;

public record ChangePasswordRequest(String username, String oldPassword, String newPassword) {
}
