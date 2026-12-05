package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import ru.skypro.homework.constant.AppConstants;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * DTO с учётными данными для входа пользователя.
 */
@Data
@Schema(description = "Данные для авторизации пользователя")
public class Login {
    @NotBlank
    @Size(min = AppConstants.USERNAME_MIN, max = AppConstants.USERNAME_MAX)
    @Schema(description = "логин", minLength = AppConstants.USERNAME_MIN, maxLength = AppConstants.USERNAME_MAX)
    private String username;

    @NotBlank
    @Size(min = AppConstants.PASSWORD_MIN, max = AppConstants.PASSWORD_MAX)
    @Schema(description = "пароль", minLength = AppConstants.PASSWORD_MIN, maxLength = AppConstants.PASSWORD_MAX)
    private String password;
}
