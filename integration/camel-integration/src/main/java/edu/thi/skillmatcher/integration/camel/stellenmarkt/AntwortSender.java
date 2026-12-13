// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmarkt;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.jms.Connection;
import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSException;
import jakarta.jms.MessageProducer;
import jakarta.jms.Queue;
import jakarta.jms.Session;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

// Schickt die Antwort des Stellenmarkts als XML-Text in die JMS-Queue Stellenmarkt_Rollenvorschlaege_SkillMatcher.
// Damit "versendet das Backend-System eine Nachricht", die Camel abholt und an den wartenden Prozess weiterleitet
// (Projektvorgaben: Daten aus Dateisystem/DB lesen und in JMS-Queue ablegen).
//
// Aufbau wie das JMS-Producer-Beispiel aus Vorlesung 09 (Folie 11/12):
// ConnectionFactory → Connection → start → Session → Queue → Producer → TextMessage senden → schließen
@ApplicationScoped
public class AntwortSender {

    private static final Logger LOG = Logger.getLogger(AntwortSender.class);

    private final XmlMapper xmlMapper = new XmlMapper();

    @ConfigProperty(name = "stellenmarkt.activemq.broker-url")
    String brokerUrl;

    @ConfigProperty(name = "stellenmarkt.activemq.user")
    String user;

    @ConfigProperty(name = "stellenmarkt.activemq.password")
    String password;

    @ConfigProperty(name = "stellenmarkt.antwort-queue")
    String antwortQueue;

    public void senden(MatchingAntwort antwort) throws Exception {
        String xml = xmlMapper.writeValueAsString(antwort);
        ConnectionFactory connectionFactory = new ActiveMQConnectionFactory(user, password, brokerUrl);
        // try-with-resources schließt Connection (und damit Session und Producer) auch bei einem Fehler
        try (Connection connection = connectionFactory.createConnection()) {
            connection.start();
            Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
            Queue queue = session.createQueue(antwortQueue);
            MessageProducer producer = session.createProducer(queue);
            producer.send(session.createTextMessage(xml));
        } catch (JMSException e) {
            throw new IllegalStateException("Antwort konnte nicht in die Queue " + antwortQueue + " gelegt werden", e);
        }
        LOG.infof("Antwort an %s gesendet: %s", antwortQueue, xml);
    }
}
