package cl.duoc.pruebas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Entidad: cada objeto Prueba es una fila de la tabla "pruebas" en MySQL
@Entity
@Table(name = "pruebas")
public class Prueba {

    // Llave primaria, MySQL la genera sola (1, 2, 3...)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String equipoCodigo;

    @Column(nullable = false)
    private String tipoPrueba;

    // Fecha en milisegundos, igual que en la app
    @Column(nullable = false)
    private Long fecha;

    // Mediciones de aislación en megaohm
    private Double atTierra;
    private Double btTierra;
    private Double atBt;

    @Column(nullable = false)
    private String resultado;

    // Puede venir vacío (null)
    @Column(length = 500)
    private String observaciones;

    @Column(nullable = false)
    private String tecnico;

    // Constructor vacío: lo necesita JPA para crear el objeto
    public Prueba() {
    }

    // Getters y setters: leen y cambian cada campo privado
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEquipoCodigo() { return equipoCodigo; }
    public void setEquipoCodigo(String equipoCodigo) { this.equipoCodigo = equipoCodigo; }

    public String getTipoPrueba() { return tipoPrueba; }
    public void setTipoPrueba(String tipoPrueba) { this.tipoPrueba = tipoPrueba; }

    public Long getFecha() { return fecha; }
    public void setFecha(Long fecha) { this.fecha = fecha; }

    public Double getAtTierra() { return atTierra; }
    public void setAtTierra(Double atTierra) { this.atTierra = atTierra; }

    public Double getBtTierra() { return btTierra; }
    public void setBtTierra(Double btTierra) { this.btTierra = btTierra; }

    public Double getAtBt() { return atBt; }
    public void setAtBt(Double atBt) { this.atBt = atBt; }

    public String getResultado() { return resultado; }
    public void setResultado(String resultado) { this.resultado = resultado; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public String getTecnico() { return tecnico; }
    public void setTecnico(String tecnico) { this.tecnico = tecnico; }
}
