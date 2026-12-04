package org.example.clinicarestauracao.Application.Controllers;


import org.junit.jupiter.api.DisplayName;
import org.example.clinicarestauracao.Application.Dtos.InternacaoDtos.*;
import org.example.clinicarestauracao.Application.Reports.InternacoesAtivasByConvenio;
import org.example.clinicarestauracao.Application.Reports.InternacaoMonthlyMovement;
import org.example.clinicarestauracao.Application.Reports.TreatmentStageByConvenio;
import org.example.clinicarestauracao.Application.Services.AcolhidoService;
import org.example.clinicarestauracao.Application.Services.ConvenioService;
import org.example.clinicarestauracao.Application.Services.InternacaoService;
import org.example.clinicarestauracao.Builders.AcolhidoTestBuilder;
import org.example.clinicarestauracao.Builders.ConvenioTestBuilder;
import org.example.clinicarestauracao.Builders.InternacaoTestBuilder;
import org.example.clinicarestauracao.Domain.Entities.Acolhido;
import org.example.clinicarestauracao.Domain.Entities.Convenio;
import org.example.clinicarestauracao.Domain.Entities.Internacao;
import org.example.clinicarestauracao.Domain.Enums.AltaTypes;
import org.example.clinicarestauracao.Domain.Enums.ArrivalType;
import org.example.clinicarestauracao.Domain.Enums.TreatmentStage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.example.clinicarestauracao.Application.Dtos.PageResponseDto;

@ExtendWith(MockitoExtension.class)
class InternacaoControllerTest
{
    @Mock
    private InternacaoService service;
    @Mock
    private AcolhidoService acolhidoService;
    @Mock
    private ConvenioService convenioService;
    @InjectMocks
    private InternacaoController controller;

    @BeforeEach
    void setUpRequestContext()
    {
        MockHttpServletRequest request = new MockHttpServletRequest();

        request.setScheme("http");
        request.setServerName("localhost");
        request.setServerPort(8080);
        request.setRequestURI("/internacoes");

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @AfterEach
    void clearRequestContext()
    {
        RequestContextHolder.resetRequestAttributes();
    }


    // Testes findAll

    @DisplayName("Deve buscar todas as internações com sucesso")
    @Test
    void shouldFindAllInternacoesSuccessfully()
    {
        Acolhido primeiroAcolhido = AcolhidoTestBuilder.newAcolhido().setId(1L).setNome("Maria Silva").build();
        Convenio primeiroConvenio = new ConvenioTestBuilder().setId(1L).setDescricao("Convênio particular").build();
        Internacao primeiraInternacao = InternacaoTestBuilder.newInternacao().setId(1L).setAcolhido(primeiroAcolhido).setConvenio(primeiroConvenio).build();
        Acolhido segundoAcolhido = AcolhidoTestBuilder.newAcolhido().setId(2L).setNome("João da Silva").build();
        Convenio segundoConvenio = new ConvenioTestBuilder().setId(2L).setDescricao("Convênio municipal").build();
        LocalDate dataSaida = LocalDate.of(2026, 9, 10);
        Internacao segundaInternacao = InternacaoTestBuilder.newInternacao().setId(2L).setAcolhido(segundoAcolhido).setConvenio(segundoConvenio).setDataSaida(dataSaida).setAtivo(false).setAlta(AltaTypes.CONCLUSAO).build();

        Mockito.when(service.findAllInternacoes()).thenReturn(List.of(primeiraInternacao, segundaInternacao));

        ResponseEntity<List<InternacaoResponseDto>> response = controller.findAll();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());

        InternacaoResponseDto primeiraResponse = response.getBody().getFirst();

        assertAll(
                () -> assertEquals(primeiraInternacao.getId(), primeiraResponse.id()),
                () -> assertEquals(primeiraInternacao.getDataEntrada(), primeiraResponse.dataEntrada()),
                () -> assertEquals(primeiraInternacao.getDataSaidaPrevista(), primeiraResponse.dataSaidaPrevista()),
                () -> assertNull(primeiraResponse.dataSaida()),
                () -> assertEquals(primeiraInternacao.getEtapaTratamento(), primeiraResponse.etapaTratamento()),
                () -> assertEquals(primeiraInternacao.getValorMensalidade(), primeiraResponse.valorMensalidade()),
                () -> assertTrue(primeiraResponse.ativo()),
                () -> assertNull(primeiraResponse.alta()),
                () -> assertNotNull(primeiraResponse.acolhido()),
                () -> assertEquals(primeiroAcolhido.getId(), primeiraResponse.acolhido().id()),
                () -> assertEquals(primeiroAcolhido.getNome(), primeiraResponse.acolhido().nome()),
                () -> assertNotNull(primeiraResponse.convenio()),
                () -> assertEquals(primeiroConvenio.getId(), primeiraResponse.convenio().id()),
                () -> assertEquals(primeiroConvenio.getDescricao(), primeiraResponse.convenio().descricao())
        );

        InternacaoResponseDto segundaResponse = response.getBody().get(1);

        assertAll(
                () -> assertEquals(segundaInternacao.getId(), segundaResponse.id()),
                () -> assertEquals(segundoAcolhido.getId(), segundaResponse.acolhido().id()),
                () -> assertEquals(segundoConvenio.getId(), segundaResponse.convenio().id()),
                () -> assertEquals(dataSaida, segundaResponse.dataSaida()),
                () -> assertFalse(segundaResponse.ativo()),
                () -> assertEquals(AltaTypes.CONCLUSAO, segundaResponse.alta())
        );

        Mockito.verify(service).findAllInternacoes();
        Mockito.verifyNoMoreInteractions(service);
    }

    @DisplayName("Deve retornar uma lista vazia quando não há internações")
    @Test
    void shouldReturnEmptyListWhenThereAreNoInternacoes()
    {
        Mockito.when(service.findAllInternacoes()).thenReturn(List.of());

        ResponseEntity<List<InternacaoResponseDto>> response = controller.findAll();

        assertAll(
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> assertNotNull(response.getBody()),
                () -> assertTrue(response.getBody().isEmpty())
        );

        Mockito.verify(service).findAllInternacoes();
        Mockito.verifyNoMoreInteractions(service);
    }

    // Testes findById

