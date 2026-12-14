package br.com.logistica.logisticaapi.service;

import br.com.logistica.logisticaapi.domain.Armazem;
import br.com.logistica.logisticaapi.dto.ArmazemRequest;
import br.com.logistica.logisticaapi.dto.ArmazemResponse;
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

    public Page<ArmazemResponse> listarArmazem(Pageable pageable) {
        Page<Armazem> armazems = repository.findAll(pageable);

        return armazems.map(armazem -> new ArmazemResponse(
                armazem.getId(),
                armazem.getNome(),
                armazem.getLocalizacao(),
                armazem.isAtivo()
        ));
    }

    public ArmazemResponse buscarPorId(long id) {
        Armazem armazem = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Armazem não encontrado!"));

        return new ArmazemResponse(
                armazem.getId(),
                armazem.getNome(),
                armazem.getLocalizacao(),
                armazem.isAtivo()
        );
    }

    public ArmazemResponse buscarPorNome(String nome) {
        Armazem armazem = repository.findByNome(nome)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Armazém não encontrado!"));

        return new ArmazemResponse(
                armazem.getId(),
                armazem.getNome(),
                armazem.getLocalizacao(),
                armazem.isAtivo()
        );
    }

    public ArmazemResponse salvarArmazem(ArmazemRequest dto) {
        return ArmazemResponse.fromEntity(repository.save(dto.toEntity()));
    }

    public ArmazemResponse atualizarArmazem(long id, ArmazemRequest dto) {
        Armazem armazemEncontrado = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Armazem não encontrado para atualização!"));

        armazemEncontrado.setNome(dto.nome());
        armazemEncontrado.setLocalizacao(dto.localizacao());

        return ArmazemResponse.fromEntity(repository.save(armazemEncontrado));
    }

    public void deletarArmazem(long id) {
        Armazem armazemEncontrado = repository.findById(id)
                        .orElseThrow(() -> new RecursoNaoEncontradoException("Armazem não encontrado para exclusão!"));

        armazemEncontrado.setAtivo(false);

        repository.save(armazemEncontrado);
    }
}
