package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import ru.skypro.homework.constant.AppConstants;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * DTO с данными для регистрации нового пользователя.
 */
@Data
@Schema(description = "Данные для регистрации пользователя")
public class Register {
    @NotBlank
    @Size(min = AppConstants.USERNAME_MIN, max = AppConstants.USERNAME_MAX)
    @Schema(description = "логин", minLength = AppConstants.USERNAME_MIN, maxLength = AppConstants.USERNAME_MAX)
    private String username;

    @NotBlank
    @Size(min = AppConstants.PASSWORD_MIN, max = AppConstants.PASSWORD_MAX)
    @Schema(description = "пароль", minLength = AppConstants.PASSWORD_MIN, maxLength = AppConstants.PASSWORD_MAX)
    private String password;

    @NotBlank
    @Size(min = AppConstants.NAME_MIN, max = AppConstants.NAME_MAX)
    @Schema(description = "имя пользователя", minLength = AppConstants.NAME_MIN, maxLength = AppConstants.NAME_MAX)
    private String firstName;

    @NotBlank
    @Size(min = AppConstants.NAME_MIN, max = AppConstants.NAME_MAX)
    @Schema(description = "фамилия пользователя", minLength = AppConstants.NAME_MIN, maxLength = AppConstants.NAME_MAX)
    private String lastName;

    @NotBlank
    @Pattern(regexp = AppConstants.PHONE_PATTERN)
    @Schema(description = "телефон пользователя", pattern = AppConstants.PHONE_PATTERN)
    private String phone;

    @Schema(description = AppConstants.ROLE_PREFIX)
    private Role role;
}
