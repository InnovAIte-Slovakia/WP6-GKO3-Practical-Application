// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl;

import com.gratex.bl.exception.ClientExceptionCode;
import com.gratex.bl.repository.type.LocalizedString;

import java.util.Map;

/**
 * Application-specific validation error codes for the SLA application.
 *
 * <p>Each constant carries a localized message template and an HTTP status. The wire identifier is
 * derived from the enum and constant name, e.g. {@code AppValidationExceptions.UNKNOWN_LOGIN}.</p>
 *
 * @see ClientExceptionCode
 */
public enum AppValidationExceptions implements ClientExceptionCode {

    // *********** End user errors, errors that end user understand and have to
    // be localized

    UNKNOWN_LOGIN(
            "Používateľské meno {0} neexistuje v LDAP",
            Map.of(
                    "sk", "Používateľské meno {0} neexistuje v LDAP",
                    "en", "Login {0} does not exist in LDAP"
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
    AppValidationExceptions(String text, Map<String, String> localized) {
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
    AppValidationExceptions(String text, Map<String, String> localized, int responseCode) {
        this.code = AppValidationExceptions.class.getSimpleName() + "." + name();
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
