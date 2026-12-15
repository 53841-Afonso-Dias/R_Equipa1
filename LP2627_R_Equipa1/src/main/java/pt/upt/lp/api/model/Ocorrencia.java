package pt.upt.lp.api.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "ocorrencia")
public class Ocorrencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, length = 1000)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Estado estado;

    @Column(name = "data_registo", nullable = false)
    private LocalDateTime dataRegisto;

    @Column(name = "data_atribuicao")
    private LocalDateTime dataAtribuicao;

    @Column(name = "data_ultima_alteracao", nullable = false)
    private LocalDateTime dataUltimaAlteracao;

    @Column(name = "data_resolucao")
    private LocalDateTime dataResolucao;

    @Column(name = "descricao_resolucao", length = 2000)
    private String descricaoResolucao;

    @ManyToOne(optional = false)
    @JoinColumn(name = "reportada_por_id", nullable = false)
    private Utilizador reportadaPor;

    @ManyToOne
    @JoinColumn(name = "atribuida_a_id")
    private Utilizador atribuidaA;

    @ManyToOne
    @JoinColumn(name = "resolvida_por_id")
    private Utilizador resolvidaPor;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @ManyToOne(optional = false)
    @JoinColumn(name = "local_id", nullable = false)
    private Local local;

    protected Ocorrencia() {
    }

    /** Uma ocorrência nasce sempre como REPORTADA, com a data/hora do registo. */
    public Ocorrencia(String descricao, Categoria categoria, Local local, Utilizador reportadaPor) {
        this.descricao = descricao;
        this.categoria = categoria;
        this.local = local;
        this.reportadaPor = reportadaPor;
        this.estado = Estado.REPORTADA;
        this.dataRegisto = LocalDateTime.now();
        this.dataUltimaAlteracao = this.dataRegisto;
    }

    public int getId() {
        return id;
    }

    public String getDescricao() {
        return descricao;
    }

    public Estado getEstado() {
        return estado;
    }

    public LocalDateTime getDataRegisto() {
        return dataRegisto;
    }

    public LocalDateTime getDataAtribuicao() {
        return dataAtribuicao;
    }

    public LocalDateTime getDataUltimaAlteracao() {
        return dataUltimaAlteracao;
    }

    public LocalDateTime getDataResolucao() {
        return dataResolucao;
    }

    public String getDescricaoResolucao() {
        return descricaoResolucao;
    }

    public Utilizador getReportadaPor() {
        return reportadaPor;
    }

    public Utilizador getAtribuidaA() {
        return atribuidaA;
    }

    public Utilizador getResolvidaPor() {
        return resolvidaPor;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public Local getLocal() {
        return local;
    }

    // ---- operações do ciclo de vida (as regras de quem pode fazer o quê estão em GereOcorrencias) ----

    public void atribuir(Utilizador colaborador) {
        LocalDateTime agora = LocalDateTime.now();
        this.atribuidaA = colaborador;
        this.dataAtribuicao = agora;
        this.dataUltimaAlteracao = agora;
    }

    public void iniciarTratamento() {
        this.estado = Estado.EM_TRATAMENTO;
        this.dataUltimaAlteracao = LocalDateTime.now();
    }

    public void resolver(Utilizador colaborador, String descricaoResolucao) {
        LocalDateTime agora = LocalDateTime.now();
        this.estado = Estado.RESOLVIDA;
        this.descricaoResolucao = descricaoResolucao;
        this.resolvidaPor = colaborador;
        this.dataResolucao = agora;
        this.dataUltimaAlteracao = agora;
    }
}
