package dev.pva0011;

import jakarta.persistence.*;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;
import jakarta.xml.bind.annotation.XmlType;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import java.time.LocalDateTime;

@Entity
@Table(name = "adjudicaciones")
@XmlRootElement(name = "adjudicación")
// Importante para mantener el orden de los elementos en el XML generado
@XmlType(propOrder = {
        "nif",
        "adjudicatario",
        "objetoGenerico",
        "objeto",
        "timestamp",
        "importe",
        "proveedoresConsultados"
})
public class Adjudicacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nif;
    private String adjudicatario;

    @Column(name = "objeto_generico")
    private String objetoGenerico;

    private String objeto;
    private LocalDateTime timestamp;
    private Double importe;

    @Column(name = "proveedores_consultados")
    private String proveedoresConsultados;

    @Column(name = "tipo_de_contrato")
    private String tipoDeContrato;

    public Adjudicacion() {
    }

    public Adjudicacion(Long id, String nif, String adjudicatario, String objetoGenerico, String objeto,
                        LocalDateTime timestamp, Double importe, String proveedoresConsultados, String tipoDeContrato) {
        this.id = id;
        this.nif = nif;
        this.adjudicatario = adjudicatario;
        this.objetoGenerico = objetoGenerico;
        this.objeto = objeto;
        this.timestamp = timestamp;
        this.importe = importe;
        this.proveedoresConsultados = proveedoresConsultados;
        this.tipoDeContrato = tipoDeContrato;
    }

    @XmlTransient
    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @XmlElement(name = "nif")
    public String getNif() {
        return this.nif;
    }

    public void setNif(String nif) {
        this.nif = nif;
    }

    @XmlElement(name = "adjudicatario")
    public String getAdjudicatario() {
        return this.adjudicatario;
    }

    public void setAdjudicatario(String adjudicatario) {
        this.adjudicatario = adjudicatario;
    }

    @XmlElement(name = "objetoGenerico")
    public String getObjetoGenerico() {
        return this.objetoGenerico;
    }

    public void setObjetoGenerico(String objetoGenerico) {
        this.objetoGenerico = objetoGenerico;
    }

    @XmlElement(name = "objeto")
    public String getObjeto() {
        return this.objeto;
    }

    public void setObjeto(String objeto) {
        this.objeto = objeto;
    }

    @XmlElement(name = "fechaAdjudicacion")
    @XmlJavaTypeAdapter(LocalDateTimeAdapter.class)
    public LocalDateTime getTimestamp() {
        return this.timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @XmlElement(name = "importe")
    public Double getImporte() {
        return this.importe;
    }

    public void setImporte(Double importe) {
        this.importe = importe;
    }

    @XmlElement(name = "proveedoresConsultados")
    public String getProveedoresConsultados() {
        return this.proveedoresConsultados;
    }

    public void setProveedoresConsultados(String proveedoresConsultados) {
        this.proveedoresConsultados = proveedoresConsultados;
    }

    @XmlTransient
    public String getTipoDeContrato() {
        return this.tipoDeContrato;
    }

    public void setTipoDeContrato(String tipoDeContrato) {
        this.tipoDeContrato = tipoDeContrato;
    }
}
