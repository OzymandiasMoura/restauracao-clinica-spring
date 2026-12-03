package org.example.clinicarestauracao.Application.Services;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.example.clinicarestauracao.Application.Exceptions.Internacao.InternacaoInvalidQueryException;
import org.example.clinicarestauracao.Application.Exceptions.Internacao.InternacaoNotFoundException;
import org.example.clinicarestauracao.Application.Exceptions.Internacao.InternacaoWithInvalidInformationException;
import org.example.clinicarestauracao.Application.Interfaces.InternacaoRepository;
import org.example.clinicarestauracao.Application.Interfaces.PagamentoRepository;
import org.example.clinicarestauracao.Application.Reports.InternacaoMonthlyCountProjection;
import org.example.clinicarestauracao.Application.Reports.InternacaoMonthlyMovement;
import org.example.clinicarestauracao.Application.Reports.InternacoesAtivasByConvenio;
import org.example.clinicarestauracao.Application.Reports.TreatmentStageByConvenio;
import org.example.clinicarestauracao.Application.Specification.InternacaoSpecifications;
import org.example.clinicarestauracao.Domain.Entities.Acolhido;
import org.example.clinicarestauracao.Domain.Entities.Convenio;
import org.example.clinicarestauracao.Domain.Entities.Internacao;
import org.example.clinicarestauracao.Domain.Enums.TreatmentStage;
import org.example.clinicarestauracao.Domain.Validation.CpfValidator;
import org.example.clinicarestauracao.Infrastruct.Database.Audit.DatabaseAuditContext;
import org.example.clinicarestauracao.Domain.Enums.AltaTypes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor
public class InternacaoService
{
    private final InternacaoRepository repository;
    private final PagamentoRepository pagamentoRepository;
    private final AcolhidoService acolhidoService;
    private final ConvenioService convenioService;
    private final DatabaseAuditContext audit;

    public Internacao findInternacaoById(Long id)
    {
        if(id == null || id <= 0)
        {
            throw new InternacaoNotFoundException("Internação não encontrada.");
        }

        return repository.findById(id).orElseThrow(() -> new InternacaoNotFoundException("Internação não encontrada."));
    }

    public List<Internacao> findAllInternacoes()
    {
        return repository.findAll();
    }

    public List<Internacao> findInternacoesByAcolhidoId(Long id)
    {
        if(id == null || id <= 0)
        {
            throw new InternacaoNotFoundException("Internações não encontradas.");
        }
        Acolhido acolhidoToFind = acolhidoService.findAcolhidoById(id);

        return repository.findByAcolhido(acolhidoToFind);
    }

    public List<Internacao> findInternacoesByConvenioId(Long id)
    {
        if(id == null || id <= 0)
        {
            throw new InternacaoNotFoundException("Internações não encontradas.");
        }
        Convenio convenioToFind = convenioService.findConvenioById(id);

        return repository.findByConvenio(convenioToFind);
    }

    @Transactional
    public Internacao createInternacao(Internacao internacao)
    {
        if (internacao == null)
        {
            throw new InternacaoWithInvalidInformationException("Internação não pode ser nula.");
        }

        Convenio convenio = convenioService.findConvenioById(internacao.getConvenio().getId());
        Acolhido acolhido = acolhidoService.findAcolhidoById(internacao.getAcolhido().getId());

        if(repository.existsByAcolhidoAndAlta(acolhido, AltaTypes.OBITO))
        {
            throw new InternacaoWithInvalidInformationException("Acolhido se encontra em óbito.");
        }
        if (!convenio.isAtivo())
        {
            throw new InternacaoWithInvalidInformationException("Convênio inválido.");
        }
        if (!acolhido.getAtivo())
        {
            throw new InternacaoWithInvalidInformationException("Acolhido inválido.");
        }
        if (repository.existsByAcolhidoAndAtivoTrue(acolhido))
        {
            throw new InternacaoWithInvalidInformationException("Acolhido já possui internação ativa.");
        }
        long numInternacoes = repository.countByConvenioAndAtivoTrue(convenio);
        if (numInternacoes >= convenio.getMaxVagas())
        {
            throw new InternacaoWithInvalidInformationException("Vagas maxima excedente.");
        }

        return repository.save(internacao);
    }

