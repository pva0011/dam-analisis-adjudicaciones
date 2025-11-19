package dev.pva0011;

import jakarta.persistence.EntityManager;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import java.io.File;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handler SAX para procesar los elementos presentes en un fichero XML.
 * Crea y persiste entidades de Adjudicacion por cada fila válida del XML.
 */
public class CustomHandler extends DefaultHandler {
    private static final Logger log = LoggerFactory.getLogger(CustomHandler.class);
    // EntityManager para persistir entidades Adjudicacion
    private final EntityManager em;
    private final File outputXmlFile;

    // Lista para crear XML de salida (sin tipo de contrato) a partir de las
    // adjudicaciones procesadas.
    private final List<Adjudicacion> adjudicaciones = new ArrayList<>();

    public CustomHandler(EntityManager entityManager, Path outputXmlPath) {
        this.em = entityManager;
        this.outputXmlFile = outputXmlPath.toFile();
    }

    public enum ElementType {
        CONTRATOS, // Nodo raíz del XML
        CONTRATO, // Representa una fila en el XML, contiene multiples columnas
        NIF,
        ADJUDICATARIO,
        OBJETO_GENERICO,
        OBJETO,
        FECHA,
        FECHA_ADJUDICACION,
        IMPORTE,
        PROVEEDORES_CONSULTADOS,
        TIPO_DE_CONTRATO,
        OTRO;

        // Obtener una constante del enum a partir del nombre del elemento XML
        public static ElementType fromString(String elementName) {
            try {
                // Convertir camelCase a mayúsculas con guiones bajos
                elementName = elementName.replaceAll("([a-z])([A-Z]+)", "$1_$2").toUpperCase();
                return ElementType.valueOf(elementName);
            } catch (IllegalArgumentException e) {
                // Si no coincide con ningún valor, devolver OTHER
                return ElementType.OTRO;
            }
        }
    }

    private int rowCount = 0;
    private int colCount = 0;
    private boolean isCol = false;
    private ElementType currElementType = ElementType.OTRO;
    private String colContent = "";

    private String currNif;
    private String currAdjudicatario;
    private String currObjetoGenerico;
    private String currObjeto;
    private LocalDateTime currTimestamp;
    private Double currImporte;
    private String currProveedoresConsultados;
    private String currTipoContrato;

    @Override
    public void startElement(String uri, String localName, String qName, Attributes attributes) {
        // Obtener el tipo de elemento actual
        currElementType = ElementType.fromString(qName);

        // Detectar el inicio del documento XML (nodo raíz)
        if(currElementType == ElementType.CONTRATOS) {
            log.info("Inicio de procesamiento del documento XML de adjudicaciones.");
            return;
        }

        // Detectar el inicio de cada fila
        if(currElementType == ElementType.CONTRATO) {
            log.info("Procesando fila {}", rowCount + 1);
            return;
        }

        // Si no se trata del nodo raíz ni de una fila, marcar que se está procesando una columna
        isCol = true;
    }

    @Override
    public void characters(char[] ch, int start, int length) {
        if (isCol) {
            colContent = new String(ch, start, length);
        }
    }

    @Override
    public void endElement(String uri, String localName, String qName) {
        // Obtener el tipo de elemento actual
        currElementType = ElementType.fromString(qName);

        // No seguir procesando si el elemento es el nodo raíz (final del documento)
        if (currElementType == ElementType.CONTRATOS) {
            return;
        }

        // Detectar el final de cada fila para añadir la adjudicación a la lista, persistirla en la base de datos,
        // resetear las variables de la fila e incrementar el contador de filas.
        if(currElementType == ElementType.CONTRATO) {
            Adjudicacion adjudicacion = getAdjudicacion();
            adjudicaciones.add(adjudicacion);
            rowCount++;
            persistAdjudicacion(adjudicacion);
            resetRowVariables();
            return;
        }

        // Si se está procesando una columna, asignar su contenido a la variable correspondiente
        // e incrementar el contador de columnas.
        if (isCol) {
            colContent = colContent.trim();
            switch (currElementType) {
                case NIF:
                    currNif = colContent;
                    break;
                case ADJUDICATARIO:
                    currAdjudicatario = colContent;
                    break;
                case OBJETO_GENERICO:
                    currObjetoGenerico = colContent;
                    break;
                case OBJETO:
                    currObjeto = colContent;
                    break;
                case FECHA_ADJUDICACION:
                    try {
                        currTimestamp = LocalDateTime.parse(colContent);
                    } catch (DateTimeParseException e) {
                        currTimestamp = null;
                    }
                    break;
                case IMPORTE:
                    String formattedImporte = colContent
                            .replace("€", "")
                            .replace(".", "")
                            .replace(",", ".");
                    try {
                        currImporte = Double.parseDouble(formattedImporte);
                    } catch (NumberFormatException e) {
                        currImporte = null;
                    }
                    break;
                case PROVEEDORES_CONSULTADOS:
                    currProveedoresConsultados = colContent;
                    break;
                case TIPO_DE_CONTRATO:
                    currTipoContrato = colContent;
                    break;
                default:
                    break;
            }
            log.info("Procesada columna {}({}): {}", colCount, currElementType, colContent);
            isCol = false;
            colCount++;
            colContent = "";
        }


    }