    @DisplayName("Deve buscar internação por ID com sucesso")
    @Test
    void shouldFindInternacaoByIdSuccessfully()
    {
        Acolhido acolhido = AcolhidoTestBuilder.newAcolhido().setId(1L).setNome("Maria Silva").build();
        Convenio convenio = new ConvenioTestBuilder().setId(1L).setDescricao("Convênio particular").build();
        LocalDate dataSaida = LocalDate.of(2026, 9, 10);
        Internacao internacao = InternacaoTestBuilder.newInternacao().setId(1L).setAcolhido(acolhido).setConvenio(convenio).setDataSaida(dataSaida).setAtivo(false).setAlta(AltaTypes.CONCLUSAO).build();

        Mockito.when(service.findInternacaoById(1L)).thenReturn(internacao);

        ResponseEntity<InternacaoResponseDto> response = controller.findById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        InternacaoResponseDto responseBody = response.getBody();

        assertAll(
                () -> assertEquals(internacao.getId(), responseBody.id()),
                () -> assertEquals(internacao.getDataEntrada(), responseBody.dataEntrada()),
                () -> assertEquals(internacao.getDataSaidaPrevista(), responseBody.dataSaidaPrevista()),
                () -> assertEquals(internacao.getDataSaida(), responseBody.dataSaida()),
                () -> assertEquals(internacao.getEtapaTratamento(), responseBody.etapaTratamento()),
                () -> assertEquals(internacao.getValorMensalidade(), responseBody.valorMensalidade()),
                () -> assertEquals(internacao.getAtivo(), responseBody.ativo()),
                () -> assertEquals(internacao.getAlta(), responseBody.alta()),
                () -> assertNotNull(responseBody.acolhido()),
                () -> assertEquals(acolhido.getId(), responseBody.acolhido().id()),
                () -> assertEquals(acolhido.getNome(), responseBody.acolhido().nome()),
                () -> assertNotNull(responseBody.convenio()),
                () -> assertEquals(convenio.getId(), responseBody.convenio().id()),
                () -> assertEquals(convenio.getDescricao(), responseBody.convenio().descricao())
        );

        Mockito.verify(service).findInternacaoById(1L);
        Mockito.verifyNoMoreInteractions(service);
    }

    // Testes findInternacaoByAcolhidoId

    @DisplayName("Deve buscar internações pelo ID do acolhido com sucesso")
    @Test
    void shouldFindInternacoesByAcolhidoIdSuccessfully()
    {
        Long acolhidoId = 1L;
        Acolhido acolhido = AcolhidoTestBuilder.newAcolhido().setId(acolhidoId).setNome("Maria Silva").build();
        Convenio primeiroConvenio = new ConvenioTestBuilder().setId(1L).setDescricao("Convênio particular").build();
        Convenio segundoConvenio = new ConvenioTestBuilder().setId(2L).setDescricao("Convênio municipal").build();
        Internacao primeiraInternacao = InternacaoTestBuilder.newInternacao().setId(1L).setAcolhido(acolhido).setConvenio(primeiroConvenio).build();
        Internacao segundaInternacao = InternacaoTestBuilder.newInternacao().setId(2L).setAcolhido(acolhido).setConvenio(segundoConvenio).build();

        Mockito.when(service.findInternacoesByAcolhidoId(acolhidoId)).thenReturn(List.of(primeiraInternacao, segundaInternacao));

        ResponseEntity<List<InternacaoResponseDto>> response = controller.findInternacaoByAcolhidoId(acolhidoId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());

        InternacaoResponseDto primeiraResponse = response.getBody().getFirst();
        InternacaoResponseDto segundaResponse = response.getBody().get(1);

        assertAll(
                () -> assertEquals(primeiraInternacao.getId(), primeiraResponse.id()),
                () -> assertEquals(acolhidoId, primeiraResponse.acolhido().id()),
                () -> assertEquals(primeiroConvenio.getId(), primeiraResponse.convenio().id()),
                () -> assertEquals(segundaInternacao.getId(), segundaResponse.id()),
                () -> assertEquals(acolhidoId, segundaResponse.acolhido().id()),
                () -> assertEquals(segundoConvenio.getId(), segundaResponse.convenio().id())
        );

        Mockito.verify(service).findInternacoesByAcolhidoId(acolhidoId);
        Mockito.verifyNoMoreInteractions(service);
    }

    @DisplayName("Deve retornar uma lista vazia quando o acolhido não tem internações")
    @Test
    void shouldReturnEmptyListWhenAcolhidoHasNoInternacoes()
    {
        Long acolhidoId = 1L;

        Mockito.when(service.findInternacoesByAcolhidoId(acolhidoId)).thenReturn(List.of());

        ResponseEntity<List<InternacaoResponseDto>> response = controller.findInternacaoByAcolhidoId(acolhidoId);

        assertAll(
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> assertNotNull(response.getBody()),
                () -> assertTrue(response.getBody().isEmpty())
        );

        Mockito.verify(service).findInternacoesByAcolhidoId(acolhidoId);
        Mockito.verifyNoMoreInteractions(service);
    }

    // Testes findInternacaoByConvenioId

    @DisplayName("Deve buscar internações pelo ID do convênio com sucesso")
    @Test
    void shouldFindInternacoesByConvenioIdSuccessfully()
    {
        Long convenioId = 1L;
        Convenio convenio = new ConvenioTestBuilder().setId(convenioId).setDescricao("Convênio particular").build();
        Acolhido primeiroAcolhido = AcolhidoTestBuilder.newAcolhido().setId(1L).setNome("Maria Silva").build();
        Acolhido segundoAcolhido = AcolhidoTestBuilder.newAcolhido().setId(2L).setNome("João da Silva").build();
        Internacao primeiraInternacao = InternacaoTestBuilder.newInternacao().setId(1L).setAcolhido(primeiroAcolhido).setConvenio(convenio).build();
        Internacao segundaInternacao = InternacaoTestBuilder.newInternacao().setId(2L).setAcolhido(segundoAcolhido).setConvenio(convenio).build();

        Mockito.when(service.findInternacoesByConvenioId(convenioId)).thenReturn(List.of(primeiraInternacao, segundaInternacao));

        ResponseEntity<List<InternacaoResponseDto>> response = controller.findInternacaoByConvenioId(convenioId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());

        InternacaoResponseDto primeiraResponse = response.getBody().getFirst();
        InternacaoResponseDto segundaResponse = response.getBody().get(1);

        assertAll(
                () -> assertEquals(primeiraInternacao.getId(), primeiraResponse.id()),
                () -> assertEquals(convenioId, primeiraResponse.convenio().id()),
                () -> assertEquals(primeiroAcolhido.getId(), primeiraResponse.acolhido().id()),
                () -> assertEquals(segundaInternacao.getId(), segundaResponse.id()),
                () -> assertEquals(convenioId, segundaResponse.convenio().id()),
                () -> assertEquals(segundoAcolhido.getId(), segundaResponse.acolhido().id())
        );

        Mockito.verify(service).findInternacoesByConvenioId(convenioId);
        Mockito.verifyNoMoreInteractions(service);
    }