    @Transactional
    public Internacao updateInternacao(Long id, LocalDate dataSaidaPrevista, BigDecimal valorMensalidade)
    {
        Internacao internacaoToUpdate = findInternacaoById(id);

        if (!Boolean.TRUE.equals(internacaoToUpdate.getAtivo()))
        {
            throw new InternacaoWithInvalidInformationException("Internação encerrada não pode ser atualizada.");
        }
        if (dataSaidaPrevista == null ||  valorMensalidade == null)
        {
            throw new InternacaoWithInvalidInformationException("Os dados da internação são obrigatórios.");
        }

        internacaoToUpdate.setDataSaidaPrevista(dataSaidaPrevista);
        internacaoToUpdate.setValorMensalidade(valorMensalidade);

        return repository.save(internacaoToUpdate);
    }

    @Transactional
    public Internacao endInternacaoById(Long id, AltaTypes alta, LocalDate dataSaida)
    {
        Internacao internacaoToEnd = findInternacaoById(id);

        internacaoToEnd.endInternacao(alta, dataSaida);

        return repository.save(internacaoToEnd);
    }

    @Transactional
    public void deleteInternacaoById(Long id)
    {
        Internacao internacaoToDelete = findInternacaoById(id);

        if (pagamentoRepository.existsByInternacaoId(id))
        {
            throw new InternacaoWithInvalidInformationException("Não é possível excluir a internação porque existem pagamentos vinculados.");
        }

        audit.setCurrentActor();

        try
        {
            repository.delete(internacaoToDelete);
            repository.flush();
        }
        finally
        {
            audit.clearActor();
        }
    }

    @Transactional
    public void updateTreatmentStage(LocalDate dataReferencia)
    {
        if (dataReferencia == null)
        {
            throw new InternacaoWithInvalidInformationException("Data de referência é obrigatória para atualização so estagio de tratamento.");
        }
        List<Internacao> ativas = repository.findByAtivoTrue();

        for(Internacao internacao : ativas)
        {
            internacao.updateTreatmentStage(dataReferencia);
        }

        repository.saveAll(ativas);
    }

    public Long countInternacoesAtivasByConvenio(Long id)
    {
        Convenio convenio = convenioService.findConvenioById(id);

        return repository.countByConvenioAndAtivoTrue(convenio);
    }

    public List<InternacoesAtivasByConvenio> findRelatorioInternacoesAtivasPorConvenio()
    {
        return repository.countInternacoesAtivasPorConvenio();
    }

    public List<TreatmentStageByConvenio> findRelatorioSituacaoInternacoesPorConvenio()
    {
        return repository.findTreatmentStageByConvenio();
    }

    public Page<Internacao> findInternacaoByAcolhidoName(String nome, Pageable pageable)
    {
        if (nome == null || nome.isBlank())
        {
            throw new InternacaoNotFoundException("Internação não encontrada.");
        }

        String formatted = nome.strip();

        return repository.findInternacaoByAcolhido_NomeContainingIgnoreCase(formatted, pageable);
    }

    public Page<Internacao> findInternacaoByAcolhidoCpf(String cpf, Pageable pageable)
    {
        if(cpf == null || cpf.isBlank())
        {
            throw new InternacaoNotFoundException("Internação não encontrada.");
        }

        String formatted = CpfValidator.normalize(cpf);

        if (formatted.isBlank())
        {
            throw new InternacaoNotFoundException("Internação não encontrada.");
        }

        return repository.findInternacaoByAcolhido_CpfContainingIgnoreCase(formatted, pageable);
    }

    public Page<Internacao> findInternacaoByTreatmentStage(TreatmentStage stage, Pageable pageable)
    {
        if (stage == null)
        {
            throw new InternacaoInvalidQueryException("Estagio do tratamento não pode ser nulo.");
        }

        return repository.findInternacaoByEtapaTratamento(stage, pageable);
    }

