package br.com.logistica.logisticaapi.service;

import br.com.logistica.logisticaapi.domain.Armazem;
import br.com.logistica.logisticaapi.dto.ArmazemRequest;
import br.com.logistica.logisticaapi.dto.ArmazemResponse;
import br.com.logistica.logisticaapi.dto.ProdutoResponse;
import br.com.logistica.logisticaapi.exception.ConflitoException;
import br.com.logistica.logisticaapi.exception.RecursoNaoEncontradoException;
import br.com.logistica.logisticaapi.repository.ArmazemRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ArmazemService {

    private final ArmazemRepository repository;

    public ArmazemService(ArmazemRepository repository) {
        this.repository = repository;
    }

    public Page<ArmazemResponse> listarArmazens(boolean incluirInativos, Pageable pageable) {
        Page<Armazem> armazens = incluirInativos
                ? repository.findAll(pageable)
                : repository.findByAtivoTrue(pageable);

        return armazens.map(ArmazemResponse::fromEntity);
    }

    public ArmazemResponse buscarPorId(long id) {
        Armazem armazemEncontrado = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Armazem não encontrado!"));

        return ArmazemResponse.fromEntity(armazemEncontrado);
    }

    public ArmazemResponse buscarPorNome(String nome) {
        Armazem armazemEncontrado = repository.findByNome(nome)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Armazém não encontrado!"));

        return ArmazemResponse.fromEntity(armazemEncontrado);
    }

    public ArmazemResponse salvarArmazem(ArmazemRequest dto) {
        if(repository.existsByNome(dto.nome())) {
            throw new ConflitoException("Já existe um armazém com este nome!");
        }

        return ArmazemResponse.fromEntity(repository.save(dto.toEntity()));
    }

    public ArmazemResponse atualizarArmazem(long id, ArmazemRequest dto) {
        Armazem armazemEncontrado = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Armazem não encontrado para atualização!"));

        armazemEncontrado.setNome(dto.nome());
        armazemEncontrado.setLocalizacao(dto.localizacao());

        if(!repository.existsByNomeAndIdNot(armazemEncontrado.getNome(), armazemEncontrado.getId())) {
            throw new ConflitoException("Já existe um armazém com este nome!");
        }

        return ArmazemResponse.fromEntity(repository.save(armazemEncontrado));
    }

    public void deletarArmazem(long id) {
        Armazem armazemEncontrado = repository.findById(id)
                        .orElseThrow(() -> new RecursoNaoEncontradoException("Armazem não encontrado para exclusão!"));

        armazemEncontrado.setAtivo(false);

        repository.save(armazemEncontrado);
    }

    public ArmazemResponse reativarArmazem(long id) {
        Armazem armazemEncontrado = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Armazém não encontrado!"));

        armazemEncontrado.setAtivo(true);
        return ArmazemResponse.fromEntity(repository.save(armazemEncontrado));
    }
}
