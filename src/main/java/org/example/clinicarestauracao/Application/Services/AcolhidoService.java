package org.example.clinicarestauracao.Application.Services;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.example.clinicarestauracao.Application.Exceptions.Acolhido.AcolhidoNotFoundException;
import org.example.clinicarestauracao.Application.Exceptions.Acolhido.AcolhidoWithInvalidInformationException;
import org.example.clinicarestauracao.Application.Interfaces.AcolhidoRepository;
import org.example.clinicarestauracao.Application.Interfaces.InternacaoRepository;
import org.example.clinicarestauracao.Application.Interfaces.ResponsavelRepository;
import org.example.clinicarestauracao.Domain.Entities.Acolhido;
import org.example.clinicarestauracao.Domain.Entities.Responsavel;
import org.example.clinicarestauracao.Infrastruct.Database.Audit.DatabaseAuditContext;
import org.example.clinicarestauracao.Domain.Validation.CpfValidator;
import org.example.clinicarestauracao.Domain.Validation.EmailValidator;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class AcolhidoService
{
    private final AcolhidoRepository repository;
    private final InternacaoRepository internacaoRepository;
    private final ResponsavelRepository responsavelRepository;
    private final DatabaseAuditContext audit;


    public List<Acolhido> findAllAcolhidos()
    {
        return repository.findAll();
    }

    public Acolhido findAcolhidoById(Long id)
    {
        if (id == null || id <= 0)
        {
            throw new AcolhidoNotFoundException("Acolhido não encontrado.");
        }

        return repository.findById(id).orElseThrow(() -> new AcolhidoNotFoundException("Acolhido não encontrado."));
    }

    public List<Acolhido> findAcolhidoByNome(String nome)
    {
        if(nome == null || nome.isBlank())
        {
            throw new AcolhidoNotFoundException("Acolhido não encontrado.");
        }

        String nomeNormalizado = nome.strip();

        List<Acolhido> resultado = repository.findAcolhidoByNomeContainingIgnoreCase(nomeNormalizado);

        if(resultado.isEmpty())
        {
            throw new AcolhidoNotFoundException("Acolhido não encontrado.");
        }
        return resultado;
    }

    public Acolhido findAcolhidoByEmail(String email)
    {
        if(email == null || email.isBlank())
        {
            throw new AcolhidoNotFoundException("Acolhido não encontrado.");
        }

        String emailNormalizado = EmailValidator.normalize(email);

        if (emailNormalizado.isBlank())
        {
            throw new AcolhidoNotFoundException("Acolhido não encontrado.");
        }

        return repository.findAcolhidoByEmail(emailNormalizado).orElseThrow(() -> new AcolhidoNotFoundException("Acolhido não encontrado."));
    }

    public Acolhido findAcolhidoByCpf(String cpf)
    {
        String cpfNormalizado = CpfValidator.normalize(cpf);

        if (cpfNormalizado == null || cpfNormalizado.isBlank())
        {
            throw new AcolhidoNotFoundException("Acolhido não encontrado.");
        }

        return repository.findAcolhidoByCpf(cpfNormalizado).orElseThrow(() -> new AcolhidoNotFoundException("Acolhido não encontrado."));
    }

    public Acolhido createAcolhido(Acolhido acolhido)
    {
        boolean sameCpf = repository.findAcolhidoByCpf(acolhido.getCpf()).isPresent();
        if (sameCpf)
        {
            throw new AcolhidoWithInvalidInformationException("CPF já cadastrado.");
        }
        if (acolhido.getEmail() != null)
        {
            boolean sameEmail = repository.findAcolhidoByEmail(acolhido.getEmail()).isPresent();
            if (sameEmail)
            {
                throw new AcolhidoWithInvalidInformationException("Email já cadastrado.");
            }
        }

        return repository.save(acolhido);
    }

    @Transactional
    public Acolhido updateAcolhido(Long id, Acolhido acolhido)
    {
        Acolhido acolhidoToUpdate = findAcolhidoById(id);

        Optional<Acolhido> sameCpf = repository.findAcolhidoByCpf(acolhido.getCpf());
        if (sameCpf.isPresent() && !sameCpf.get().getId().equals(acolhidoToUpdate.getId()))
        {
            throw new AcolhidoWithInvalidInformationException("CPF já cadastrado.");
        }
        if (acolhido.getEmail() != null)
        {
            Optional<Acolhido> sameEmail = repository.findAcolhidoByEmail(acolhido.getEmail());
            if (sameEmail.isPresent() && !sameEmail.get().getId().equals(acolhidoToUpdate.getId()))
            {
                throw new AcolhidoWithInvalidInformationException("Email já cadastrado.");
            }
        }

        Responsavel responsavelAnterior = acolhidoToUpdate.getResponsavel();
        Responsavel novoResponsavel = acolhido.getResponsavel();
        boolean houveTroca = !responsavelAnterior.getId().equals(novoResponsavel.getId());

        if (houveTroca)
        {
            acolhidoToUpdate.setResponsavelCreate(acolhido.getResponsavel());
        }

        acolhidoToUpdate.setNome(acolhido.getNome());
        acolhidoToUpdate.setEmail(acolhido.getEmail());
        acolhidoToUpdate.setCpf(acolhido.getCpf());
        acolhidoToUpdate.updateHousingStatus(acolhido.getMoradorRua(), acolhido.getEndereco());
        acolhidoToUpdate.updateTelefones(acolhido.getTelefone(), acolhido.getTelefone2());
        acolhidoToUpdate.setDataNascimento(acolhido.getDataNascimento());
        acolhidoToUpdate.setEtnia(acolhido.getEtnia());
        acolhidoToUpdate.setOrientacaoSexual(acolhido.getOrientacaoSexual());
        acolhidoToUpdate.setGenero(acolhido.getGenero());
        acolhidoToUpdate.setGrauParentesco(acolhido.getGrauParentesco());
        acolhidoToUpdate.setNomeMae(acolhido.getNomeMae());
        acolhidoToUpdate.setProfissao(acolhido.getProfissao());
        acolhidoToUpdate.setEducationLevel(acolhido.getEducationLevel());


        if (houveTroca && responsavelAnterior.isAtivo() && !repository.existsByResponsavelIdAndAtivoTrueAndIdNot(responsavelAnterior.getId(), acolhidoToUpdate.getId()))
        {
            responsavelAnterior.deactivateResponsavel();
            responsavelRepository.save(responsavelAnterior);
        }

        return repository.save(acolhidoToUpdate);
    }

    @Transactional
    public void deactivateAcolhido(Long id)
    {
        Acolhido acolhidoToDeactivate = findAcolhidoById(id);

        if (Boolean.TRUE.equals(acolhidoToDeactivate.getAtivo()) && internacaoRepository.existsByAcolhidoAndAtivoTrue(acolhidoToDeactivate))
        {
            throw new AcolhidoWithInvalidInformationException("Acolhido não pode ser desativado enquanto possuir internação ativa.");
        }

        acolhidoToDeactivate.deactivate();

        Responsavel responsavel = acolhidoToDeactivate.getResponsavel();

        boolean possuiAcolhidoAtivo = repository.existsByResponsavelIdAndAtivoTrueAndIdNot(responsavel.getId(), acolhidoToDeactivate.getId());

        if (!possuiAcolhidoAtivo && responsavel.isAtivo())
        {
            responsavel.deactivateResponsavel();
            responsavelRepository.save(responsavel);
        }

        repository.save(acolhidoToDeactivate);
    }

    @Transactional
    public void reactivateAcolhido(Long id)
    {
        Acolhido acolhidoToReactivate = findAcolhidoById(id);

        acolhidoToReactivate.reactivate();

        Responsavel responsavel = acolhidoToReactivate.getResponsavel();

        if(!responsavel.isAtivo())
        {
            responsavel.reactivateResponsavel();
            responsavelRepository.save(responsavel);
        }

        repository.save(acolhidoToReactivate);
    }

    @Transactional
    public void deleteAcolhidoById(Long id)
    {
        Acolhido acolhidoToDelete = findAcolhidoById(id);

        if (internacaoRepository.existsByAcolhido(acolhidoToDelete))
        {
            throw new AcolhidoWithInvalidInformationException("Acolhido não pode ser excluído enquanto possuir internações.");
        }

        audit.setCurrentActor();

        try
        {
            repository.delete(acolhidoToDelete);
            repository.flush();

            Responsavel responsavel = acolhidoToDelete.getResponsavel();

            boolean possuiAcolhidoAtivo = repository.existsByResponsavelIdAndAtivoTrueAndIdNot(responsavel.getId(), acolhidoToDelete.getId());

            if(!possuiAcolhidoAtivo && responsavel.isAtivo())
            {
                responsavel.deactivateResponsavel();
                responsavelRepository.save(responsavel);
            }
        }
        finally
        {
            audit.clearActor();
        }
    }

    public Long countAllAcolhidos()
    {
        return repository.count();
    }

    public Long countActiveAcolhidos()
    {
        return repository.countAcolhidoByAtivoTrue();
    }

    public Long countInactiveAcolhidos()
    {
        return repository.countAcolhidoByAtivoFalse();
    }
}
