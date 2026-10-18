package br.com.saumec.projeto;
import java.time.LocalDate;
public record ProjetoOsRequest(String codigo, String nome, TipoProjetoOs tipo, Long projetoPaiId,
        Long clienteId, String clienteNome, String clienteDocumento, String descricao,
        LocalDate dataInicio, LocalDate prazoEntrega, Boolean ativo) {}
