// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
package com.gratex.bl.sla.bridge

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import groovy.transform.CompileStatic
import org.apache.hc.client5.http.classic.methods.HttpPost
import org.apache.hc.client5.http.config.ConnectionConfig
import org.apache.hc.client5.http.config.RequestConfig
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient
import org.apache.hc.client5.http.impl.classic.HttpClients
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder
import org.apache.hc.core5.http.ContentType
import org.apache.hc.core5.http.HttpHeaders
import org.apache.hc.core5.http.io.entity.EntityUtils
import org.apache.hc.core5.http.io.entity.StringEntity
import org.apache.hc.core5.util.Timeout
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.DisposableBean
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

import java.nio.charset.StandardCharsets

/**
 * Http implementation of {@link SlaBridgeClient}: {@code POST bridge.url} with basic authentication and a JSON body.
 * <p>
 * Properties:
 * <ul>
 *   <li>{@code bridge.url} - full url of the bridge endpoint, e.g. {@code https://sla-bridge:8443/sla/events}.
 *       Empty means the bridge is not configured and events are only logged.</li>
 *   <li>{@code bridge.user}, {@code bridge.pass} - basic auth credentials (sla-bridge {@code basic.sla.*}).</li>
 *   <li>{@code bridge.timeout} - connect / response timeout in milliseconds, default 10000.</li>
 * </ul>
 */
@CompileStatic
@Component
class HttpSlaBridgeClient implements SlaBridgeClient, InitializingBean, DisposableBean {

    private static final Logger LOGGER = LoggerFactory.getLogger(HttpSlaBridgeClient)

    /** Longest part of the error response body that is copied into the exception message. */
    private static final int MAX_ERROR_BODY = 2000

    @Value('${bridge.url:}')
    String url

    @Value('${bridge.user:}')
    String user

    @Value('${bridge.pass:}')
    String pass

    @Value('${bridge.timeout:10000}')
    long timeout

    ObjectMapper objectMapper = new ObjectMapper()
            .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)

    protected CloseableHttpClient client

    @Override
    void afterPropertiesSet() {
        Timeout to = Timeout.ofMilliseconds(timeout)

        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectionRequestTimeout(to)
                .setResponseTimeout(to)
                .build()

        ConnectionConfig connectionConfig = ConnectionConfig.custom()
                .setConnectTimeout(to)
                .setSocketTimeout(to)
                .build()

        client = HttpClients.custom()
                .setDefaultRequestConfig(requestConfig)
                .setConnectionManager(PoolingHttpClientConnectionManagerBuilder.create()
                        .setDefaultConnectionConfig(connectionConfig)
                        .build())
                .disableCookieManagement()
                .disableAuthCaching()
                .build()

        LOGGER.info("SLA bridge client ${isConfigured() ? 'configured, url: ' + url : 'NOT configured (bridge.url is empty), events are only logged'}")
    }

    @Override
    void destroy() {
        client?.close()
    }

    @Override
    boolean isConfigured() {
        return url != null && !url.trim().isEmpty()
    }

    @Override
    void send(SlaBridgeEvent event) throws SlaBridgeException {
        if (!isConfigured()) {
            LOGGER.info("SLA bridge url is not set, event not sent: ${event}")
            return
        }

        String json
        try {
            json = objectMapper.writeValueAsString(event)
        } catch (Exception e) {
            throw new SlaBridgeException("Cannot serialize ${event} to json: ${e.message}", null, e)
        }

        HttpPost post = new HttpPost(url.trim())
        post.setEntity(new StringEntity(json, ContentType.APPLICATION_JSON))
        post.setHeader(HttpHeaders.ACCEPT, ContentType.APPLICATION_JSON.mimeType)
        if (user) {
            String credentials = user + ':' + (pass ?: '')
            post.setHeader(HttpHeaders.AUTHORIZATION,
                    'Basic ' + Base64.encoder.encodeToString(credentials.getBytes(StandardCharsets.UTF_8)))
        }

        LOGGER.debug("Sending to SLA bridge ${url}: ${json}")

        try {
            client.execute(post, { response ->
                int status = response.code
                if (status < 200 || status >= 300) {
                    String body = response.entity == null ? '' : EntityUtils.toString(response.entity, StandardCharsets.UTF_8)
                    if (body.length() > MAX_ERROR_BODY) {
                        body = body.substring(0, MAX_ERROR_BODY) + '...'
                    }
                    throw new SlaBridgeException("SLA bridge answered http ${status} for ${event}: ${body}", status)
                }
                EntityUtils.consumeQuietly(response.entity)
                LOGGER.info("SLA bridge accepted ${event}, http ${status}")
                return null
            })
        } catch (SlaBridgeException e) {
            throw e
        } catch (Exception e) {
            throw new SlaBridgeException("SLA bridge call failed for ${event}: ${e.message}", null, e)
        }
    }

}
