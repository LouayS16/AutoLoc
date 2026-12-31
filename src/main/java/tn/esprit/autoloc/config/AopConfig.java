package tn.esprit.autoloc.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@Configuration
@EnableAspectJAutoProxy
public class AopConfig {
    // Active la prise en charge des aspects AspectJ (@Aspect) dans le contexte Spring
}
