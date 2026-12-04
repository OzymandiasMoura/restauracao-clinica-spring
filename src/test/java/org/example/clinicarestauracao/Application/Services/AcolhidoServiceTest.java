package org.example.clinicarestauracao.Application.Services;


import org.junit.jupiter.api.DisplayName;
import org.example.clinicarestauracao.Application.Exceptions.Acolhido.AcolhidoNotFoundException;
import org.example.clinicarestauracao.Application.Exceptions.Acolhido.AcolhidoWithInvalidInformationException;
import org.example.clinicarestauracao.Application.Interfaces.AcolhidoRepository;
import org.example.clinicarestauracao.Application.Interfaces.InternacaoRepository;
import org.example.clinicarestauracao.Application.Interfaces.ResponsavelRepository;
import org.example.clinicarestauracao.Builders.AcolhidoTestBuilder;
import org.example.clinicarestauracao.Builders.EnderecoTestBuilder;
import org.example.clinicarestauracao.Builders.ResponsavelTestBuilder;
import org.example.clinicarestauracao.Domain.Entities.Acolhido;
import org.example.clinicarestauracao.Domain.Entities.Responsavel;
import org.example.clinicarestauracao.Domain.Enums.EducationLevel;
import org.example.clinicarestauracao.Domain.Enums.Etnia;
import org.example.clinicarestauracao.Domain.ValueObjects.Endereco;
import org.example.clinicarestauracao.Infrastruct.Database.Audit.DatabaseAuditContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AcolhidoServiceTest
{
    @Mock
    private AcolhidoRepository repository;

    @Mock
    private InternacaoRepository internacaoRepository;

    @Mock
    private ResponsavelRepository responsavelRepository;

    @Mock
    private DatabaseAuditContext audit;

    @InjectMocks
    private AcolhidoService service;

    // Testes findAll

    @DisplayName("Deve buscar todos os acolhidos com sucesso")
    @Test
    void shouldFindAllAcolhidosSuccessfully()
    {
        Acolhido primeiroAcolhido = AcolhidoTestBuilder.newAcolhido().setId(1L).build();
        Acolhido segundoAcolhido = AcolhidoTestBuilder.newAcolhido().setId(2L).setNome("João da Silva").build();
        List<Acolhido> acolhidos = List.of(primeiroAcolhido, segundoAcolhido);

        Mockito.when(repository.findAll()).thenReturn(acolhidos);

        List<Acolhido> response = service.findAllAcolhidos();

        assertSame(acolhidos, response);
        assertEquals(2, response.size());
        assertSame(primeiroAcolhido, response.getFirst());
        assertSame(segundoAcolhido, response.get(1));

        Mockito.verify(repository).findAll();
    }

    @DisplayName("Deve retornar uma lista vazia quando não há acolhidos")
    @Test
    void shouldReturnEmptyListWhenThereAreNoAcolhidos()
    {
        List<Acolhido> acolhidos = List.of();

        Mockito.when(repository.findAll()).thenReturn(acolhidos);

        List<Acolhido> response = service.findAllAcolhidos();

        assertSame(acolhidos, response);
        assertTrue(response.isEmpty());

        Mockito.verify(repository).findAll();
    }

    //Testes findById

    @DisplayName("Deve buscar acolhido por ID com sucesso")
    @Test
    void shouldFindAcolhidoByIdSuccessfully()
    {
        Acolhido acolhido = AcolhidoTestBuilder.newAcolhido().build();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(acolhido));

        Acolhido response = service.findAcolhidoById(1L);

        assertSame(acolhido, response);

        Mockito.verify(repository).findById(1L);
    }

    @DisplayName("Deve lançar exceção quando o acolhido não for encontrado quando acolhido não existir")
    @Test
    void shouldThrowAcolhidoNotFoundExceptionWhenAcolhidoDoesNotExist()
    {
        Mockito.when(repository.findById(1L)).thenReturn(Optional.empty());

        AcolhidoNotFoundException exception = assertThrows(AcolhidoNotFoundException.class, () -> service.findAcolhidoById(1L));

        assertEquals("Acolhido não encontrado.", exception.getMessage());

        Mockito.verify(repository).findById(1L);
    }

    @DisplayName("Deve lançar exceção quando o acolhido não for encontrado quando o ID é inválido")
    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -1, -10})
    void shouldThrowAcolhidoNotFoundExceptionWhenIdIsInvalid(Long id)
    {
        AcolhidoNotFoundException exception = assertThrows(AcolhidoNotFoundException.class, () -> service.findAcolhidoById(id));

        assertEquals("Acolhido não encontrado.", exception.getMessage());

        Mockito.verifyNoInteractions(repository);
    }

    // Testes findByNome

    @DisplayName("Deve buscar acolhidos por nome parcial com sucesso")
    @Test
    void shouldFindAcolhidosByPartialNameSuccessfully()
    {
        Acolhido primeiroAcolhido = AcolhidoTestBuilder.newAcolhido().setNome("Maria Silva").build();
        Acolhido segundoAcolhido = AcolhidoTestBuilder.newAcolhido().setId(2L).setNome("Maria Souza").build();
        List<Acolhido> acolhidos = List.of(primeiroAcolhido, segundoAcolhido);

        Mockito.when(repository.findAcolhidoByNomeContainingIgnoreCase("maria")).thenReturn(acolhidos);

        List<Acolhido> response = service.findAcolhidoByNome("  maria  ");

        assertSame(acolhidos, response);
        assertEquals(2, response.size());

        Mockito.verify(repository).findAcolhidoByNomeContainingIgnoreCase("maria");
    }

    @DisplayName("Deve lançar exceção quando nenhum acolhido corresponder ao nome informado")
    @Test
    void shouldThrowAcolhidoNotFoundExceptionWhenNoAcolhidoMatchesName()
    {
        Mockito.when(repository.findAcolhidoByNomeContainingIgnoreCase("Maria")).thenReturn(List.of());

        AcolhidoNotFoundException exception = assertThrows(AcolhidoNotFoundException.class, () -> service.findAcolhidoByNome("Maria"));

        assertEquals("Acolhido não encontrado.", exception.getMessage());

        Mockito.verify(repository).findAcolhidoByNomeContainingIgnoreCase("Maria");
    }

    @DisplayName("Deve lançar exceção quando o acolhido não for encontrado quando o nome é inválido")
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "   ", "\t"})
    void shouldThrowAcolhidoNotFoundExceptionWhenNameIsInvalid(String nome)
    {
        AcolhidoNotFoundException exception = assertThrows(AcolhidoNotFoundException.class, () -> service.findAcolhidoByNome(nome));

        assertEquals("Acolhido não encontrado.", exception.getMessage());

        Mockito.verifyNoInteractions(repository);
    }

    // Testes findByEmail

    @DisplayName("Deve buscar acolhido por e-mail com sucesso")
    @Test
    void shouldFindAcolhidoByEmailSuccessfully()
    {
        Acolhido acolhido = AcolhidoTestBuilder.newAcolhido().build();

        Mockito.when(repository.findAcolhidoByEmail("maria@email.com")).thenReturn(Optional.of(acolhido));

        Acolhido response = service.findAcolhidoByEmail("  MARIA@EMAIL.COM  ");

        assertSame(acolhido, response);

        Mockito.verify(repository).findAcolhidoByEmail("maria@email.com");
    }

    @DisplayName("Deve lançar exceção quando o acolhido não for encontrado quando e-mail não existir")
    @Test
    void shouldThrowAcolhidoNotFoundExceptionWhenEmailDoesNotExist()
    {
        Mockito.when(repository.findAcolhidoByEmail("inexistente@email.com")).thenReturn(Optional.empty());

        AcolhidoNotFoundException exception = assertThrows(AcolhidoNotFoundException.class, () -> service.findAcolhidoByEmail("  INEXISTENTE@EMAIL.COM  "));

        assertEquals("Acolhido não encontrado.", exception.getMessage());

        Mockito.verify(repository).findAcolhidoByEmail("inexistente@email.com");
    }

    @DisplayName("Deve lançar exceção quando o acolhido não for encontrado quando e-mail é inválido")
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "   ", "\t"})
    void shouldThrowAcolhidoNotFoundExceptionWhenEmailIsInvalid(String email)
    {
        AcolhidoNotFoundException exception = assertThrows(AcolhidoNotFoundException.class, () -> service.findAcolhidoByEmail(email));

        assertEquals("Acolhido não encontrado.", exception.getMessage());

        Mockito.verifyNoInteractions(repository);
    }

    // Testes findByCpf

    @DisplayName("Deve buscar acolhido por CPF com sucesso")
    @Test
    void shouldFindAcolhidoByCpfSuccessfully()
    {
        Acolhido acolhido = AcolhidoTestBuilder.newAcolhido().build();

        Mockito.when(repository.findAcolhidoByCpf("52998224725")).thenReturn(Optional.of(acolhido));

        Acolhido response = service.findAcolhidoByCpf("  529.982.247-25  ");

        assertSame(acolhido, response);

        Mockito.verify(repository).findAcolhidoByCpf("52998224725");
    }

    @DisplayName("Deve lançar exceção quando o acolhido não for encontrado quando CPF não existir")
    @Test
    void shouldThrowAcolhidoNotFoundExceptionWhenCpfDoesNotExist()
    {
        Mockito.when(repository.findAcolhidoByCpf("11144477735")).thenReturn(Optional.empty());

        AcolhidoNotFoundException exception = assertThrows(AcolhidoNotFoundException.class, () -> service.findAcolhidoByCpf("111.444.777-35"));

        assertEquals("Acolhido não encontrado.", exception.getMessage());

        Mockito.verify(repository).findAcolhidoByCpf("11144477735");
    }

    @DisplayName("Deve lançar exceção quando o acolhido não for encontrado quando CPF é inválido")
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "\t", "...", "---", ". -"})
    void shouldThrowAcolhidoNotFoundExceptionWhenCpfIsInvalid(String cpf)
    {
        AcolhidoNotFoundException exception = assertThrows(AcolhidoNotFoundException.class, () -> service.findAcolhidoByCpf(cpf));

        assertEquals("Acolhido não encontrado.", exception.getMessage());

        Mockito.verifyNoInteractions(repository);
    }

    // Testes createAcolhido

    @DisplayName("Deve criar acolhido com sucesso")
    @Test
    void shouldCreateAcolhidoSuccessfully()
    {
        Acolhido receivedAcolhido = AcolhidoTestBuilder.newAcolhido().buildForCreate();
        Acolhido savedAcolhido = AcolhidoTestBuilder.newAcolhido().build();

        Mockito.when(repository.findAcolhidoByCpf(receivedAcolhido.getCpf())).thenReturn(Optional.empty());
        Mockito.when(repository.findAcolhidoByEmail(receivedAcolhido.getEmail())).thenReturn(Optional.empty());
        Mockito.when(repository.save(receivedAcolhido)).thenReturn(savedAcolhido);

        Acolhido response = service.createAcolhido(receivedAcolhido);

        assertSame(savedAcolhido, response);

        Mockito.verify(repository).findAcolhidoByCpf(receivedAcolhido.getCpf());
        Mockito.verify(repository).findAcolhidoByEmail(receivedAcolhido.getEmail());
        Mockito.verify(repository).save(receivedAcolhido);
    }

    @DisplayName("Deve criar acolhido com e-mail nulo sem consultar duplicidade de e-mail")
    @Test
    void shouldCreateAcolhidoWithNullEmailWithoutCheckingEmailDuplicates()
    {
        Acolhido receivedAcolhido = AcolhidoTestBuilder.newAcolhido()
                .setEmail(null)
                .buildForCreate();

        Mockito.when(repository.findAcolhidoByCpf(receivedAcolhido.getCpf())).thenReturn(Optional.empty());
        Mockito.when(repository.save(receivedAcolhido)).thenReturn(receivedAcolhido);

        Acolhido response = service.createAcolhido(receivedAcolhido);

        assertSame(receivedAcolhido, response);
        assertNull(response.getEmail());

        Mockito.verify(repository).findAcolhidoByCpf(receivedAcolhido.getCpf());
        Mockito.verify(repository, Mockito.never()).findAcolhidoByEmail(null);
        Mockito.verify(repository).save(receivedAcolhido);
    }

    @DisplayName("Deve rejeitar duplicado CPF quando criando acolhido")
    @Test
    void shouldRejectDuplicatedCpfWhenCreatingAcolhido()
    {
        Acolhido receivedAcolhido = AcolhidoTestBuilder.newAcolhido().buildForCreate();
        Acolhido existingAcolhido = AcolhidoTestBuilder.newAcolhido().build();

        Mockito.when(repository.findAcolhidoByCpf(receivedAcolhido.getCpf())).thenReturn(Optional.of(existingAcolhido));

        AcolhidoWithInvalidInformationException exception = assertThrows(AcolhidoWithInvalidInformationException.class, () -> service.createAcolhido(receivedAcolhido));

        assertEquals("CPF já cadastrado.", exception.getMessage());

        Mockito.verify(repository).findAcolhidoByCpf(receivedAcolhido.getCpf());
        Mockito.verify(repository, Mockito.never()).findAcolhidoByEmail(Mockito.anyString());
        Mockito.verify(repository, Mockito.never()).save(Mockito.any(Acolhido.class));
    }

    @DisplayName("Deve rejeitar duplicado e-mail quando criando acolhido")
    @Test
    void shouldRejectDuplicatedEmailWhenCreatingAcolhido()
    {
        Acolhido receivedAcolhido = AcolhidoTestBuilder.newAcolhido().buildForCreate();
        Acolhido existingAcolhido = AcolhidoTestBuilder.newAcolhido().build();

        Mockito.when(repository.findAcolhidoByCpf(receivedAcolhido.getCpf())).thenReturn(Optional.empty());
        Mockito.when(repository.findAcolhidoByEmail(receivedAcolhido.getEmail())).thenReturn(Optional.of(existingAcolhido));

        AcolhidoWithInvalidInformationException exception = assertThrows(AcolhidoWithInvalidInformationException.class, () -> service.createAcolhido(receivedAcolhido));

        assertEquals("Email já cadastrado.", exception.getMessage());

        Mockito.verify(repository).findAcolhidoByCpf(receivedAcolhido.getCpf());
        Mockito.verify(repository).findAcolhidoByEmail(receivedAcolhido.getEmail());
        Mockito.verify(repository, Mockito.never()).save(Mockito.any(Acolhido.class));
    }

    // Testes updateAcolhido

    @DisplayName("Deve atualizar acolhido com sucesso")
    @Test
    void shouldUpdateAcolhidoSuccessfully()
    {
        Responsavel responsavelAtual = ResponsavelTestBuilder.newResponsavel().setId(1L).build();
        Acolhido existingAcolhido = AcolhidoTestBuilder.newAcolhido().setResponsavel(responsavelAtual).build();
        Endereco updatedEndereco = EnderecoTestBuilder.newEndereco().setLogradouro("Avenida Paulista").setNumero(1000).setBairro("Bela Vista").setCidade("São Paulo").setEstado("SP").setCep("01310100").setComplemento("Sala 10").build();
        Acolhido receivedAcolhido = AcolhidoTestBuilder.newAcolhido()
                .setNome("Maria Atualizada")
                .setEmail("maria.atualizada@email.com")
                .setCpf("11144477735")
                .setEndereco(updatedEndereco)
                .setTelefone("1133334444")
                .setTelefone2("11999999999")
                .setDataNascimento(LocalDate.of(1990, 1, 10))
                .setEtnia(Etnia.PARDO)
                .setGenero("Feminino")
                .setOrientacaoSexual("Bissexual")
                .setResponsavel(responsavelAtual)
                .setGrauParentesco("Neta")
                .setNomeMae("Ana Souza")
                .setProfissao("médica")
                .setEducationLevel(EducationLevel.ENSINO_SUPERIOR_COMPLETO)
                .buildForCreate();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(existingAcolhido));
        Mockito.when(repository.findAcolhidoByCpf(receivedAcolhido.getCpf())).thenReturn(Optional.empty());
        Mockito.when(repository.findAcolhidoByEmail(receivedAcolhido.getEmail())).thenReturn(Optional.empty());
        Mockito.when(repository.save(existingAcolhido)).thenReturn(existingAcolhido);

        Acolhido response = service.updateAcolhido(1L, receivedAcolhido);

        assertSame(existingAcolhido, response);
        assertEquals(1L, response.getId());
        assertEquals("Maria Atualizada", response.getNome());
        assertEquals("maria.atualizada@email.com", response.getEmail());
        assertEquals("11144477735", response.getCpf());
        assertEquals("01310100", response.getEndereco().getCep());
        assertSame(updatedEndereco, response.getEndereco());
        assertEquals("1133334444", response.getTelefone());
        assertEquals("11999999999", response.getTelefone2());
        assertEquals(LocalDate.of(1990, 1, 10), response.getDataNascimento());
        assertEquals(Etnia.PARDO, response.getEtnia());
        assertEquals("Feminino", response.getGenero());
        assertEquals("Bissexual", response.getOrientacaoSexual());
        assertEquals("Neta", response.getGrauParentesco());
        assertEquals("Ana Souza", response.getNomeMae());
        assertEquals("médica", response.getProfissao());
        assertEquals(EducationLevel.ENSINO_SUPERIOR_COMPLETO, response.getEducationLevel());
        assertSame(responsavelAtual, response.getResponsavel());
        assertTrue(response.getAtivo());

        Mockito.verify(repository).findById(1L);
        Mockito.verify(repository).findAcolhidoByCpf(receivedAcolhido.getCpf());
        Mockito.verify(repository).findAcolhidoByEmail(receivedAcolhido.getEmail());
        Mockito.verify(repository, Mockito.never()).existsByResponsavelIdAndAtivoTrueAndIdNot(Mockito.anyLong(), Mockito.anyLong());
        Mockito.verify(repository).save(existingAcolhido);
        Mockito.verifyNoInteractions(responsavelRepository);
    }

    @DisplayName("Deve permitir trocar os telefones principal e secundário durante a atualização")
    @Test
    void shouldAllowSwappingTelefonesWhenUpdatingAcolhido()
    {
        Responsavel responsavel = ResponsavelTestBuilder.newResponsavel().setId(1L).build();
        Acolhido existingAcolhido = AcolhidoTestBuilder.newAcolhido()
                .setResponsavel(responsavel)
                .setTelefone("11999999999")
                .setTelefone2("1133334444")
                .build();
        Acolhido receivedAcolhido = AcolhidoTestBuilder.newAcolhido()
                .setResponsavel(responsavel)
                .setTelefone("1133334444")
                .setTelefone2("11999999999")
                .buildForCreate();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(existingAcolhido));
        Mockito.when(repository.findAcolhidoByCpf(receivedAcolhido.getCpf())).thenReturn(Optional.of(existingAcolhido));
        Mockito.when(repository.findAcolhidoByEmail(receivedAcolhido.getEmail())).thenReturn(Optional.of(existingAcolhido));
        Mockito.when(repository.save(existingAcolhido)).thenReturn(existingAcolhido);

        Acolhido response = service.updateAcolhido(1L, receivedAcolhido);

        assertAll(
                () -> assertSame(existingAcolhido, response),
                () -> assertEquals("1133334444", response.getTelefone()),
                () -> assertEquals("11999999999", response.getTelefone2())
        );

        Mockito.verify(repository).save(existingAcolhido);
        Mockito.verifyNoInteractions(responsavelRepository);
    }

    @DisplayName("Deve atualizar a moradia para situação de rua")
    @Test
    void shouldUpdateHousingStatusToLivingOnStreet()
    {
        Acolhido existingAcolhido = AcolhidoTestBuilder.newAcolhido().build();
        Acolhido receivedAcolhido = AcolhidoTestBuilder.newAcolhido()
                .setMoradorRua(true)
                .setEndereco(null)
                .setResponsavel(existingAcolhido.getResponsavel())
                .buildForCreate();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(existingAcolhido));
        Mockito.when(repository.findAcolhidoByCpf(receivedAcolhido.getCpf())).thenReturn(Optional.of(existingAcolhido));
        Mockito.when(repository.findAcolhidoByEmail(receivedAcolhido.getEmail())).thenReturn(Optional.of(existingAcolhido));
        Mockito.when(repository.save(existingAcolhido)).thenReturn(existingAcolhido);

        Acolhido response = service.updateAcolhido(1L, receivedAcolhido);

        assertAll(
                () -> assertTrue(response.getMoradorRua()),
                () -> assertNull(response.getEndereco()),
                () -> assertNull(response.getEndereco())
        );

        Mockito.verify(repository, Mockito.never()).existsByResponsavelIdAndAtivoTrueAndIdNot(Mockito.anyLong(), Mockito.anyLong());
        Mockito.verify(repository).save(existingAcolhido);
        Mockito.verifyNoInteractions(responsavelRepository);
    }

    @DisplayName("Deve atualizar acolhido com e-mail nulo sem consultar duplicidade de e-mail")
    @Test
    void shouldUpdateAcolhidoWithNullEmailWithoutCheckingEmailDuplicates()
    {
        Acolhido existingAcolhido = AcolhidoTestBuilder.newAcolhido().build();
        Acolhido receivedAcolhido = AcolhidoTestBuilder.newAcolhido()
                .setEmail(null)
                .setResponsavel(existingAcolhido.getResponsavel())
                .buildForCreate();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(existingAcolhido));
        Mockito.when(repository.findAcolhidoByCpf(receivedAcolhido.getCpf())).thenReturn(Optional.of(existingAcolhido));
        Mockito.when(repository.save(existingAcolhido)).thenReturn(existingAcolhido);

        Acolhido response = service.updateAcolhido(1L, receivedAcolhido);

        assertNull(response.getEmail());

        Mockito.verify(repository).findAcolhidoByCpf(receivedAcolhido.getCpf());
        Mockito.verify(repository, Mockito.never()).findAcolhidoByEmail(null);
        Mockito.verify(repository).save(existingAcolhido);
        Mockito.verifyNoInteractions(responsavelRepository);
    }

    @DisplayName("Deve substituir o responsável ao atualizar o acolhido")
    @Test
    void shouldReplaceResponsavelWhenUpdatingAcolhido()
    {
        Responsavel responsavelAtual = ResponsavelTestBuilder.newResponsavel().setId(1L).build();
        Responsavel novoResponsavel = ResponsavelTestBuilder.newResponsavel().setId(2L).build();
        Acolhido existingAcolhido = AcolhidoTestBuilder.newAcolhido().setResponsavel(responsavelAtual).build();
        Acolhido receivedAcolhido = AcolhidoTestBuilder.newAcolhido().setResponsavel(novoResponsavel).buildForCreate();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(existingAcolhido));
        Mockito.when(repository.findAcolhidoByCpf(receivedAcolhido.getCpf())).thenReturn(Optional.of(existingAcolhido));
        Mockito.when(repository.findAcolhidoByEmail(receivedAcolhido.getEmail())).thenReturn(Optional.of(existingAcolhido));
        Mockito.when(repository.existsByResponsavelIdAndAtivoTrueAndIdNot(1L, 1L)).thenReturn(false);
        Mockito.when(repository.save(existingAcolhido)).thenReturn(existingAcolhido);

        Acolhido response = service.updateAcolhido(1L, receivedAcolhido);

        assertAll(
                () -> assertSame(existingAcolhido, response),
                () -> assertSame(novoResponsavel, response.getResponsavel()),
                () -> assertFalse(responsavelAtual.isAtivo())
        );

        Mockito.verify(repository).findById(1L);
        Mockito.verify(repository).findAcolhidoByCpf(receivedAcolhido.getCpf());
        Mockito.verify(repository).findAcolhidoByEmail(receivedAcolhido.getEmail());
        Mockito.verify(repository).existsByResponsavelIdAndAtivoTrueAndIdNot(1L, 1L);
        Mockito.verify(responsavelRepository).save(responsavelAtual);
        Mockito.verify(repository).save(existingAcolhido);
    }

    @DisplayName("Deve manter responsável anterior ativo quando houver outro acolhido ativo")
    @Test
    void shouldKeepPreviousResponsavelActiveWhenAnotherActiveAcolhidoExists()
    {
        Responsavel responsavelAtual = ResponsavelTestBuilder.newResponsavel().setId(1L).build();
        Responsavel novoResponsavel = ResponsavelTestBuilder.newResponsavel().setId(2L).build();
        Acolhido existingAcolhido = AcolhidoTestBuilder.newAcolhido()
                .setResponsavel(responsavelAtual)
                .build();
        Acolhido receivedAcolhido = AcolhidoTestBuilder.newAcolhido()
                .setResponsavel(novoResponsavel)
                .buildForCreate();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(existingAcolhido));
        Mockito.when(repository.findAcolhidoByCpf(receivedAcolhido.getCpf())).thenReturn(Optional.of(existingAcolhido));
        Mockito.when(repository.findAcolhidoByEmail(receivedAcolhido.getEmail())).thenReturn(Optional.of(existingAcolhido));
        Mockito.when(repository.existsByResponsavelIdAndAtivoTrueAndIdNot(1L, 1L)).thenReturn(true);
        Mockito.when(repository.save(existingAcolhido)).thenReturn(existingAcolhido);

        Acolhido response = service.updateAcolhido(1L, receivedAcolhido);

        assertAll(
                () -> assertSame(novoResponsavel, response.getResponsavel()),
                () -> assertTrue(responsavelAtual.isAtivo())
        );

        Mockito.verify(repository).existsByResponsavelIdAndAtivoTrueAndIdNot(1L, 1L);
        Mockito.verify(responsavelRepository, Mockito.never()).save(Mockito.any(Responsavel.class));
        Mockito.verify(repository).save(existingAcolhido);
    }

    @DisplayName("Deve rejeitar novo responsável inativo antes de alterar o acolhido")
    @Test
    void shouldRejectInactiveNewResponsavelBeforeUpdatingAcolhido()
    {
        Responsavel responsavelAtual = ResponsavelTestBuilder.newResponsavel().setId(1L).build();
        Responsavel responsavelInativo = ResponsavelTestBuilder.newResponsavel()
                .setId(2L)
                .setAtivo(false)
                .build();
        Acolhido existingAcolhido = AcolhidoTestBuilder.newAcolhido()
                .setResponsavel(responsavelAtual)
                .build();
        Acolhido receivedAcolhido = AcolhidoTestBuilder.newAcolhido()
                .setNome("Nome que não deve ser aplicado")
                .setResponsavel(responsavelInativo)
                .build();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(existingAcolhido));
        Mockito.when(repository.findAcolhidoByCpf(receivedAcolhido.getCpf())).thenReturn(Optional.of(existingAcolhido));
        Mockito.when(repository.findAcolhidoByEmail(receivedAcolhido.getEmail())).thenReturn(Optional.of(existingAcolhido));

        AcolhidoWithInvalidInformationException exception = assertThrows(
                AcolhidoWithInvalidInformationException.class,
                () -> service.updateAcolhido(1L, receivedAcolhido));

        assertEquals("Responsável do acolhido não pode ser inativo.", exception.getMessage());
        assertEquals("Maria Silva", existingAcolhido.getNome());
        assertSame(responsavelAtual, existingAcolhido.getResponsavel());
        assertTrue(responsavelAtual.isAtivo());

        Mockito.verify(repository, Mockito.never()).existsByResponsavelIdAndAtivoTrueAndIdNot(Mockito.anyLong(), Mockito.anyLong());
        Mockito.verify(responsavelRepository, Mockito.never()).save(Mockito.any(Responsavel.class));
        Mockito.verify(repository, Mockito.never()).save(Mockito.any(Acolhido.class));
    }

    @DisplayName("Deve permitir mantendo próprio CPF e e-mail e preservar inativo estado")
    @Test
    void shouldAllowKeepingOwnCpfAndEmailAndPreserveInactiveState()
    {
        Acolhido existingAcolhido = AcolhidoTestBuilder.newAcolhido().build();
        existingAcolhido.deactivate();
        Acolhido receivedAcolhido = AcolhidoTestBuilder.newAcolhido().setNome("Maria Atualizada").buildForCreate();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(existingAcolhido));
        Mockito.when(repository.findAcolhidoByCpf(receivedAcolhido.getCpf())).thenReturn(Optional.of(existingAcolhido));
        Mockito.when(repository.findAcolhidoByEmail(receivedAcolhido.getEmail())).thenReturn(Optional.of(existingAcolhido));
        Mockito.when(repository.save(existingAcolhido)).thenReturn(existingAcolhido);

        Acolhido response = service.updateAcolhido(1L, receivedAcolhido);

        assertSame(existingAcolhido, response);
        assertEquals("Maria Atualizada", response.getNome());
        assertEquals(1L, response.getId());
        assertFalse(response.getAtivo());

        Mockito.verify(repository).findById(1L);
        Mockito.verify(repository).findAcolhidoByCpf(receivedAcolhido.getCpf());
        Mockito.verify(repository).findAcolhidoByEmail(receivedAcolhido.getEmail());
        Mockito.verify(repository).save(existingAcolhido);
    }

    @DisplayName("Deve rejeitar o CPF já pertencente a outro acolhido durante a atualização")
    @Test
    void shouldRejectCpfBelongingToAnotherAcolhidoWhenUpdating()
    {
        Acolhido existingAcolhido = AcolhidoTestBuilder.newAcolhido().build();
        Acolhido anotherAcolhido = AcolhidoTestBuilder.newAcolhido().setId(2L).setCpf("11144477735").build();
        Acolhido receivedAcolhido = AcolhidoTestBuilder.newAcolhido().setNome("Maria Atualizada").setCpf("11144477735").buildForCreate();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(existingAcolhido));
        Mockito.when(repository.findAcolhidoByCpf(receivedAcolhido.getCpf())).thenReturn(Optional.of(anotherAcolhido));

        AcolhidoWithInvalidInformationException exception = assertThrows(AcolhidoWithInvalidInformationException.class, () -> service.updateAcolhido(1L, receivedAcolhido));

        assertEquals("CPF já cadastrado.", exception.getMessage());
        assertEquals("Maria Silva", existingAcolhido.getNome());
        assertEquals("52998224725", existingAcolhido.getCpf());

        Mockito.verify(repository).findById(1L);
        Mockito.verify(repository).findAcolhidoByCpf(receivedAcolhido.getCpf());
        Mockito.verify(repository, Mockito.never()).findAcolhidoByEmail(Mockito.anyString());
        Mockito.verify(repository, Mockito.never()).save(Mockito.any(Acolhido.class));
    }

    @DisplayName("Deve rejeitar o e-mail já pertencente a outro acolhido durante a atualização")
    @Test
    void shouldRejectEmailBelongingToAnotherAcolhidoWhenUpdating()
    {
        Acolhido existingAcolhido = AcolhidoTestBuilder.newAcolhido().build();
        Acolhido anotherAcolhido = AcolhidoTestBuilder.newAcolhido().setId(2L).setEmail("duplicado@email.com").build();
        Acolhido receivedAcolhido = AcolhidoTestBuilder.newAcolhido().setNome("Maria Atualizada").setCpf("11144477735").setEmail("duplicado@email.com").buildForCreate();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(existingAcolhido));
        Mockito.when(repository.findAcolhidoByCpf(receivedAcolhido.getCpf())).thenReturn(Optional.empty());
        Mockito.when(repository.findAcolhidoByEmail(receivedAcolhido.getEmail())).thenReturn(Optional.of(anotherAcolhido));

        AcolhidoWithInvalidInformationException exception = assertThrows(AcolhidoWithInvalidInformationException.class, () -> service.updateAcolhido(1L, receivedAcolhido));

        assertEquals("Email já cadastrado.", exception.getMessage());
        assertEquals("Maria Silva", existingAcolhido.getNome());
        assertEquals("maria@email.com", existingAcolhido.getEmail());

        Mockito.verify(repository).findById(1L);
        Mockito.verify(repository).findAcolhidoByCpf(receivedAcolhido.getCpf());
        Mockito.verify(repository).findAcolhidoByEmail(receivedAcolhido.getEmail());
        Mockito.verify(repository, Mockito.never()).save(Mockito.any(Acolhido.class));
    }

    @DisplayName("Deve lançar exceção ao atualizar um acolhido com ID desconhecido")
    @Test
    void shouldThrowAcolhidoNotFoundExceptionWhenUpdatingUnknownId()
    {
        Acolhido receivedAcolhido = AcolhidoTestBuilder.newAcolhido().buildForCreate();

        Mockito.when(repository.findById(99L)).thenReturn(Optional.empty());

        AcolhidoNotFoundException exception = assertThrows(AcolhidoNotFoundException.class, () -> service.updateAcolhido(99L, receivedAcolhido));

        assertEquals("Acolhido não encontrado.", exception.getMessage());

        Mockito.verify(repository).findById(99L);
        Mockito.verify(repository, Mockito.never()).findAcolhidoByCpf(Mockito.anyString());
        Mockito.verify(repository, Mockito.never()).findAcolhidoByEmail(Mockito.anyString());
        Mockito.verify(repository, Mockito.never()).save(Mockito.any(Acolhido.class));
    }

    // Testes deactivateAcolhido

    @DisplayName("Deve desativar o responsável quando não houver outro acolhido ativo")
    @Test
    void shouldDeactivateAcolhidoAndResponsavelWhenThereIsNoOtherActiveAcolhido()
    {
        Acolhido acolhido = AcolhidoTestBuilder.newAcolhido().build();
        Responsavel responsavel = acolhido.getResponsavel();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(acolhido));
        Mockito.when(internacaoRepository.existsByAcolhidoAndAtivoTrue(Mockito.same(acolhido))).thenReturn(false);
        Mockito.when(repository.existsByResponsavelIdAndAtivoTrueAndIdNot(responsavel.getId(), acolhido.getId())).thenReturn(false);

        service.deactivateAcolhido(1L);

        assertAll(
                () -> assertFalse(acolhido.getAtivo()),
                () -> assertFalse(responsavel.isAtivo())
        );

        Mockito.verify(repository).findById(1L);
        Mockito.verify(internacaoRepository).existsByAcolhidoAndAtivoTrue(Mockito.same(acolhido));
        Mockito.verify(repository).existsByResponsavelIdAndAtivoTrueAndIdNot(responsavel.getId(), acolhido.getId());
        Mockito.verify(responsavelRepository).save(Mockito.same(responsavel));
        Mockito.verify(repository).save(Mockito.same(acolhido));
    }

    @DisplayName("Deve desativar somente acolhido quando responsável tem outro ativo acolhido")
    @Test
    void shouldDeactivateOnlyAcolhidoWhenResponsavelHasAnotherActiveAcolhido()
    {
        Acolhido acolhido = AcolhidoTestBuilder.newAcolhido().build();
        Responsavel responsavel = acolhido.getResponsavel();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(acolhido));
        Mockito.when(internacaoRepository.existsByAcolhidoAndAtivoTrue(Mockito.same(acolhido))).thenReturn(false);
        Mockito.when(repository.existsByResponsavelIdAndAtivoTrueAndIdNot(responsavel.getId(), acolhido.getId())).thenReturn(true);

        service.deactivateAcolhido(1L);

        assertAll(
                () -> assertFalse(acolhido.getAtivo()),
                () -> assertTrue(responsavel.isAtivo())
        );

        Mockito.verify(repository).existsByResponsavelIdAndAtivoTrueAndIdNot(responsavel.getId(), acolhido.getId());
        Mockito.verifyNoInteractions(responsavelRepository);
        Mockito.verify(repository).save(Mockito.same(acolhido));
    }

    @DisplayName("Não deve desativar já inativo responsável novamente")
    @Test
    void shouldNotDeactivateAlreadyInactiveResponsavelAgain()
    {
        Acolhido acolhido = AcolhidoTestBuilder.newAcolhido().build();
        Responsavel responsavel = acolhido.getResponsavel();
        responsavel.deactivateResponsavel();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(acolhido));
        Mockito.when(internacaoRepository.existsByAcolhidoAndAtivoTrue(Mockito.same(acolhido))).thenReturn(false);
        Mockito.when(repository.existsByResponsavelIdAndAtivoTrueAndIdNot(responsavel.getId(), acolhido.getId())).thenReturn(false);

        service.deactivateAcolhido(1L);

        assertAll(
                () -> assertFalse(acolhido.getAtivo()),
                () -> assertFalse(responsavel.isAtivo())
        );

        Mockito.verifyNoInteractions(responsavelRepository);
        Mockito.verify(repository).save(Mockito.same(acolhido));
    }

    @DisplayName("Deve rejeitar desativação quando acolhido tem internação ativa")
    @Test
    void shouldRejectDeactivationWhenAcolhidoHasActiveInternacao()
    {
        Acolhido acolhido = AcolhidoTestBuilder.newAcolhido().build();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(acolhido));
        Mockito.when(internacaoRepository.existsByAcolhidoAndAtivoTrue(Mockito.same(acolhido))).thenReturn(true);

        AcolhidoWithInvalidInformationException exception = assertThrows(AcolhidoWithInvalidInformationException.class, () -> service.deactivateAcolhido(1L));

        assertAll(
                () -> assertEquals("Acolhido não pode ser desativado enquanto possuir internação ativa.", exception.getMessage()),
                () -> assertTrue(acolhido.getAtivo())
        );

        Mockito.verify(repository).findById(1L);
        Mockito.verify(internacaoRepository).existsByAcolhidoAndAtivoTrue(Mockito.same(acolhido));
        Mockito.verify(repository, Mockito.never()).existsByResponsavelIdAndAtivoTrueAndIdNot(Mockito.anyLong(), Mockito.anyLong());
        Mockito.verifyNoInteractions(responsavelRepository);
        Mockito.verify(repository, Mockito.never()).save(Mockito.any(Acolhido.class));
    }

    @DisplayName("Não deve verificar internações ou salvar quando acolhido é já inativo")
    @Test
    void shouldNotCheckInternacoesOrSaveWhenAcolhidoIsAlreadyInactive()
    {
        Acolhido acolhido = AcolhidoTestBuilder.newAcolhido().build();
        acolhido.deactivate();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(acolhido));

        AcolhidoWithInvalidInformationException exception = assertThrows(AcolhidoWithInvalidInformationException.class, () -> service.deactivateAcolhido(1L));

        assertAll(
                () -> assertEquals("Acolhido já desativado.", exception.getMessage()),
                () -> assertFalse(acolhido.getAtivo())
        );

        Mockito.verify(repository).findById(1L);
        Mockito.verifyNoInteractions(internacaoRepository);
        Mockito.verify(repository, Mockito.never()).existsByResponsavelIdAndAtivoTrueAndIdNot(Mockito.anyLong(), Mockito.anyLong());
        Mockito.verifyNoInteractions(responsavelRepository);
        Mockito.verify(repository, Mockito.never()).save(Mockito.any(Acolhido.class));
    }


    @DisplayName("Não deve salvar quando desativando desconhecido acolhido")
    @Test
    void shouldNotSaveWhenDeactivatingUnknownAcolhido()
    {
        Mockito.when(repository.findById(99L)).thenReturn(Optional.empty());

        AcolhidoNotFoundException exception = assertThrows(AcolhidoNotFoundException.class, () -> service.deactivateAcolhido(99L));

        assertEquals("Acolhido não encontrado.", exception.getMessage());

        Mockito.verify(repository).findById(99L);
        Mockito.verifyNoInteractions(internacaoRepository, responsavelRepository);
        Mockito.verify(repository, Mockito.never()).save(Mockito.any(Acolhido.class));
    }

    // Testes reactivateAcolhido

    @DisplayName("Deve reativar acolhido e inativo responsável")
    @Test
    void shouldReactivateAcolhidoAndInactiveResponsavel()
    {
        Acolhido acolhido = AcolhidoTestBuilder.newAcolhido().build();
        Responsavel responsavel = acolhido.getResponsavel();
        acolhido.deactivate();
        responsavel.deactivateResponsavel();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(acolhido));

        service.reactivateAcolhido(1L);

        assertAll(
                () -> assertTrue(acolhido.getAtivo()),
                () -> assertTrue(responsavel.isAtivo())
        );

        Mockito.verify(repository).findById(1L);
        Mockito.verify(responsavelRepository).save(Mockito.same(responsavel));
        Mockito.verify(repository).save(Mockito.same(acolhido));
    }

    @DisplayName("Deve reativar somente acolhido quando responsável é já ativo")
    @Test
    void shouldReactivateOnlyAcolhidoWhenResponsavelIsAlreadyActive()
    {
        Acolhido acolhido = AcolhidoTestBuilder.newAcolhido().build();
        Responsavel responsavel = acolhido.getResponsavel();
        acolhido.deactivate();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(acolhido));

        service.reactivateAcolhido(1L);

        assertAll(
                () -> assertTrue(acolhido.getAtivo()),
                () -> assertTrue(responsavel.isAtivo())
        );

        Mockito.verify(repository).findById(1L);
        Mockito.verifyNoInteractions(responsavelRepository);
        Mockito.verify(repository).save(acolhido);
    }

    @DisplayName("Não deve salvar quando reativando já ativo acolhido")
    @Test
    void shouldNotSaveWhenReactivatingAlreadyActiveAcolhido()
    {
        Acolhido acolhido = AcolhidoTestBuilder.newAcolhido().build();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(acolhido));

        AcolhidoWithInvalidInformationException exception = assertThrows(AcolhidoWithInvalidInformationException.class, () -> service.reactivateAcolhido(1L));

        assertEquals("Acolhido já ativado.", exception.getMessage());
        assertTrue(acolhido.getAtivo());

        Mockito.verify(repository).findById(1L);
        Mockito.verifyNoInteractions(responsavelRepository);
        Mockito.verify(repository, Mockito.never()).save(Mockito.any(Acolhido.class));
    }

    @DisplayName("Não deve salvar quando reativando desconhecido acolhido")
    @Test
    void shouldNotSaveWhenReactivatingUnknownAcolhido()
    {
        Mockito.when(repository.findById(99L)).thenReturn(Optional.empty());

        AcolhidoNotFoundException exception = assertThrows(AcolhidoNotFoundException.class, () -> service.reactivateAcolhido(99L));

        assertEquals("Acolhido não encontrado.", exception.getMessage());

        Mockito.verify(repository).findById(99L);
        Mockito.verifyNoInteractions(responsavelRepository);
        Mockito.verify(repository, Mockito.never()).save(Mockito.any(Acolhido.class));
    }

    // Testes deleteAcolhidoById

    @DisplayName("Deve excluir acolhido e desativar responsável quando não há outro ativo acolhidos")
    @Test
    void shouldDeleteAcolhidoAndDeactivateResponsavelWhenThereAreNoOtherActiveAcolhidos()
    {
        Acolhido acolhido = AcolhidoTestBuilder.newAcolhido().setId(1L).build();
        Responsavel responsavel = acolhido.getResponsavel();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(acolhido));
        Mockito.when(internacaoRepository.existsByAcolhido(acolhido)).thenReturn(false);
        Mockito.when(repository.existsByResponsavelIdAndAtivoTrueAndIdNot(responsavel.getId(), acolhido.getId())).thenReturn(false);

        service.deleteAcolhidoById(1L);

        assertFalse(responsavel.isAtivo());

        var inOrder = Mockito.inOrder(repository, internacaoRepository, responsavelRepository, audit);
        inOrder.verify(repository).findById(1L);
        inOrder.verify(internacaoRepository).existsByAcolhido(Mockito.same(acolhido));
        inOrder.verify(audit).setCurrentActor();
        inOrder.verify(repository).delete(Mockito.same(acolhido));
        inOrder.verify(repository).flush();
        inOrder.verify(repository).existsByResponsavelIdAndAtivoTrueAndIdNot(responsavel.getId(), acolhido.getId());
        inOrder.verify(responsavelRepository).save(Mockito.same(responsavel));
        inOrder.verify(audit).clearActor();
    }

    @DisplayName("Deve excluir acolhido sem desativando responsável quando há é outro ativo acolhido")
    @Test
    void shouldDeleteAcolhidoWithoutDeactivatingResponsavelWhenThereIsAnotherActiveAcolhido()
    {
        Acolhido acolhido = AcolhidoTestBuilder.newAcolhido().setId(1L).build();
        Responsavel responsavel = acolhido.getResponsavel();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(acolhido));
        Mockito.when(internacaoRepository.existsByAcolhido(acolhido)).thenReturn(false);
        Mockito.when(repository.existsByResponsavelIdAndAtivoTrueAndIdNot(responsavel.getId(), acolhido.getId())).thenReturn(true);

        service.deleteAcolhidoById(1L);

        assertTrue(responsavel.isAtivo());

        var inOrder = Mockito.inOrder(repository, internacaoRepository, audit);
        inOrder.verify(repository).findById(1L);
        inOrder.verify(internacaoRepository).existsByAcolhido(Mockito.same(acolhido));
        inOrder.verify(audit).setCurrentActor();
        inOrder.verify(repository).delete(Mockito.same(acolhido));
        inOrder.verify(repository).flush();
        inOrder.verify(repository).existsByResponsavelIdAndAtivoTrueAndIdNot(responsavel.getId(), acolhido.getId());
        inOrder.verify(audit).clearActor();
        Mockito.verifyNoInteractions(responsavelRepository);
    }

    @DisplayName("Não deve excluir desconhecido acolhido")
    @Test
    void shouldNotDeleteUnknownAcolhido()
    {
        Mockito.when(repository.findById(99L)).thenReturn(Optional.empty());

        AcolhidoNotFoundException exception = assertThrows(AcolhidoNotFoundException.class, () -> service.deleteAcolhidoById(99L));

        assertEquals("Acolhido não encontrado.", exception.getMessage());

        Mockito.verify(repository).findById(99L);
        Mockito.verify(repository, Mockito.never()).delete(Mockito.any(Acolhido.class));
        Mockito.verifyNoInteractions(internacaoRepository, responsavelRepository, audit);
    }

    @DisplayName("Não deve excluir acolhido quando o ID é inválido")
    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -1, -10})
    void shouldNotDeleteAcolhidoWhenIdIsInvalid(Long id)
    {
        AcolhidoNotFoundException exception = assertThrows(AcolhidoNotFoundException.class, () -> service.deleteAcolhidoById(id));

        assertEquals("Acolhido não encontrado.", exception.getMessage());

        Mockito.verifyNoInteractions(repository, internacaoRepository, responsavelRepository, audit);
    }

    @DisplayName("Não deve excluir acolhido quando há são internações")
    @Test
    void shouldNotDeleteAcolhidoWhenThereAreInternacoes()
    {
        Acolhido acolhido = AcolhidoTestBuilder.newAcolhido().setId(1L).build();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(acolhido));
        Mockito.when(internacaoRepository.existsByAcolhido(acolhido)).thenReturn(true);

        AcolhidoWithInvalidInformationException exception = assertThrows(AcolhidoWithInvalidInformationException.class, () -> service.deleteAcolhidoById(1L));

        assertEquals("Acolhido não pode ser excluído enquanto possuir internações.", exception.getMessage());

        Mockito.verify(repository).findById(1L);
        Mockito.verify(internacaoRepository).existsByAcolhido(Mockito.same(acolhido));
        Mockito.verify(repository, Mockito.never()).existsByResponsavelIdAndAtivoTrueAndIdNot(Mockito.anyLong(), Mockito.anyLong());
        Mockito.verifyNoInteractions(responsavelRepository);
        Mockito.verifyNoInteractions(audit);
        Mockito.verify(repository, Mockito.never()).delete(Mockito.any(Acolhido.class));
    }

    // Testes countAllAcolhidos
    @DisplayName("Deve retornar total acolhidos contar")
    @ParameterizedTest
    @ValueSource(longs = {0L, 1L, 10L})
    void shouldReturnTotalAcolhidosCount(long total)
    {
        Mockito.when(repository.count()).thenReturn(total);

        Long response = service.countAllAcolhidos();

        assertEquals(total, response);
        Mockito.verify(repository).count();
        Mockito.verifyNoMoreInteractions(repository);
        Mockito.verifyNoInteractions(internacaoRepository, responsavelRepository, audit);
    }

    // Testes countActiveAcolhidos
    @DisplayName("Deve retornar ativo acolhidos contar")
    @ParameterizedTest
    @ValueSource(longs = {0L, 1L, 10L})
    void shouldReturnActiveAcolhidosCount(long totalAtivos)
    {
        Mockito.when(repository.countAcolhidoByAtivoTrue()).thenReturn(totalAtivos);

        Long response = service.countActiveAcolhidos();

        assertEquals(totalAtivos, response);
        Mockito.verify(repository).countAcolhidoByAtivoTrue();
        Mockito.verifyNoMoreInteractions(repository);
        Mockito.verifyNoInteractions(internacaoRepository, responsavelRepository, audit);
    }

    // Testes countInactiveAcolhidos
    @DisplayName("Deve retornar inativo acolhidos contar")
    @ParameterizedTest
    @ValueSource(longs = {0L, 1L, 10L})
    void shouldReturnInactiveAcolhidosCount(long totalInativos)
    {
        Mockito.when(repository.countAcolhidoByAtivoFalse()).thenReturn(totalInativos);

        Long response = service.countInactiveAcolhidos();

        assertEquals(totalInativos, response);
        Mockito.verify(repository).countAcolhidoByAtivoFalse();
        Mockito.verifyNoMoreInteractions(repository);
        Mockito.verifyNoInteractions(internacaoRepository, responsavelRepository, audit);
    }

}
