package org.example.clinicarestauracao.Application.Specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.example.clinicarestauracao.Domain.Entities.Acolhido;
import org.example.clinicarestauracao.Domain.Entities.Internacao;
import org.example.clinicarestauracao.Domain.Enums.TreatmentStage;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Locale;

public class InternacaoSpecifications
{
    private InternacaoSpecifications() {}

    public static Specification<Internacao> byConvenioId(Long convenioId)
    {
        return (root, query, cb) ->
        {
            if (convenioId == null)
            {
                return cb.conjunction();
            }

            return cb.equal(root.get("convenio").get("id"), convenioId);
        };
    }

    public static Specification<Internacao> porEtapa(TreatmentStage stage)
    {
        return (root, query, cb) -> stage == null
                ? cb.conjunction()
                : cb.equal(root.get("etapaTratamento"), stage);
    }

    public static Specification<Internacao> porDataInicio(LocalDate dataInicio)
    {
        return (root, query, cb) -> dataInicio == null
                ? cb.conjunction()
                : cb.greaterThanOrEqualTo(root.<LocalDate>get("dataEntrada"), dataInicio);
    }

    public static Specification<Internacao> porDataFim(LocalDate dataFim)
    {
        return (root, query, cb) -> dataFim == null
                ? cb.conjunction()
                : cb.lessThanOrEqualTo(root.<LocalDate>get("dataEntrada"), dataFim);
    }

    public static Specification<Internacao> porTermo(String termo, String cpfTermo)
    {
        return (root, query, cb) ->
        {
            if (termo == null || termo.isBlank())
            {
                return cb.conjunction();
            }

            Join<Internacao, Acolhido> acolhido = root.join("acolhido");
            String padrao = "%" + termo.strip().toLowerCase(Locale.ROOT) + "%";

            Predicate nome = cb.like(cb.lower(acolhido.get("nome")), padrao);
            Predicate email = cb.like(cb.lower(acolhido.get("email")), padrao);

            if (cpfTermo == null || cpfTermo.isBlank())
            {
                return cb.or(nome, email);
            }

            Predicate cpf = cb.like(acolhido.get("cpf"), "%" + cpfTermo + "%");
            return cb.or(nome, email, cpf);
        };
    }
}
