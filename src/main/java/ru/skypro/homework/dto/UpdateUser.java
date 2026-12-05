package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import ru.skypro.homework.constant.AppConstants;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * DTO для обновления контактных данных пользователя.
 */
@Data
@Schema(description = "Обновление информации о пользователе")
public class UpdateUser {
    @NotBlank
    @Size(min = AppConstants.UPDATE_NAME_MIN, max = AppConstants.UPDATE_NAME_MAX)
    @Schema(description = "имя пользователя", minLength = AppConstants.UPDATE_NAME_MIN, maxLength = AppConstants.UPDATE_NAME_MAX)
    private String firstName;

    @NotBlank
    @Size(min = AppConstants.UPDATE_NAME_MIN, max = AppConstants.UPDATE_NAME_MAX)
    @Schema(description = "фамилия пользователя", minLength = AppConstants.UPDATE_NAME_MIN, maxLength = AppConstants.UPDATE_NAME_MAX)
    private String lastName;

    @NotBlank
    @Pattern(regexp = AppConstants.PHONE_PATTERN)
    @Schema(description = "телефон пользователя", pattern = AppConstants.PHONE_PATTERN)
    private String phone;
}