    public Page<Internacao> findInternacaoByDataEntrada(LocalDate inicio, LocalDate fim, Pageable pageable)
    {
        if(inicio == null || fim == null)
        {
            throw new InternacaoInvalidQueryException("Datas não podem ser nulas.");
        }
        if(inicio.isBefore(LocalDate.of(1900, 1, 1)))
        {
            throw new InternacaoInvalidQueryException("Data de inicio não pode ser anterior a 1900.");
        }
        if(inicio.isAfter(fim))
        {
            throw new InternacaoInvalidQueryException("Data de inicio não pode ser posterior a data de fim.");
        }

        return repository.findInternacaoByDataEntradaBetween(inicio, fim, pageable);
    }

    public Long countTotalInternacao()
    {
        return repository.count();
    }

    public Long countTotalInternacaoAtiva()
    {
        return repository.countByAtivoTrue();
    }

    public Long countTotalIntenacoesByTreatmentStage(TreatmentStage stage)
    {
        if (stage == null)
        {
            throw new InternacaoInvalidQueryException("Estagio de tratamento deve ser informado.");
        }
        return repository.countByEtapaTratamentoAndAtivoTrue(stage);
    }

    public List<InternacaoMonthlyMovement> findReportMonthlyMovement(LocalDate start, LocalDate end)
    {
        if (start == null || end == null)
        {
            throw new InternacaoInvalidQueryException("Datas não podem ser nulas.");
        }
        if (start.isBefore(LocalDate.of(1900, 1, 1)))
        {
            throw new InternacaoInvalidQueryException("Data de início não pode ser anterior a 1900.");
        }
        if (start.isAfter(end))
        {
            throw new InternacaoInvalidQueryException("Data de início não pode ser posterior à data de fim.");
        }

        Map<YearMonth, InternacaoMonthlyMovement> movimentos = new LinkedHashMap<>();

        for (YearMonth mes = YearMonth.from(start); !mes.isAfter(YearMonth.from(end)); mes = mes.plusMonths(1))
        {
            movimentos.computeIfAbsent(mes, chave -> new InternacaoMonthlyMovement(chave.getYear(), chave.getMonthValue(), 0L, 0L));
        }

        for (InternacaoMonthlyCountProjection entrada : repository.countEntradasGroupByMonth(start, end))
        {
            YearMonth mes = YearMonth.of(entrada.ano(), entrada.mes());

            movimentos.computeIfPresent(mes, (chave, atual) -> new InternacaoMonthlyMovement(atual.ano(), atual.mes(), entrada.qtde(), atual.saidas()));
        }

        for (InternacaoMonthlyCountProjection saida : repository.countSaidasGroupByMonth(start, end))
        {
            YearMonth mes = YearMonth.of(saida.ano(), saida.mes());

            movimentos.computeIfPresent(mes, (chave, atual) -> new InternacaoMonthlyMovement(atual.ano(), atual.mes(), atual.entradas(), saida.qtde()));
        }

        return new ArrayList<>(movimentos.values());
    }

    public Page<Internacao> findAllInternacoesWithSpecifications(String termo, Long convenioId, TreatmentStage stage, LocalDate dataInicio, LocalDate dataFim, Pageable pageable)
    {
        String termoNormalizado = termo == null || termo.isBlank() ? null : termo.strip();
        if (dataInicio != null && dataInicio.isBefore(LocalDate.of(1900, 1, 1)))
        {
            throw new InternacaoInvalidQueryException("Data de inicio não pode ser anterior a 1900.");
        }
        if (dataInicio != null && dataFim != null && dataInicio.isAfter(dataFim))
        {
            throw new InternacaoInvalidQueryException("Data de inicio não pode ser posterior a data de fim.");
        }
        String cpfTermo = null;

        if (termoNormalizado != null)
        {
            String somentedigitos = termoNormalizado.replaceAll("\\D", "");
            if (!somentedigitos.isEmpty())
            {
                cpfTermo = somentedigitos;
            }
        }

        Specification<Internacao> filtro = InternacaoSpecifications.porTermo(termoNormalizado, cpfTermo).and(InternacaoSpecifications.byConvenioId(convenioId)).and(InternacaoSpecifications.porEtapa(stage)).and(InternacaoSpecifications.porDataInicio(dataInicio)).and(InternacaoSpecifications.porDataFim(dataFim));

        return repository.findAll(filtro, pageable);
    }
}
