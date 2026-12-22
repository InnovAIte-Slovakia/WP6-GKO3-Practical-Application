package com.gratex.bl


import com.gratex.bl.config.OpenIdSecurityConfig
import com.gratex.bl.config.WebJsonConfig
import com.gratex.bl.scope.ExecutionScopeRunnable
import org.springframework.boot.SpringApplication
import io.swagger.v3.oas.annotations.OpenAPIDefinition
import io.swagger.v3.oas.annotations.info.Info
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.Import

import javax.net.ssl.HostnameVerifier
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSession
import javax.net.ssl.X509TrustManager
import java.security.SecureRandom
import java.security.cert.CertificateException
import java.security.cert.X509Certificate

import static javax.net.ssl.SSLContext.getInstance

@Import([OpenIdSecurityConfig, WebJsonConfig] )
@SpringBootApplication
@ComponentScan(['com.gratex.bl'])
@OpenAPIDefinition(info = @Info(title = "API", version = "2.0", description = "Information"))
class Application {

    static void main(String[] args) {

        new ExecutionScopeRunnable(){
            @Override
            protected void doRun() {
                SpringApplication application = new SpringApplication(Application.class)
                application.sources.add('/com/gratex/bl/ApplicationContext.groovy')
                application.run(args)
            }
        }.run()
    }
}
