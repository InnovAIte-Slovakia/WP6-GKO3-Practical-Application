package com.gratex.bl.config

import groovy.transform.CompileStatic

/**
 * Single access point for all environment variables used in tests.
 * Generated/modified by AI Kilo Code 7.8.27-gratex-028, used model gti-litellm/deepseek-v4.1-flash
 *
 * Instead of calling System.getenv() scattered across the codebase, reference
 * constants from this class (e.g. Env.PASSWORD). Missing required variables
 * cause a fast, descriptive failure at class-load time.
 */
@CompileStatic
class Env {

    /** Shared password for all example.com users (GKOV3_PASSWORD) */
    static final String PASSWORD = required('GKOV3_PASSWORD')

    /** JDBC URL for the local PostgreSQL instance (GKOV3_LOCAL_DB_URL) */
    static final String LOCAL_DB_URL = required('GKOV3_LOCAL_DB_URL')

    /** DB username for the local environment (GKOV3_USER) */
    static final String USER = required('GKOV3_USER')

    /** JDBC URL for the dev PostgreSQL instance (GKOV3_DEV_DB_URL) */
    static final String DEV_DB_URL = required('GKOV3_DEV_DB_URL')

    /** DB username for the dev environment (GKOV3_DEV_USER) */
    static final String DEV_USER = required('GKOV3_DEV_USER')

    /** DB password for the dev environment (GKOV3_DEV_PASSWORD) */
    static final String DEV_PASSWORD = required('GKOV3_DEV_PASSWORD')

    /** OAuth2 client secret for JWT authentication (GKOV3_CLIENT_SECRET) */
    static final String GKO_CLIENT_SECRET = required('GKOV3_CLIENT_SECRET')

    /** OAuth2 client secret for JWT authentication (GKOV3_CLIENT_SECRET) */
    static final String SLA_CLIENT_SECRET = required('SLAV3_CLIENT_SECRET')

    /** SLA3 customer user login (SLAV3_USERNAME), defaults to the seeded customer1 user */
    static final String SLA_USERNAME = optional('SLAV3_USERNAME', 'customer1')

    /** SLA3 customer user password (SLAV3_PASSWORD), defaults to the seeded customer1 password */
    static final String SLA_PASSWORD = optional('SLAV3_PASSWORD', 'password1')

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /**
     * Returns the value of the given environment variable.
     * Throws {@link IllegalStateException} immediately if the variable is not set,
     * so tests fail fast with a clear message rather than a cryptic NullPointerException.
     */
    static String required(String name) {
        String value = System.getenv(name)
        if (!value) {
            throw new IllegalStateException(
                "Required environment variable '${name}' is not set. " +
                'Please export it before running tests.'
            )
        }
        return value
    }

    /**
     * Returns the value of the given environment variable, or {@code defaultValue}
     * when the variable is absent or blank.
     */
    static String optional(String name, String defaultValue = null) {
        return System.getenv(name) ?: defaultValue
    }

}
