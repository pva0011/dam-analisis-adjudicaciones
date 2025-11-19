package dev.pva0011;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.util.List;

/**
 *  Wrapper que permite a JAXB crear un nodo raíz que contenga múltiples adjudicaciones
 */
@XmlRootElement(name = "adjudicaciones")
public class Adjudicaciones {

    private List<Adjudicacion> adjudicaciones;

    public Adjudicaciones() {
    }

    public Adjudicaciones(List<Adjudicacion> adjudicaciones) {
        this.adjudicaciones = adjudicaciones;
    }

    @XmlElement(name = "adjudicación")
    public List<Adjudicacion> getAdjudicaciones() {
        return adjudicaciones;
    }

    public void setAdjudicaciones(List<Adjudicacion> adjudicaciones) {
        this.adjudicaciones = adjudicaciones;
    }
}
