package pt.upt.lp.api.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;

import pt.upt.lp.api.model.Estado;
import pt.upt.lp.api.model.Ocorrencia;
import pt.upt.lp.api.model.Utilizador;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record OcorrenciaResponse(
        int id,
        String descricao,
        Estado estado,
        String categoria,
        String local,
        LocalDateTime dataRegisto,
        LocalDateTime dataAtribuicao,
        LocalDateTime dataUltimaAlteracao,
        LocalDateTime dataResolucao,
        String descricaoResolucao,
        String reportadaPor,
        String atribuidaA,
        String resolvidaPor) {

    public static OcorrenciaResponse de(Ocorrencia o) {
        return new OcorrenciaResponse(
                o.getId(), o.getDescricao(), o.getEstado(),
                o.getCategoria().getNome(), o.getLocal().getNome(),
                o.getDataRegisto(), o.getDataAtribuicao(), o.getDataUltimaAlteracao(), o.getDataResolucao(),
                o.getDescricaoResolucao(),
                nome(o.getReportadaPor()), nome(o.getAtribuidaA()), nome(o.getResolvidaPor()));
    }

    private static String nome(Utilizador u) {
        return u == null ? null : u.getNome();
    }
}
