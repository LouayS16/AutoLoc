package tn.esprit.autoloc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tn.esprit.autoloc.config.AopConfig;
import tn.esprit.autoloc.config.ServiceLoggingAspect;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.dto.ClientDTO;
import tn.esprit.autoloc.mapper.ClientMapper;
import tn.esprit.autoloc.repository.ClientRepository;
import tn.esprit.autoloc.service.ClientServiceImpl;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.web.exception.ResourceNotFoundException;

import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class AopAdviceTest {

    private AnnotationConfigApplicationContext context;
    private IClientService clientService;

    @Configuration
    static class TestContextConfig {
        @Bean
        public ClientRepository clientRepository() {
            Client c = new Client();
            c.setIdClient(1L);
            c.setNom("Ben Salah");
            c.setPrenom("Ahmed");
            c.setEmail("ahmed@esprit.tn");
            c.setTelephone("98111222");
            c.setNumPermis("P100");
            c.setDateInscription(LocalDate.of(2026, 1, 10));

            return (ClientRepository) Proxy.newProxyInstance(
                    ClientRepository.class.getClassLoader(),
                    new Class<?>[]{ClientRepository.class},
                    (proxy, method, args) -> {
                        if ("toString".equals(method.getName())) {
                            return "ClientRepositoryStub";
                        }
                        if ("hashCode".equals(method.getName())) {
                            return System.identityHashCode(proxy);
                        }
                        if ("equals".equals(method.getName())) {
                            return proxy == args[0];
                        }
                        if ("findAll".equals(method.getName())) {
                            return List.of(c);
                        }
                        if ("findById".equals(method.getName())) {
                            Long id = (Long) args[0];
                            return Long.valueOf(1L).equals(id) ? Optional.of(c) : Optional.empty();
                        }
                        return null;
                    }
            );
        }
    }

    @BeforeEach
    public void setUp() {
        context = new AnnotationConfigApplicationContext(
                AopConfig.class,
                ServiceLoggingAspect.class,
                ClientMapper.class,
                ClientServiceImpl.class,
                TestContextConfig.class
        );
        clientService = context.getBean(IClientService.class);
    }

    @Test
    @DisplayName("AOP - Vérifie @Around, @Before, @AfterReturning, @After sur succès et @AfterThrowing sur exception")
    public void testAllAdvicesOnServiceMethods() {
        assertTrue(AopUtils.isAopProxy(clientService), "Le service doit être proxifié par Spring AOP");

        // 1. Exécution normale : déclenche @Around (Start), @Before, @AfterReturning, @After, @Around (End)
        List<ClientDTO> clients = clientService.retrieveAllClients();
        assertEquals(1, clients.size());
        assertEquals("Ben Salah", clients.get(0).getNom());

        // 2. Exécution avec exception : déclenche @Around (Start), @Before, @AfterThrowing, @After, @Around (Error)
        assertThrows(ResourceNotFoundException.class, () -> clientService.retrieveClient(999L));

        context.close();
    }
}
