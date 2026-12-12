// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.gemeinsam;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Named;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.camel.component.jms.JmsComponent;
import org.eclipse.microprofile.config.inject.ConfigProperty;

// Konfiguration der JMS-Komponente wie im Camel-Hauptprogramm der Vorlesung (09, Folie 46):
//   ConnectionFactory connectionFactory = new ActiveMQConnectionFactory("tcp://...:61616");
//   main.bind("jms", JmsComponent.jmsComponentAutoAcknowledge(connectionFactory));
// In Quarkus übernimmt CDI das "bind": Die Bean mit dem Namen "jms" ist die Komponente hinter "jms:queue:...".
@ApplicationScoped
public class JmsKonfiguration {

    @ConfigProperty(name = "skillmatcher.activemq.broker-url")
    String brokerUrl;

    @ConfigProperty(name = "skillmatcher.activemq.user")
    String user;

    @ConfigProperty(name = "skillmatcher.activemq.password")
    String password;

    @Produces
    @Named("jms")
    @ApplicationScoped
    JmsComponent jms() {
        ActiveMQConnectionFactory connectionFactory = new ActiveMQConnectionFactory(user, password, brokerUrl);
        return JmsComponent.jmsComponentAutoAcknowledge(connectionFactory);
    }
}
