package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import ru.skypro.homework.constant.AppConstants;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * DTO для смены пароля пользователя.
 */
@Data
@Schema(description = "Смена пароля пользователя")
public class NewPassword {
    @NotBlank
    @Size(min = AppConstants.PASSWORD_MIN, max = AppConstants.PASSWORD_MAX)
    @Schema(description = "текущий пароль", minLength = AppConstants.USERNAME_MIN, maxLength = AppConstants.PASSWORD_MAX)
    private String currentPassword;

    @NotBlank
    @Size(min = AppConstants.PASSWORD_MIN, max = AppConstants.PASSWORD_MAX)
    @Schema(description = "новый пароль", minLength = AppConstants.PASSWORD_MIN, maxLength = AppConstants.PASSWORD_MAX)
    private String newPassword;
}
