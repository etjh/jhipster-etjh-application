package nl.etjh.swinkedin.config;

import reactor.blockhound.BlockHound;
import reactor.blockhound.integration.BlockHoundIntegration;

public class JHipsterBlockHoundIntegration implements BlockHoundIntegration {

    @Override
    public void applyTo(BlockHound.Builder builder) {
        builder.allowBlockingCallsInside("java.util.UUID", "randomUUID");
        builder.allowBlockingCallsInside("org.springframework.validation.beanvalidation.SpringValidatorAdapter", "validate");
        // The method validation of a @Validated resource, like the email of a password reset, loads the messages bundle at its first error.
        builder.allowBlockingCallsInside(
            "org.springframework.validation.beanvalidation.MethodValidationAdapter",
            "invokeValidatorForArguments"
        );
        builder.allowBlockingCallsInside("nl.etjh.swinkedin.service.MailService", "sendEmailFromTemplate");
        builder.allowBlockingCallsInside("nl.etjh.swinkedin.security.DomainUserDetailsService", "createSpringSecurityUser");
        builder.allowBlockingCallsInside("org.springframework.web.reactive.result.method.InvocableHandlerMethod", "invoke");
        builder.allowBlockingCallsInside("org.springdoc.core.service.OpenAPIService", "build");
        builder.allowBlockingCallsInside("org.springdoc.core.service.OpenAPIService", "getWebhooksClasses");
        builder.allowBlockingCallsInside("org.springdoc.core.service.AbstractRequestService", "build");
        // jhipster-needle-blockhound-integration - JHipster will add additional gradle plugins here
    }
}