    @DisplayName("Deve retornar uma lista vazia quando o convênio não tem internações")
    @Test
    void shouldReturnEmptyListWhenConvenioHasNoInternacoes()
    {
        Long convenioId = 1L;

        Mockito.when(service.findInternacoesByConvenioId(convenioId)).thenReturn(List.of());

        ResponseEntity<List<InternacaoResponseDto>> response = controller.findInternacaoByConvenioId(convenioId);

        assertAll(
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> assertNotNull(response.getBody()),
                () -> assertTrue(response.getBody().isEmpty())
        );

        Mockito.verify(service).findInternacoesByConvenioId(convenioId);
        Mockito.verifyNoMoreInteractions(service);
    }

    // Testes createInternacao

    @DisplayName("Deve criar pago internação com sucesso")
    @Test
    void shouldCreatePaidInternacaoSuccessfully()
    {
        Long acolhidoId = 1L;
        Long convenioId = 1L;
        LocalDate dataEntrada = LocalDate.of(2026, 1, 10);
        BigDecimal valorMensalidade = new BigDecimal("1500.50");
        Acolhido acolhido = AcolhidoTestBuilder.newAcolhido().setId(acolhidoId).build();
        Convenio convenio = new ConvenioTestBuilder().setId(convenioId).setPagamento(true).build();
        InternacaoCreateRequestDto request = new InternacaoCreateRequestDto(acolhidoId, convenioId, dataEntrada, valorMensalidade, ArrivalType.ABORDAGEM, "Hospital Municipal");
        Internacao created = InternacaoTestBuilder.newInternacao().setId(10L).setAcolhido(acolhido).setConvenio(convenio).setDataEntrada(dataEntrada).setDataSaidaPrevista(dataEntrada.plusMonths(9)).setEtapaTratamento(TreatmentStage.EM_TRATAMENTO).setValorMensalidade(valorMensalidade).setArrivalType(request.arrivalType()).setEncaminhadoPor(request.encaminhadoPor()).build();

        Mockito.when(acolhidoService.findAcolhidoById(acolhidoId)).thenReturn(acolhido);
        Mockito.when(convenioService.findConvenioById(convenioId)).thenReturn(convenio);
        Mockito.when(service.createInternacao(Mockito.any(Internacao.class))).thenReturn(created);

        ResponseEntity<InternacaoResponseDto> response = controller.createInternacao(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(URI.create("http://localhost:8080/internacoes/10"), response.getHeaders().getLocation());
        assertNotNull(response.getBody());

        InternacaoResponseDto responseBody = response.getBody();

        assertAll(
                () -> assertEquals(created.getId(), responseBody.id()),
                () -> assertEquals(acolhidoId, responseBody.acolhido().id()),
                () -> assertEquals(convenioId, responseBody.convenio().id()),
                () -> assertEquals(dataEntrada, responseBody.dataEntrada()),
                () -> assertEquals(dataEntrada.plusMonths(9), responseBody.dataSaidaPrevista()),
                () -> assertEquals(TreatmentStage.EM_TRATAMENTO, responseBody.etapaTratamento()),
                () -> assertEquals(valorMensalidade, responseBody.valorMensalidade()),
                () -> assertEquals(ArrivalType.ABORDAGEM, responseBody.arrivalType()),
                () -> assertEquals("Hospital Municipal", responseBody.encaminhadoPor()),
                () -> assertTrue(responseBody.ativo()),
                () -> assertNull(responseBody.dataSaida()),
                () -> assertNull(responseBody.alta())
        );

        ArgumentCaptor<Internacao> captor = ArgumentCaptor.forClass(Internacao.class);

        Mockito.verify(acolhidoService).findAcolhidoById(acolhidoId);
        Mockito.verify(convenioService).findConvenioById(convenioId);
        Mockito.verify(service).createInternacao(captor.capture());

        Internacao enviadaAoService = captor.getValue();

        assertAll(
                () -> assertNull(enviadaAoService.getId()),
                () -> assertSame(acolhido, enviadaAoService.getAcolhido()),
                () -> assertSame(convenio, enviadaAoService.getConvenio()),
                () -> assertEquals(dataEntrada, enviadaAoService.getDataEntrada()),
                () -> assertEquals(dataEntrada.plusMonths(9), enviadaAoService.getDataSaidaPrevista()),
                () -> assertEquals(TreatmentStage.EM_TRATAMENTO, enviadaAoService.getEtapaTratamento()),
                () -> assertEquals(valorMensalidade, enviadaAoService.getValorMensalidade()),
                () -> assertEquals(ArrivalType.ABORDAGEM, enviadaAoService.getArrival()),
                () -> assertEquals("Hospital Municipal", enviadaAoService.getEncaminhadoPor()),
                () -> assertTrue(enviadaAoService.getAtivo()),
                () -> assertNull(enviadaAoService.getDataSaida()),
                () -> assertNull(enviadaAoService.getAlta())
        );

        Mockito.verifyNoMoreInteractions(service, acolhidoService, convenioService);
    }

    @DisplayName("Deve criar uma internação gratuita sem pagamento mensal")
    @Test
    void shouldCreateFreeInternacaoWithoutMonthlyPayment()
    {
        Long acolhidoId = 1L;
        Long convenioId = 2L;
        LocalDate dataEntrada = LocalDate.of(2026, 1, 10);
        Acolhido acolhido = AcolhidoTestBuilder.newAcolhido().setId(acolhidoId).build();
        Convenio convenio = new ConvenioTestBuilder().setId(convenioId).setPagamento(false).build();
        InternacaoCreateRequestDto request = new InternacaoCreateRequestDto(acolhidoId, convenioId, dataEntrada, null, ArrivalType.FAMILIA, "CRAS Centro");

        Internacao created = InternacaoTestBuilder.newInternacao().setId(11L).setAcolhido(acolhido).setConvenio(convenio).setDataEntrada(dataEntrada).setDataSaidaPrevista(dataEntrada.plusMonths(9)).setEtapaTratamento(TreatmentStage.EM_TRATAMENTO).setValorMensalidade(new BigDecimal("0.00")).setArrivalType(request.arrivalType()).setEncaminhadoPor(request.encaminhadoPor()).build();

        Mockito.when(acolhidoService.findAcolhidoById(acolhidoId)).thenReturn(acolhido);
        Mockito.when(convenioService.findConvenioById(convenioId)).thenReturn(convenio);
        Mockito.when(service.createInternacao(Mockito.any(Internacao.class))).thenReturn(created);

        ResponseEntity<InternacaoResponseDto> response = controller.createInternacao(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(URI.create("http://localhost:8080/internacoes/11"), response.getHeaders().getLocation());
        assertNotNull(response.getBody());
        assertAll(
                () -> assertEquals(new BigDecimal("0.00"), response.getBody().valorMensalidade()),
                () -> assertEquals(ArrivalType.FAMILIA, response.getBody().arrivalType()),
                () -> assertEquals("CRAS Centro", response.getBody().encaminhadoPor())
        );

        ArgumentCaptor<Internacao> captor = ArgumentCaptor.forClass(Internacao.class);

        Mockito.verify(acolhidoService).findAcolhidoById(acolhidoId);
        Mockito.verify(convenioService).findConvenioById(convenioId);
        Mockito.verify(service).createInternacao(captor.capture());

        Internacao enviadaAoService = captor.getValue();

        assertAll(
                () -> assertNull(enviadaAoService.getId()),
                () -> assertSame(acolhido, enviadaAoService.getAcolhido()),
                () -> assertSame(convenio, enviadaAoService.getConvenio()),
                () -> assertEquals(new BigDecimal("0.00"), enviadaAoService.getValorMensalidade()),
                () -> assertEquals(ArrivalType.FAMILIA, enviadaAoService.getArrival()),
                () -> assertEquals("CRAS Centro", enviadaAoService.getEncaminhadoPor()),
                () -> assertTrue(enviadaAoService.getAtivo()),
                () -> assertNull(enviadaAoService.getDataSaida()),
                () -> assertNull(enviadaAoService.getAlta())
        );

        Mockito.verifyNoMoreInteractions(service, acolhidoService, convenioService);
    }

    // Testes updateInternacao

    @DisplayName("Deve atualizar internação com sucesso")
    @Test
    void shouldUpdateInternacaoSuccessfully()
    {
        Long internacaoId = 1L;
        LocalDate dataEntrada = LocalDate.of(2026, 1, 10);
        LocalDate novaDataSaidaPrevista = LocalDate.of(2026, 12, 10);
        BigDecimal novoValorMensalidade = new BigDecimal("1500.50");
        Acolhido acolhido = AcolhidoTestBuilder.newAcolhido().setId(1L).build();
        Convenio convenio = new ConvenioTestBuilder().setId(1L).setPagamento(true).build();
        InternacaoUpdateRequestDto request = new InternacaoUpdateRequestDto(novaDataSaidaPrevista, novoValorMensalidade);
        Internacao updated = InternacaoTestBuilder.newInternacao().setId(internacaoId).setAcolhido(acolhido).setConvenio(convenio).setDataEntrada(dataEntrada).setDataSaidaPrevista(novaDataSaidaPrevista).setEtapaTratamento(TreatmentStage.EM_TRATAMENTO).setValorMensalidade(novoValorMensalidade).build();

        Mockito.when(service.updateInternacao(internacaoId, novaDataSaidaPrevista, novoValorMensalidade)).thenReturn(updated);

        ResponseEntity<InternacaoResponseDto> response = controller.updateInternacao(internacaoId, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        InternacaoResponseDto responseBody = response.getBody();

        assertAll(
                () -> assertEquals(internacaoId, responseBody.id()),
                () -> assertEquals(acolhido.getId(), responseBody.acolhido().id()),
                () -> assertEquals(convenio.getId(), responseBody.convenio().id()),
                () -> assertEquals(dataEntrada, responseBody.dataEntrada()),
                () -> assertEquals(novaDataSaidaPrevista, responseBody.dataSaidaPrevista()),
                () -> assertEquals(TreatmentStage.EM_TRATAMENTO, responseBody.etapaTratamento()),
                () -> assertEquals(novoValorMensalidade, responseBody.valorMensalidade()),
                () -> assertTrue(responseBody.ativo()),
                () -> assertNull(responseBody.dataSaida()),
                () -> assertNull(responseBody.alta())
        );

        Mockito.verify(service).updateInternacao(internacaoId, novaDataSaidaPrevista, novoValorMensalidade);

        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

    // Testes endInternacao

    @DisplayName("Deve encerrar internação com sucesso")
    @Test
    void shouldEndInternacaoSuccessfully()
    {
        Long internacaoId = 1L;
        LocalDate dataEntrada = LocalDate.now().minusMonths(2);
        LocalDate dataSaida = LocalDate.now();
        Acolhido acolhido = AcolhidoTestBuilder.newAcolhido().setId(1L).build();
        Convenio convenio = new ConvenioTestBuilder().setId(1L).build();
        InternacaoEndRequestDto request = new InternacaoEndRequestDto(AltaTypes.CONCLUSAO, dataSaida);
        Internacao ended = InternacaoTestBuilder.newInternacao().setId(internacaoId).setAcolhido(acolhido).setConvenio(convenio).setDataEntrada(dataEntrada).setDataSaidaPrevista(dataEntrada.plusMonths(9)).setDataSaida(dataSaida).setAtivo(false).setAlta(AltaTypes.CONCLUSAO).build();

        Mockito.when(service.endInternacaoById(internacaoId, AltaTypes.CONCLUSAO, dataSaida)).thenReturn(ended);

        ResponseEntity<InternacaoResponseDto> response = controller.endInternacao(internacaoId, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        InternacaoResponseDto responseBody = response.getBody();

        assertAll(
                () -> assertEquals(internacaoId, responseBody.id()),
                () -> assertEquals(acolhido.getId(), responseBody.acolhido().id()),
                () -> assertEquals(convenio.getId(), responseBody.convenio().id()),
                () -> assertEquals(dataEntrada, responseBody.dataEntrada()),
                () -> assertEquals(dataEntrada.plusMonths(9), responseBody.dataSaidaPrevista()),
                () -> assertEquals(dataSaida, responseBody.dataSaida()),
                () -> assertEquals(AltaTypes.CONCLUSAO, responseBody.alta()),
                () -> assertFalse(responseBody.ativo())
        );

        Mockito.verify(service).endInternacaoById(internacaoId, AltaTypes.CONCLUSAO, dataSaida);

        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

// Testes deleteInternacao

    @DisplayName("Deve excluir internação com sucesso")
    @Test
    void shouldDeleteInternacaoSuccessfully()
    {
        Long internacaoId = 1L;

        ResponseEntity<Void> response = controller.deleteInternacao(internacaoId);

        assertAll(
                () -> assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode()),
                () -> assertNull(response.getBody())
        );

        Mockito.verify(service).deleteInternacaoById(internacaoId);
        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

    // Testes countInternacoesAtivasByConvenio

    @DisplayName("Deve contar ativo internações por convênio com sucesso")
    @Test
    void shouldCountActiveInternacoesByConvenioSuccessfully()
    {
        Long convenioId = 2L;

        Mockito.when(service.countInternacoesAtivasByConvenio(convenioId)).thenReturn(5L);

        ResponseEntity<Long> response = controller.countInternacoesAtivasByConvenio(convenioId);

        assertAll(
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> assertEquals(Long.valueOf(5L), response.getBody())
        );

        Mockito.verify(service).countInternacoesAtivasByConvenio(convenioId);
        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

    @DisplayName("Deve retornar zero quando o convênio não tiver internações ativas")
    @Test
    void shouldReturnZeroWhenConvenioHasNoActiveInternacoes()
    {
        Long convenioId = 1L;

        Mockito.when(service.countInternacoesAtivasByConvenio(convenioId)).thenReturn(0L);

        ResponseEntity<Long> response = controller.countInternacoesAtivasByConvenio(convenioId);

        assertAll(
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> assertEquals(Long.valueOf(0L), response.getBody())
        );

        Mockito.verify(service).countInternacoesAtivasByConvenio(convenioId);
        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

    // Testes countTotalInternacao

    @DisplayName("Deve retornar a quantidade total de internações")
    @ParameterizedTest
    @ValueSource(longs = {0L, 5L})
    void shouldReturnTotalInternacaoCountSuccessfully(long total)
    {
        Mockito.when(service.countTotalInternacao()).thenReturn(total);

        ResponseEntity<Long> response = controller.countTotalInternacao();

        assertAll(
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> assertEquals(Long.valueOf(total), response.getBody())
        );

        Mockito.verify(service).countTotalInternacao();
        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

    @DisplayName("Deve retornar a quantidade de internações ativas")
    @ParameterizedTest
    @ValueSource(longs = {0L, 5L})
    void shouldReturnActiveInternacaoCountSuccessfully(long total)
    {
        Mockito.when(service.countTotalInternacaoAtiva()).thenReturn(total);

        ResponseEntity<Long> response = controller.countTotalInternacaoAtivo();

        assertAll(
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> assertEquals(Long.valueOf(total), response.getBody())
        );

        Mockito.verify(service).countTotalInternacaoAtiva();
        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

    @DisplayName("Deve retornar a quantidade de internações por etapa de tratamento")
    @ParameterizedTest
    @EnumSource(TreatmentStage.class)
    void shouldReturnActiveInternacaoCountByTreatmentStageSuccessfully(TreatmentStage stage)
    {
        Mockito.when(service.countTotalIntenacoesByTreatmentStage(stage)).thenReturn(5L);

        ResponseEntity<Long> response = controller.countInternacoesByTreatmentStage(stage);

        assertAll(
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> assertEquals(Long.valueOf(5L), response.getBody())
        );

        Mockito.verify(service).countTotalIntenacoesByTreatmentStage(stage);
        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

    @DisplayName("Deve retornar o relatório mensal de entradas e saídas de internações")
    @Test
    void shouldReturnMonthlyMovementReportSuccessfully()
    {
        LocalDate inicio = LocalDate.of(2025, 12, 10);
        LocalDate fim = LocalDate.of(2026, 2, 20);
        List<InternacaoMonthlyMovement> report = List.of(
                new InternacaoMonthlyMovement(2025, 12, 3L, 0L),
                new InternacaoMonthlyMovement(2026, 1, 0L, 1L),
                new InternacaoMonthlyMovement(2026, 2, 2L, 4L)
        );
        Mockito.when(service.findReportMonthlyMovement(inicio, fim)).thenReturn(report);

        ResponseEntity<List<InternacaoMonthlyMovement>> response = controller.findReportMonthlyMovement(inicio, fim);

        assertAll(
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> assertEquals(report, response.getBody())
        );

        Mockito.verify(service).findReportMonthlyMovement(inicio, fim);
        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

    @DisplayName("Deve retornar o relatório mensal vazio quando não há movimentações")
    @Test
    void shouldReturnEmptyMonthlyMovementReportSuccessfully()
    {
        LocalDate inicio = LocalDate.of(2026, 1, 1);
        LocalDate fim = LocalDate.of(2026, 1, 31);
        Mockito.when(service.findReportMonthlyMovement(inicio, fim)).thenReturn(List.of());

        ResponseEntity<List<InternacaoMonthlyMovement>> response = controller.findReportMonthlyMovement(inicio, fim);

        assertAll(
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> assertEquals(List.of(), response.getBody())
        );

        Mockito.verify(service).findReportMonthlyMovement(inicio, fim);
        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

    // Testes findRelatorioInternacoesAtivasPorConvenio

    @DisplayName("Deve buscar ativo internações relatório por convênio com sucesso")
    @Test
    void shouldFindActiveInternacoesReportByConvenioSuccessfully()
    {
        List<InternacoesAtivasByConvenio> relatorio = List.of(new InternacoesAtivasByConvenio(1L, "Social", 12L), new InternacoesAtivasByConvenio(2L, "Particular", 0L)
        );

        Mockito.when(service.findRelatorioInternacoesAtivasPorConvenio()).thenReturn(relatorio);

        ResponseEntity<List<InternacoesAtivasByConvenioDto>> response = controller.findRelatorioInternacoesAtivasPorConvenio();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        List<InternacoesAtivasByConvenioDto> esperado = List.of(
                new InternacoesAtivasByConvenioDto(1L, "Social", 12L),
                new InternacoesAtivasByConvenioDto(2L, "Particular", 0L)
        );

        assertEquals(esperado, response.getBody());

        Mockito.verify(service).findRelatorioInternacoesAtivasPorConvenio();
        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

    @DisplayName("Deve retornar uma lista vazia quando o relatório não tiver convênios")
    @Test
    void shouldReturnEmptyListWhenReportHasNoConvenios()
    {
        Mockito.when(service.findRelatorioInternacoesAtivasPorConvenio()).thenReturn(List.of());

        ResponseEntity<List<InternacoesAtivasByConvenioDto>> response = controller.findRelatorioInternacoesAtivasPorConvenio();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());

        Mockito.verify(service).findRelatorioInternacoesAtivasPorConvenio();
        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

    // Testes findRelatorioTreatmentStageByConvenio

    @DisplayName("Deve buscar tratamento etapa relatório por convênio com sucesso")
    @Test
    void shouldFindTreatmentStageReportByConvenioSuccessfully()
    {
        List<TreatmentStageByConvenio> relatorio = List.of(
                new TreatmentStageByConvenio(1L, "Social", 8L, 3L, 1L, 12L, 24L),
                new TreatmentStageByConvenio(2L, "Particular", 0L, 0L, 0L, 0L, 0L)
        );

        Mockito.when(service.findRelatorioSituacaoInternacoesPorConvenio()).thenReturn(relatorio);

        ResponseEntity<List<TreatmentStageByConvenioDto>> response = controller.findRelatorioTreatmentStageByConvenio();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        List<TreatmentStageByConvenioDto> esperado = List.of(
                new TreatmentStageByConvenioDto(1L, "Social", 8L, 3L, 1L, 12L, 24L), new TreatmentStageByConvenioDto(2L, "Particular", 0L, 0L, 0L, 0L, 0L)
        );

        assertEquals(esperado, response.getBody());

        Mockito.verify(service).findRelatorioSituacaoInternacoesPorConvenio();
        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

    @DisplayName("Deve retornar uma lista vazia quando o relatório por etapa não tiver convênios")
    @Test
    void shouldReturnEmptyListWhenTreatmentStageReportHasNoConvenios()
    {
        Mockito.when(service.findRelatorioSituacaoInternacoesPorConvenio()).thenReturn(List.of());

        ResponseEntity<List<TreatmentStageByConvenioDto>> response = controller.findRelatorioTreatmentStageByConvenio();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());

        Mockito.verify(service).findRelatorioSituacaoInternacoesPorConvenio();
        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

    // Testes findInternacaoByAcolhidoName

    @DisplayName("Deve buscar internações pelo nome do acolhido e retornar os metadados da página")
    @Test
    void shouldFindInternacoesByAcolhidoNameAndReturnPageMetadata()
    {
        String nome = "Maria";
        Pageable pageable = PageRequest.of(1, 2);
        Acolhido primeiroAcolhido = AcolhidoTestBuilder.newAcolhido().setId(1L).setNome("Maria Silva").build();
        Acolhido segundoAcolhido = AcolhidoTestBuilder.newAcolhido().setId(2L).setNome("Maria Souza").build();
        Convenio convenio = new ConvenioTestBuilder().setId(1L).setDescricao("Convênio particular").build();
        Internacao primeira = InternacaoTestBuilder.newInternacao().setId(10L).setAcolhido(primeiroAcolhido).setConvenio(convenio).build();
        Internacao segunda = InternacaoTestBuilder.newInternacao().setId(11L).setAcolhido(segundoAcolhido).setConvenio(convenio).build();
        Page<Internacao> resultado = new PageImpl<>(List.of(primeira, segunda), pageable, 5);

        Mockito.when(service.findInternacaoByAcolhidoName(nome, pageable)).thenReturn(resultado);

        ResponseEntity<PageResponseDto<InternacaoResponseDto>> response = controller.findInternacaoByAcolhidoName(nome, pageable);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        PageResponseDto<InternacaoResponseDto> body = response.getBody();

        assertAll(
                () -> assertEquals(2, body.content().size()),
                () -> assertEquals(10L, body.content().get(0).id()),
                () -> assertEquals(11L, body.content().get(1).id()),
                () -> assertEquals(1, body.page()),
                () -> assertEquals(2, body.size()),
                () -> assertEquals(5, body.totalElements()),
                () -> assertEquals(3, body.totalPages()),
                () -> assertFalse(body.first()),
                () -> assertFalse(body.last())
        );

        Mockito.verify(service).findInternacaoByAcolhidoName(nome, pageable);
        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

    @DisplayName("Deve retornar uma página vazia quando nenhuma internação corresponder ao nome do acolhido")
    @Test
    void shouldReturnEmptyPageWhenNoInternacoesMatchAcolhidoName()
    {
        String nome = "Nome inexistente";
        Pageable pageable = PageRequest.of(0, 10);
        Page<Internacao> resultado = new PageImpl<>(List.of(), pageable, 0);

        Mockito.when(service.findInternacaoByAcolhidoName(nome, pageable)).thenReturn(resultado);

        ResponseEntity<PageResponseDto<InternacaoResponseDto>> response = controller.findInternacaoByAcolhidoName(nome, pageable);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        PageResponseDto<InternacaoResponseDto> body = response.getBody();

        assertAll(
                () -> assertTrue(body.content().isEmpty()),
                () -> assertEquals(0, body.page()),
                () -> assertEquals(10, body.size()),
                () -> assertEquals(0, body.totalElements()),
                () -> assertEquals(0, body.totalPages()),
                () -> assertTrue(body.first()),
                () -> assertTrue(body.last())
        );

        Mockito.verify(service).findInternacaoByAcolhidoName(nome, pageable);
        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

    // Testes findInternacaoByAcolhidoCpf

    @DisplayName("Deve buscar internações pelo CPF do acolhido e retornar os metadados da página")
    @Test
    void shouldFindInternacoesByAcolhidoCpfAndReturnPageMetadata()
    {
        String cpf = "390.533";
        Pageable pageable = PageRequest.of(1, 2);
        Acolhido primeiroAcolhido = AcolhidoTestBuilder.newAcolhido().setId(1L).setNome("Gabriel Santos").build();
        Acolhido segundoAcolhido = AcolhidoTestBuilder.newAcolhido().setId(2L).setNome("Juliana Oliveira").build();
        Convenio convenio = new ConvenioTestBuilder().setId(1L).setDescricao("Convênio particular").build();
        Internacao primeira = InternacaoTestBuilder.newInternacao().setId(10L).setAcolhido(primeiroAcolhido).setConvenio(convenio).build();
        Internacao segunda = InternacaoTestBuilder.newInternacao().setId(11L).setAcolhido(segundoAcolhido).setConvenio(convenio).build();
        Page<Internacao> resultado = new PageImpl<>(List.of(primeira, segunda), pageable, 5);

        Mockito.when(service.findInternacaoByAcolhidoCpf(cpf, pageable)).thenReturn(resultado);

        ResponseEntity<PageResponseDto<InternacaoResponseDto>> response = controller.findInternacaoByAcolhidoCpf(cpf, pageable);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        PageResponseDto<InternacaoResponseDto> body = response.getBody();

        assertAll(
                () -> assertEquals(2, body.content().size()),
                () -> assertEquals(10L, body.content().get(0).id()),
                () -> assertEquals(11L, body.content().get(1).id()),
                () -> assertEquals(1, body.page()),
                () -> assertEquals(2, body.size()),
                () -> assertEquals(5, body.totalElements()),
                () -> assertEquals(3, body.totalPages()),
                () -> assertFalse(body.first()),
                () -> assertFalse(body.last())
        );

        Mockito.verify(service).findInternacaoByAcolhidoCpf(cpf, pageable);
        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

    @DisplayName("Deve retornar uma página vazia quando nenhuma internação corresponder ao CPF do acolhido")
    @Test
    void shouldReturnEmptyPageWhenNoInternacoesMatchAcolhidoCpf()
    {
        String cpf = "000000";
        Pageable pageable = PageRequest.of(0, 10);
        Page<Internacao> resultado = new PageImpl<>(List.of(), pageable, 0);

        Mockito.when(service.findInternacaoByAcolhidoCpf(cpf, pageable)).thenReturn(resultado);

        ResponseEntity<PageResponseDto<InternacaoResponseDto>> response = controller.findInternacaoByAcolhidoCpf(cpf, pageable);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        PageResponseDto<InternacaoResponseDto> body = response.getBody();

        assertAll(
                () -> assertTrue(body.content().isEmpty()),
                () -> assertEquals(0, body.page()),
                () -> assertEquals(10, body.size()),
                () -> assertEquals(0, body.totalElements()),
                () -> assertEquals(0, body.totalPages()),
                () -> assertTrue(body.first()),
                () -> assertTrue(body.last())
        );

        Mockito.verify(service).findInternacaoByAcolhidoCpf(cpf, pageable);
        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

    // Testes findInternacaoByTreatmentStage

    @DisplayName("Deve buscar internações pela etapa do tratamento e retornar os metadados da página")
    @Test
    void shouldFindInternacoesByTreatmentStageAndReturnPageMetadata()
    {
        TreatmentStage stage = TreatmentStage.PROXIMO_ALTA;
        Pageable pageable = PageRequest.of(1, 2);
        Acolhido primeiroAcolhido = AcolhidoTestBuilder.newAcolhido().setId(1L).setNome("Gabriel Santos").build();
        Acolhido segundoAcolhido = AcolhidoTestBuilder.newAcolhido().setId(2L).setNome("Juliana Oliveira").build();
        Convenio convenio = new ConvenioTestBuilder().setId(1L).setDescricao("Convênio particular").build();
        Internacao primeira = InternacaoTestBuilder.newInternacao().setId(10L).setAcolhido(primeiroAcolhido).setConvenio(convenio).setEtapaTratamento(stage).build();
        Internacao segunda = InternacaoTestBuilder.newInternacao().setId(11L).setAcolhido(segundoAcolhido).setConvenio(convenio).setEtapaTratamento(stage).build();
        Page<Internacao> resultado = new PageImpl<>(List.of(primeira, segunda), pageable, 5);

        Mockito.when(service.findInternacaoByTreatmentStage(stage, pageable)).thenReturn(resultado);

        ResponseEntity<PageResponseDto<InternacaoResponseDto>> response = controller.findInternacaoByTreatmentStage(stage, pageable);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        PageResponseDto<InternacaoResponseDto> body = response.getBody();

        assertAll(
                () -> assertEquals(2, body.content().size()),
                () -> assertEquals(10L, body.content().get(0).id()),
                () -> assertEquals(11L, body.content().get(1).id()),
                () -> assertEquals(TreatmentStage.PROXIMO_ALTA, body.content().get(0).etapaTratamento()),
                () -> assertEquals(TreatmentStage.PROXIMO_ALTA, body.content().get(1).etapaTratamento()),
                () -> assertEquals(1, body.page()),
                () -> assertEquals(2, body.size()),
                () -> assertEquals(5, body.totalElements()),
                () -> assertEquals(3, body.totalPages()),
                () -> assertFalse(body.first()),
                () -> assertFalse(body.last())
        );

        Mockito.verify(service).findInternacaoByTreatmentStage(stage, pageable);
        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

    @DisplayName("Deve retornar uma página vazia quando nenhuma internação corresponder à etapa do tratamento")
    @Test
    void shouldReturnEmptyPageWhenNoInternacoesMatchTreatmentStage()
    {
        TreatmentStage stage = TreatmentStage.ALTA_CONCEDIDA;
        Pageable pageable = PageRequest.of(0, 10);
        Page<Internacao> resultado = new PageImpl<>(List.of(), pageable, 0);

        Mockito.when(service.findInternacaoByTreatmentStage(stage, pageable)).thenReturn(resultado);

        ResponseEntity<PageResponseDto<InternacaoResponseDto>> response = controller.findInternacaoByTreatmentStage(stage, pageable);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        PageResponseDto<InternacaoResponseDto> body = response.getBody();

        assertAll(
                () -> assertTrue(body.content().isEmpty()),
                () -> assertEquals(0, body.page()),
                () -> assertEquals(10, body.size()),
                () -> assertEquals(0, body.totalElements()),
                () -> assertEquals(0, body.totalPages()),
                () -> assertTrue(body.first()),
                () -> assertTrue(body.last())
        );

        Mockito.verify(service).findInternacaoByTreatmentStage(stage, pageable);
        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

    // Testes findInternacaoByDataEntrada

    @DisplayName("Deve buscar internações pelo intervalo de datas de entrada e retornar os metadados da página")
    @Test
    void shouldFindInternacoesByDataEntradaRangeAndReturnPageMetadata()
    {
        LocalDate inicio = LocalDate.of(2026, 1, 1);
        LocalDate fim = LocalDate.of(2026, 3, 31);
        Pageable pageable = PageRequest.of(1, 2);
        Acolhido primeiroAcolhido = AcolhidoTestBuilder.newAcolhido().setId(1L).setNome("Gabriel Santos").build();
        Acolhido segundoAcolhido = AcolhidoTestBuilder.newAcolhido().setId(2L).setNome("Juliana Oliveira").build();
        Convenio convenio = new ConvenioTestBuilder().setId(1L).setDescricao("Convênio particular").build();
        Internacao primeira = InternacaoTestBuilder.newInternacao().setId(10L).setAcolhido(primeiroAcolhido).setConvenio(convenio).setDataEntrada(LocalDate.of(2026, 1, 15)).build();
        Internacao segunda = InternacaoTestBuilder.newInternacao().setId(11L).setAcolhido(segundoAcolhido).setConvenio(convenio).setDataEntrada(LocalDate.of(2026, 3, 15)).build();
        Page<Internacao> resultado = new PageImpl<>(List.of(primeira, segunda), pageable, 5);

        Mockito.when(service.findInternacaoByDataEntrada(inicio, fim, pageable)).thenReturn(resultado);

        ResponseEntity<PageResponseDto<InternacaoResponseDto>> response = controller.findInternacaoByDataEntrada(inicio, fim, pageable);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        PageResponseDto<InternacaoResponseDto> body = response.getBody();

        assertAll(
                () -> assertEquals(2, body.content().size()),
                () -> assertEquals(10L, body.content().get(0).id()),
                () -> assertEquals(11L, body.content().get(1).id()),
                () -> assertEquals(LocalDate.of(2026, 1, 15), body.content().get(0).dataEntrada()),
                () -> assertEquals(LocalDate.of(2026, 3, 15), body.content().get(1).dataEntrada()),
                () -> assertEquals(1, body.page()),
                () -> assertEquals(2, body.size()),
                () -> assertEquals(5, body.totalElements()),
                () -> assertEquals(3, body.totalPages()),
                () -> assertFalse(body.first()),
                () -> assertFalse(body.last())
        );

        Mockito.verify(service).findInternacaoByDataEntrada(inicio, fim, pageable);
        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

    @DisplayName("Deve retornar uma página vazia quando nenhuma internação corresponder ao intervalo de datas de entrada")
    @Test
    void shouldReturnEmptyPageWhenNoInternacoesMatchDataEntradaRange()
    {
        LocalDate inicio = LocalDate.of(2026, 1, 1);
        LocalDate fim = LocalDate.of(2026, 3, 31);
        Pageable pageable = PageRequest.of(0, 10);
        Page<Internacao> resultado = new PageImpl<>(List.of(), pageable, 0);

        Mockito.when(service.findInternacaoByDataEntrada(inicio, fim, pageable)).thenReturn(resultado);

        ResponseEntity<PageResponseDto<InternacaoResponseDto>> response = controller.findInternacaoByDataEntrada(inicio, fim, pageable);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        PageResponseDto<InternacaoResponseDto> body = response.getBody();

        assertAll(
                () -> assertTrue(body.content().isEmpty()),
                () -> assertEquals(0, body.page()),
                () -> assertEquals(10, body.size()),
                () -> assertEquals(0, body.totalElements()),
                () -> assertEquals(0, body.totalPages()),
                () -> assertTrue(body.first()),
                () -> assertTrue(body.last())
        );

        Mockito.verify(service).findInternacaoByDataEntrada(inicio, fim, pageable);
        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

    // Testes findInternacoesPaginadas

    @DisplayName("Deve buscar internações paginadas encaminhando os filtros e retornando metadados")
    @Test
    void shouldFindInternacoesPaginatedWithFiltersAndPageMetadata()
    {
        String termo = "Maria";
        Long convenioId = 2L;
        TreatmentStage stage = TreatmentStage.PROXIMO_ALTA;
        LocalDate dataInicio = LocalDate.of(2026, 1, 1);
        LocalDate dataFim = LocalDate.of(2026, 12, 31);
        Pageable pageable = PageRequest.of(1, 2);

        Acolhido primeiroAcolhido = AcolhidoTestBuilder.newAcolhido()
                .setId(1L)
                .setNome("Maria Silva")
                .build();
        Acolhido segundoAcolhido = AcolhidoTestBuilder.newAcolhido()
                .setId(2L)
                .setNome("Maria Souza")
                .build();
        Convenio convenio = new ConvenioTestBuilder()
                .setId(convenioId)
                .setDescricao("Convênio municipal")
                .build();
        Internacao primeira = InternacaoTestBuilder.newInternacao()
                .setId(10L)
                .setAcolhido(primeiroAcolhido)
                .setConvenio(convenio)
                .setEtapaTratamento(stage)
                .setDataEntrada(LocalDate.of(2026, 2, 10))
                .build();
        Internacao segunda = InternacaoTestBuilder.newInternacao()
                .setId(11L)
                .setAcolhido(segundoAcolhido)
                .setConvenio(convenio)
                .setEtapaTratamento(stage)
                .setDataEntrada(LocalDate.of(2026, 8, 20))
                .build();
        Page<Internacao> resultado = new PageImpl<>(List.of(primeira, segunda), pageable, 5);

        Mockito.when(service.findAllInternacoesWithSpecifications(
                termo, convenioId, stage, dataInicio, dataFim, pageable))
                .thenReturn(resultado);

        ResponseEntity<PageResponseDto<InternacaoResponseDto>> response = controller.findInternacoesPaginadas(
                termo, convenioId, stage, dataInicio, dataFim, pageable);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        PageResponseDto<InternacaoResponseDto> body = response.getBody();

        assertAll(
                () -> assertEquals(2, body.content().size()),
                () -> assertEquals(10L, body.content().get(0).id()),
                () -> assertEquals(11L, body.content().get(1).id()),
                () -> assertEquals("Maria Silva", body.content().get(0).acolhido().nome()),
                () -> assertEquals("Maria Souza", body.content().get(1).acolhido().nome()),
                () -> assertEquals(1, body.page()),
                () -> assertEquals(2, body.size()),
                () -> assertEquals(5, body.totalElements()),
                () -> assertEquals(3, body.totalPages()),
                () -> assertFalse(body.first()),
                () -> assertFalse(body.last())
        );

        Mockito.verify(service).findAllInternacoesWithSpecifications(
                termo, convenioId, stage, dataInicio, dataFim, pageable);
        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

    @DisplayName("Deve retornar página vazia quando não houver internações e nenhum filtro for informado")
    @Test
    void shouldReturnEmptyPageWithoutFiltersWhenSearchingInternacoes()
    {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Internacao> resultado = Page.empty(pageable);

        Mockito.when(service.findAllInternacoesWithSpecifications(
                null, null, null, null, null, pageable))
                .thenReturn(resultado);

        ResponseEntity<PageResponseDto<InternacaoResponseDto>> response = controller.findInternacoesPaginadas(
                null, null, null, null, null, pageable);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        PageResponseDto<InternacaoResponseDto> body = response.getBody();

        assertAll(
                () -> assertTrue(body.content().isEmpty()),
                () -> assertEquals(0, body.page()),
                () -> assertEquals(10, body.size()),
                () -> assertEquals(0, body.totalElements()),
                () -> assertEquals(0, body.totalPages()),
                () -> assertTrue(body.first()),
                () -> assertTrue(body.last())
        );

        Mockito.verify(service).findAllInternacoesWithSpecifications(
                null, null, null, null, null, pageable);
        Mockito.verifyNoMoreInteractions(service);
        Mockito.verifyNoInteractions(acolhidoService, convenioService);
    }

}
