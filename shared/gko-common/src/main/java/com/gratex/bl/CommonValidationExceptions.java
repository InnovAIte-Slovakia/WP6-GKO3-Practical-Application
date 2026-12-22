// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl;

import com.gratex.bl.exception.ClientExceptionCode;
import com.gratex.bl.repository.type.LocalizedString;

import java.util.Map;

/**
 * Validation error codes shared by the GKO and SLA applications.
 *
 * <p>Each constant carries a localized message template and an HTTP status. The wire identifier is
 * derived from the enum and constant name, e.g.
 * {@code CommonValidationExceptions.DUPLICATE_LOGIN}.</p>
 *
 * @see ClientExceptionCode
 */
public enum CommonValidationExceptions implements ClientExceptionCode {

    // *********** End user errors, errors that end user understand and have to
    // be localized

    DUPLICATE_LOGIN(
            "Používateľské meno {0} už existuje",
            Map.of(
                    "sk", "Používateľské meno {0} už existuje",
                    "en", "Login {0} already exists"
            )),

    PROJECT_HAS_OPEN_TASKS(
            "Project nie je možné uzavrieť, skontrolujte otvorené úlohy: {0}",
            Map.of(
                    "sk", "Project nie je možné uzavrieť, skontrolujte otvorené úlohy: {0}",
                    "en", "Project cannot be closed, check open tasks: {0}"
            ));

    /** Wire identifier of the constant, derived from the enum and constant name. */
    private final String code;

    /** Localized message template of the constant. */
    private final LocalizedString message;

    /** HTTP status of the constant. */
    private final int responseCode;

    /**
     * Creates a code with the given message text and localized translations, using the default
     * client status.
     *
     * @param text      the default message template
     * @param localized the localized translations keyed by language tag; may be {@code null}
     */
    CommonValidationExceptions(String text, Map<String, String> localized) {
        this(text, localized, DEFAULT_RESPONSE_CODE);
    }

    /**
     * Creates a code with the given message text, localized translations, and HTTP status.
     *
     * <p>This constructor also derives the wire identifier from the enum and constant name.</p>
     *
     * @param text         the default message template
     * @param localized    the localized translations keyed by language tag; may be {@code null}
     * @param responseCode the HTTP status
     */
    CommonValidationExceptions(String text, Map<String, String> localized, int responseCode) {
        this.code = CommonValidationExceptions.class.getSimpleName() + "." + name();
        this.message = new LocalizedString(text, localized);
        this.responseCode = responseCode;
    }

    /**
     * Returns the wire identifier of the constant.
     *
     * @return the wire identifier
     */
    @Override
    public String getCode() {
        return code;
    }

    /**
     * Returns the localized message template of the constant.
     *
     * @return the localized message template
     */
    @Override
    public LocalizedString getMessage() {
        return message;
    }

    /**
     * Returns the HTTP status of the constant.
     *
     * @return the HTTP status
     */
    @Override
    public int getResponseCode() {
        return responseCode;
    }
}
