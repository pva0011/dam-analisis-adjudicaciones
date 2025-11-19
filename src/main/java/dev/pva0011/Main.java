package dev.pva0011;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Algoritmo para procesamiento y análisis de un fichero XML
 * sobre adjudicaciones públicas de la Junta de Andalucía.
 */
public class Main {
    private static final String INPUT_XML_PATH = "./contratos.xml";
    private static final String OUTPUT_XML_PATH = "contratos-sin-tipo.xml";
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) throws Exception {

        // Obtener InputStream a partir de la ruta del fichero de entrada
        try (InputStream xmlInputStream = getInputStreamFromPath(Paths.get(INPUT_XML_PATH));
             EntityManagerFactory emf = Persistence.createEntityManagerFactory("default");
             // Obtener una instancia de EntityManager a partir de EntityManagerFactory
             EntityManager em = emf.createEntityManager()
             ) {

            // Obtener una instancia de SAXParser a partir de SAXParserFactory
            SAXParserFactory factory = SAXParserFactory.newInstance();
            SAXParser parser = factory.newSAXParser();

            // Parsear el InputStream con el handler definido, proporcionando el path del fichero de salida
            parser.parse(xmlInputStream, new CustomHandler(em, Paths.get(OUTPUT_XML_PATH)));
        } catch (Exception e) {
            log.error("Error durante el procesamiento: ", e);
        }
    }

    /**
     * Devuelve un InputStream a partir de una ruta proporcionada
     * @param path Path de la ruta del fichero
     * @return InputStream Stream del contenido del fichero
     */
    private static InputStream getInputStreamFromPath(Path path)  {
        // Early exit si el path proporcionado no corresponde a un fichero válido
        if (!Files.exists(path) || !Files.isRegularFile(path)) {
            throw new IllegalArgumentException("La ruta proporcionada no es un fichero válido: " + path);
        }

        try {
            // Devolver un BufferedInputStream para mejorar la eficiencia de lectura
            return new BufferedInputStream((Files.newInputStream(path)));
        } catch (IOException e) {
            throw new RuntimeException("Error al abrir el fichero: " + path, e);
        }
    }
}