    @Override
    public void endDocument() throws SAXException {
        try {
            // Persistir cualquier adjudicación pendiente antes de finalizar
            if (em.getTransaction().isActive()) {
                em.getTransaction().commit();
                log.info("Adjudicaciones finales persistidas: {}", rowCount);
            }
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            log.error("Error al finalizar el documento: ", e);
        }

        log.info("Finalizado el procesamiento del documento XML. Total de filas procesadas: {}", rowCount);
        generateOutputXML();
    }

    /** Helper method para crear una instancia de Adjudicacion con los valores actuales */
    private Adjudicacion getAdjudicacion() {
        Adjudicacion adjudicacion = new Adjudicacion();
        adjudicacion.setNif(currNif);
        adjudicacion.setAdjudicatario(currAdjudicatario);
        adjudicacion.setObjetoGenerico(currObjetoGenerico);
        adjudicacion.setObjeto(currObjeto);
        adjudicacion.setTimestamp(currTimestamp);
        adjudicacion.setImporte(currImporte);
        adjudicacion.setProveedoresConsultados(currProveedoresConsultados);
        adjudicacion.setTipoDeContrato(currTipoContrato);
        return adjudicacion;
    }

    /**
     * Helper method para persistir una adjudicación en la base de datos.
     * Realiza commit cada 5 adjudicaciones para optimizar el rendimiento.
     * @param adjudicacion Adjudicación a persistir
     */
    private void persistAdjudicacion(Adjudicacion adjudicacion) {
        try {
            // Iniciar transacción si no está activa
            if (!em.getTransaction().isActive()) {
                em.getTransaction().begin();
            }

            em.persist(adjudicacion);

            // Commit cada 5 adjudicaciones
            if (rowCount % 5 == 0) {
                em.getTransaction().commit();
                em.getTransaction().begin();
                log.info("Adjudicaciones persistidas: {}", rowCount);
            }

        } catch (Exception e) {
            // Hacer rollback en caso de error
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            log.error("Error al persistir la adjudicación: ", e);
        }
    }

    /** Helper method para resetear las variables de la fila actual */
    private void resetRowVariables() {
        currNif = null;
        currAdjudicatario = null;
        currObjetoGenerico = null;
        currObjeto = null;
        currTimestamp = null;
        currImporte = null;
        currProveedoresConsultados = null;
        currTipoContrato = null;
        colCount = 0;
    }

    /**
     * Genera un fichero XML de salida con las adjudicaciones procesadas, excluyendo el campo "tipo de contrato".
     */
    public void generateOutputXML() {
        try {
            log.info("Generando fichero XML de salida sin tipo de contrato...");
            JAXBContext context = JAXBContext.newInstance(Adjudicaciones.class);
            Marshaller marshaller = context.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
            marshaller.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");

            Adjudicaciones adjudicacionesWrapper = new Adjudicaciones(adjudicaciones);
            marshaller.marshal(adjudicacionesWrapper, outputXmlFile);
            log.info("XML de salida generado en: {}", outputXmlFile.getAbsolutePath());
        } catch (JAXBException e) {
            throw new RuntimeException(e);
        }

    }
}
